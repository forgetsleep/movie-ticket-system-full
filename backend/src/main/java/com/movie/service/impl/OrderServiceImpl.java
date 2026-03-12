package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movie.common.constants.Constants;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.dto.CreateOrderDTO;
import com.movie.domain.dto.RefundRequestDTO;
import com.movie.domain.entity.*;
import com.movie.domain.vo.OrderVO;
import com.movie.mapper.*;
import com.movie.service.MessageService;
import com.movie.service.OrderService;
import com.movie.service.RecommendationStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Order Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final MovieScheduleMapper scheduleMapper;
    private final MovieMapper movieMapper;
    private final HallMapper hallMapper;
    private final CinemaMapper cinemaMapper;
    private final SeatStatusMapper seatStatusMapper;
    private final VipMemberMapper vipMemberMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final UserBehaviorMapper userBehaviorMapper;
    private final RefundRecordMapper refundRecordMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final MessageService messageService;
    private final RecommendationStatisticsService statisticsService;

    @Override
    @Transactional
    public OrderVO createOrder(Long userId, CreateOrderDTO createOrderDTO) {
        // Get schedule info
        MovieSchedule schedule = scheduleMapper.selectById(createOrderDTO.getScheduleId());
        if (schedule == null) {
            throw new BusinessException(ResponseCode.SCHEDULE_NOT_FOUND);
        }

        if (schedule.getStatus() != 1) {
            throw new BusinessException(ResponseCode.SCHEDULE_NOT_AVAILABLE);
        }

        // Get hall info
        Hall hall = hallMapper.selectById(schedule.getHallId());
        if (hall == null) {
            throw new BusinessException(ResponseCode.CINEMA_NOT_FOUND);
        }

        // Check seat availability
        List<String> seatCodes = createOrderDTO.getSeats().stream()
                .map(CreateOrderDTO.SeatSelection::getSeatCode)
                .collect(Collectors.toList());

        if (!checkSeatsAvailable(createOrderDTO.getScheduleId(), seatCodes)) {
            throw new BusinessException(ResponseCode.SEAT_NOT_AVAILABLE);
        }

        // Lock seats
        if (!lockSeats(createOrderDTO.getScheduleId(), userId, seatCodes)) {
            throw new BusinessException(ResponseCode.SEAT_NOT_AVAILABLE);
        }

        try {
            // Calculate amounts
            BigDecimal originalAmount = schedule.getPrice().multiply(new BigDecimal(createOrderDTO.getSeats().size()));
            BigDecimal discountAmount = BigDecimal.ZERO;

            // Apply coupon discount
            if (createOrderDTO.getCouponId() != null) {
                UserCoupon coupon = userCouponMapper.selectById(createOrderDTO.getCouponId());
                if (coupon != null && coupon.getUserId().equals(userId) && coupon.getStatus() == Constants.COUPON_STATUS_UNUSED) {
                    CouponTemplate template = couponTemplateMapper.selectById(coupon.getTemplateId());
                    if (template != null) {
                        // Apply discount (simplified logic)
                        if (template.getType() == Constants.COUPON_TYPE_MONEY_OFF) {
                            if (originalAmount.compareTo(template.getMinAmount()) >= 0) {
                                discountAmount = template.getDiscountValue();
                                if (template.getMaxDiscount() != null && discountAmount.compareTo(template.getMaxDiscount()) > 0) {
                                    discountAmount = template.getMaxDiscount();
                                }
                            }
                        } else if (template.getType() == Constants.COUPON_TYPE_DISCOUNT) {
                            BigDecimal discount = originalAmount.multiply(
                                    BigDecimal.ONE.subtract(template.getDiscountValue().divide(BigDecimal.TEN, 2, RoundingMode.DOWN))
                            );
                            discountAmount = discount;
                        }
                    }
                    // Mark coupon as used
                    coupon.setStatus(Constants.COUPON_STATUS_USED);
                    coupon.setUseTime(LocalDateTime.now());
                    userCouponMapper.updateById(coupon);
                }
            }

            // Apply points discount
            if (createOrderDTO.getPointsUsed() != null && createOrderDTO.getPointsUsed() > 0) {
                VipMember vipMember = vipMemberMapper.selectOne(
                        new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
                );
                if (vipMember != null && vipMember.getPoints() >= createOrderDTO.getPointsUsed()) {
                    BigDecimal pointsDiscount = new BigDecimal(createOrderDTO.getPointsUsed())
                            .divide(new BigDecimal(Constants.POINTS_EXCHANGE_RATE), 2, RoundingMode.DOWN);
                    discountAmount = discountAmount.add(pointsDiscount);
                    vipMember.setPoints(vipMember.getPoints() - createOrderDTO.getPointsUsed());
                    vipMemberMapper.updateById(vipMember);
                }
            }

            BigDecimal finalAmount = originalAmount.subtract(discountAmount);
            if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
                finalAmount = BigDecimal.ZERO;
            }

            // Calculate points earned (1% of final amount)
            int pointsEarned = finalAmount.multiply(new BigDecimal(Constants.POINTS_EARN_RATE))
                    .setScale(0, RoundingMode.DOWN).intValue();

            // Generate order number
            String orderNo = generateOrderNo();
            String ticketNo = generateTicketNo();

            // Create order
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setTicketNo(ticketNo);
            order.setUserId(userId);
            order.setScheduleId(createOrderDTO.getScheduleId());
            try {
                order.setSeats(objectMapper.writeValueAsString(createOrderDTO.getSeats()));
            } catch (Exception e) {
                log.error("Error serializing seats", e);
                throw new BusinessException(ResponseCode.ERROR, "Error processing order");
            }
            order.setTicketCount(createOrderDTO.getSeats().size());
            order.setOriginalAmount(originalAmount);
            order.setDiscountAmount(discountAmount);
            order.setFinalAmount(finalAmount);
            order.setCouponId(createOrderDTO.getCouponId());
            order.setPointsUsed(createOrderDTO.getPointsUsed() != null ? createOrderDTO.getPointsUsed() : 0);
            order.setPointsEarned(pointsEarned);
            order.setStatus(Constants.ORDER_STATUS_PENDING);

            orderMapper.insert(order);

            // Track recommendation conversion
            statisticsService.recordConversion(userId, schedule.getMovieId(), order.getId(), order.getFinalAmount());

            // Update seat status
            updateSeatStatus(createOrderDTO.getScheduleId(), seatCodes, Constants.SEAT_STATUS_RESERVED, userId);

            return convertToVO(order);

        } catch (Exception e) {
            // Unlock seats on error
            unlockSeats(createOrderDTO.getScheduleId(), seatCodes);
            throw e;
        }
    }

    @Override
    public OrderVO getOrderByOrderNo(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            throw new BusinessException(ResponseCode.ORDER_NOT_FOUND);
        }
        return convertToVO(order);
    }

    @Override
    public OrderVO getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResponseCode.ORDER_NOT_FOUND);
        }
        return convertToVO(order);
    }

    @Override
    public Page<OrderVO> getUserOrders(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(new Page<>(page, size), wrapper);

        Page<OrderVO> voPage = new Page<>();
        BeanUtils.copyProperties(orderPage, voPage);
        voPage.setRecords(orderPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResponseCode.ORDER_NOT_FOUND);
        }

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResponseCode.FORBIDDEN);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_PENDING) {
            throw new BusinessException(ResponseCode.ORDER_CANNOT_CANCEL);
        }

        // Update order status
        order.setStatus(Constants.ORDER_STATUS_CANCELLED);
        orderMapper.updateById(order);

        // Release seats
        try {
            List<CreateOrderDTO.SeatSelection> seats = objectMapper.readValue(
                    order.getSeats(), new TypeReference<List<CreateOrderDTO.SeatSelection>>() {}
            );
            List<String> seatCodes = seats.stream()
                    .map(CreateOrderDTO.SeatSelection::getSeatCode)
                    .collect(Collectors.toList());
            updateSeatStatus(order.getScheduleId(), seatCodes, Constants.SEAT_STATUS_AVAILABLE, null);
            unlockSeats(order.getScheduleId(), seatCodes);
        } catch (Exception e) {
            log.error("Error releasing seats for order: {}", orderId, e);
        }

        // Refund points if used
        if (order.getPointsUsed() > 0) {
            VipMember vipMember = vipMemberMapper.selectOne(
                    new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
            );
            if (vipMember != null) {
                vipMember.setPoints(vipMember.getPoints() + order.getPointsUsed());
                vipMemberMapper.updateById(vipMember);
            }
        }

        // Send cancellation notification
        messageService.sendOrderMessage(
                userId,
                orderId,
                "订单已取消",
                "您的订单已取消，如有疑问请联系客服"
        );
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResponseCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_PENDING) {
            throw new BusinessException(ResponseCode.ORDER_CANNOT_CANCEL);
        }

        // Update order status
        order.setStatus(Constants.ORDER_STATUS_CANCELLED);
        orderMapper.updateById(order);

        // Release seats
        try {
            List<CreateOrderDTO.SeatSelection> seats = objectMapper.readValue(
                    order.getSeats(), new TypeReference<List<CreateOrderDTO.SeatSelection>>() {}
            );
            List<String> seatCodes = seats.stream()
                    .map(CreateOrderDTO.SeatSelection::getSeatCode)
                    .collect(Collectors.toList());
            updateSeatStatus(order.getScheduleId(), seatCodes, Constants.SEAT_STATUS_AVAILABLE, null);
            unlockSeats(order.getScheduleId(), seatCodes);
        } catch (Exception e) {
            log.error("Error releasing seats for order: {}", orderId, e);
        }

        // Refund points if used
        if (order.getPointsUsed() > 0) {
            VipMember vipMember = vipMemberMapper.selectOne(
                    new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, order.getUserId())
            );
            if (vipMember != null) {
                vipMember.setPoints(vipMember.getPoints() + order.getPointsUsed());
                vipMemberMapper.updateById(vipMember);
            }
        }

        // Send cancellation notification
        messageService.sendOrderMessage(
                order.getUserId(),
                orderId,
                "订单已取消",
                "您的订单已取消，如有疑问请联系客服"
        );
    }

    @Override
    @Transactional
    public void updateOrderStatus(String orderNo, Integer status) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );

        if (order == null) {
            throw new BusinessException(ResponseCode.ORDER_NOT_FOUND);
        }

        order.setStatus(status);

        // If paid, update seat status to sold and unlock Redis
        if (status.equals(Constants.ORDER_STATUS_PAID)) {
            order.setPayTime(LocalDateTime.now());

            // Add points to user
            if (order.getPointsEarned() > 0) {
                VipMember vipMember = vipMemberMapper.selectOne(
                        new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, order.getUserId())
                );
                if (vipMember != null) {
                    vipMember.setPoints(vipMember.getPoints() + order.getPointsEarned());
                    vipMemberMapper.updateById(vipMember);
                }
            }

            // Update seat status to sold
            try {
                List<CreateOrderDTO.SeatSelection> seats = objectMapper.readValue(
                        order.getSeats(), new TypeReference<List<CreateOrderDTO.SeatSelection>>() {}
                );
                List<String> seatCodes = seats.stream()
                        .map(CreateOrderDTO.SeatSelection::getSeatCode)
                        .collect(Collectors.toList());
                updateSeatStatus(order.getScheduleId(), seatCodes, Constants.SEAT_STATUS_SOLD, order.getUserId());
                unlockSeats(order.getScheduleId(), seatCodes);

                // Record user behavior
                UserBehavior behavior = new UserBehavior();
                behavior.setUserId(order.getUserId());
                behavior.setMovieId(getMovieIdByScheduleId(order.getScheduleId()));
                behavior.setBehaviorType(Constants.BEHAVIOR_TYPE_PURCHASE);
                userBehaviorMapper.insert(behavior);
            } catch (Exception e) {
                log.error("Error updating seats for order: {}", order.getId(), e);
            }

            // Send payment success notification
            messageService.sendOrderMessage(
                    order.getUserId(),
                    order.getId(),
                    "订单支付成功",
                    String.format("您的订单 %s 已支付成功，祝您观影愉快！", orderNo)
            );
        }

        orderMapper.updateById(order);
    }

    @Override
    public boolean lockSeats(Long scheduleId, Long userId, List<String> seatCodes) {
        String lockKey = Constants.REDIS_KEY_SEAT_LOCK + scheduleId;

        for (String seatCode : seatCodes) {
            String key = lockKey + ":" + seatCode;
            Boolean locked = redisTemplate.opsForValue().setIfAbsent(
                    key,
                    userId.toString(),
                    Constants.SEAT_LOCK_EXPIRE_TIME,
                    TimeUnit.SECONDS
            );
            if (locked == null || !locked) {
                // Rollback all locks
                unlockSeats(scheduleId, seatCodes.subList(0, seatCodes.indexOf(seatCode)));
                return false;
            }
        }
        return true;
    }

    @Override
    public void unlockSeats(Long scheduleId, List<String> seatCodes) {
        String lockKey = Constants.REDIS_KEY_SEAT_LOCK + scheduleId;

        for (String seatCode : seatCodes) {
            String key = lockKey + ":" + seatCode;
            redisTemplate.delete(key);
        }
    }

    /**
     * Check if seats are available
     */
    private boolean checkSeatsAvailable(Long scheduleId, List<String> seatCodes) {
        // Check Redis locks first
        String lockKey = Constants.REDIS_KEY_SEAT_LOCK + scheduleId;
        for (String seatCode : seatCodes) {
            String key = lockKey + ":" + seatCode;
            Boolean exists = redisTemplate.hasKey(key);
            if (exists != null && exists) {
                return false;
            }
        }

        // Check database seat status
        List<SeatStatus> seatStatuses = seatStatusMapper.selectList(
                new LambdaQueryWrapper<SeatStatus>()
                        .eq(SeatStatus::getScheduleId, scheduleId)
                        .in(SeatStatus::getSeatCode, seatCodes)
        );

        for (SeatStatus status : seatStatuses) {
            if (status.getStatus() != Constants.SEAT_STATUS_AVAILABLE) {
                return false;
            }
        }

        return true;
    }

    /**
     * Update seat status
     */
    private void updateSeatStatus(Long scheduleId, List<String> seatCodes, int status, Long userId) {
        for (String seatCode : seatCodes) {
            String[] parts = seatCode.split("-");
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);

            SeatStatus seatStatus = seatStatusMapper.selectOne(
                    new LambdaQueryWrapper<SeatStatus>()
                            .eq(SeatStatus::getScheduleId, scheduleId)
                            .eq(SeatStatus::getSeatCode, seatCode)
            );

            if (seatStatus == null) {
                seatStatus = new SeatStatus();
                seatStatus.setScheduleId(scheduleId);
                seatStatus.setSeatRow(row);
                seatStatus.setSeatCol(col);
                seatStatus.setSeatCode(seatCode);
            }

            seatStatus.setStatus(status);
            seatStatus.setUserId(userId);
            seatStatus.setLockExpireTime(LocalDateTime.now().plusSeconds(Constants.SEAT_LOCK_EXPIRE_TIME));

            if (seatStatus.getId() == null) {
                seatStatusMapper.insert(seatStatus);
            } else {
                seatStatusMapper.updateById(seatStatus);
            }
        }
    }

    /**
     * Generate order number
     */
    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Generate ticket number
     */
    private String generateTicketNo() {
        return "TKT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Convert Order entity to OrderVO
     */
    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        // Get schedule info
        MovieSchedule schedule = scheduleMapper.selectById(order.getScheduleId());
        if (schedule != null) {
            Movie movie = movieMapper.selectById(schedule.getMovieId());
            Hall hall = hallMapper.selectById(schedule.getHallId());
            Cinema cinema = hall != null ? cinemaMapper.selectById(hall.getCinemaId()) : null;

            vo.setMovieTitle(movie != null ? movie.getTitle() : null);
            vo.setMoviePoster(movie != null ? movie.getPoster() : null);
            vo.setHallName(hall != null ? hall.getName() : null);
            vo.setHallType(hall != null ? hall.getType() : null);
            vo.setCinemaName(cinema != null ? cinema.getName() : null);
            vo.setStartTime(schedule.getStartTime());
        }

        // Parse seats
        try {
            List<CreateOrderDTO.SeatSelection> seats = objectMapper.readValue(
                    order.getSeats(), new TypeReference<List<CreateOrderDTO.SeatSelection>>() {}
            );
            List<OrderVO.SeatInfo> seatInfos = seats.stream().map(s -> {
                OrderVO.SeatInfo info = new OrderVO.SeatInfo();
                info.setRow(s.getRow());
                info.setCol(s.getCol());
                info.setSeatCode(s.getSeatCode());
                return info;
            }).collect(Collectors.toList());
            vo.setSeats(seatInfos);
        } catch (Exception e) {
            log.error("Error parsing seats for order: {}", order.getId(), e);
            vo.setSeats(new ArrayList<>());
        }

        return vo;
    }

    /**
     * Get movie ID by schedule ID
     */
    private Long getMovieIdByScheduleId(Long scheduleId) {
        MovieSchedule schedule = scheduleMapper.selectById(scheduleId);
        return schedule != null ? schedule.getMovieId() : null;
    }

    @Override
    @Transactional
    public void requestRefund(Long userId, RefundRequestDTO request) {
        // Get order
        Order order = orderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException(ResponseCode.ORDER_NOT_FOUND);
        }

        // Verify ownership
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResponseCode.FORBIDDEN);
        }

        // Check order status - only paid orders can be refunded
        if (order.getStatus() != Constants.ORDER_STATUS_PAID) {
            throw new BusinessException(ResponseCode.ORDER_CANNOT_CANCEL);
        }

        // Get schedule to check showtime
        MovieSchedule schedule = scheduleMapper.selectById(order.getScheduleId());
        if (schedule == null) {
            throw new BusinessException(ResponseCode.SCHEDULE_NOT_FOUND);
        }

        // Check if it's too late to refund (must be at least 30 minutes before showtime)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime showtime = schedule.getStartTime();
        LocalDateTime refundDeadline = showtime.minusMinutes(Constants.REFUND_TIME_LIMIT);

        if (now.isAfter(refundDeadline)) {
            throw new BusinessException(ResponseCode.ERROR,
                "Refund not allowed less than " + Constants.REFUND_TIME_LIMIT + " minutes before showtime");
        }

        // Create refund record
        RefundRecord refundRecord = new RefundRecord();
        refundRecord.setOrderId(order.getId());
        refundRecord.setOrderNo(order.getOrderNo());
        refundRecord.setUserId(userId);
        refundRecord.setRefundAmount(order.getFinalAmount());
        refundRecord.setPointsRefunded(order.getPointsUsed());
        refundRecord.setCouponReturned(order.getCouponId() != null ? 1 : 0);
        refundRecord.setReason(request.getReason());
        refundRecord.setStatus(Constants.REFUND_STATUS_APPROVED); // Auto-approve for now
        refundRecord.setApproveTime(LocalDateTime.now());
        refundRecord.setRefundTime(LocalDateTime.now());

        refundRecordMapper.insert(refundRecord);

        // Update order status to refunded
        order.setStatus(Constants.ORDER_STATUS_REFUNDED);
        orderMapper.updateById(order);

        // Refund points if used
        if (order.getPointsUsed() != null && order.getPointsUsed() > 0) {
            VipMember vipMember = vipMemberMapper.selectOne(
                new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
            );
            if (vipMember != null) {
                vipMember.setPoints(vipMember.getPoints() + order.getPointsUsed());
                vipMemberMapper.updateById(vipMember);
            }
        }

        // Return coupon if used
        if (order.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(order.getCouponId());
            if (userCoupon != null) {
                userCoupon.setStatus(Constants.COUPON_STATUS_UNUSED);
                userCouponMapper.updateById(userCoupon);
            }
        }

        // Release seats
        try {
            List<CreateOrderDTO.SeatSelection> seats = objectMapper.readValue(
                order.getSeats(), new TypeReference<List<CreateOrderDTO.SeatSelection>>() {}
            );
            List<String> seatCodes = seats.stream()
                .map(CreateOrderDTO.SeatSelection::getSeatCode)
                .collect(Collectors.toList());
            updateSeatStatus(order.getScheduleId(), seatCodes, Constants.SEAT_STATUS_AVAILABLE, null);
            unlockSeats(order.getScheduleId(), seatCodes);
        } catch (Exception e) {
            log.error("Error releasing seats for refund: {}", order.getId(), e);
        }

        log.info("Order {} refunded successfully for user {}", order.getOrderNo(), userId);
    }
}
