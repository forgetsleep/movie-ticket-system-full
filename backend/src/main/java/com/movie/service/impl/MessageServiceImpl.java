package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.dto.MessageQueryDTO;
import com.movie.domain.dto.SendMessageDTO;
import com.movie.domain.entity.*;
import com.movie.domain.vo.MessageStatisticsVO;
import com.movie.domain.vo.UserMessageVO;
import com.movie.mapper.*;
import com.movie.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Message Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final UserMessageMapper userMessageMapper;
    private final UserMapper userMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final VipMemberMapper vipMemberMapper;

    @Override
    public Page<UserMessageVO> getUserMessages(Long userId, MessageQueryDTO queryDTO) {
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMessage::getUserId, userId);

        // Filter by type
        if (queryDTO.getType() != null) {
            wrapper.eq(UserMessage::getType, queryDTO.getType());
        }

        // Filter by read status
        if (queryDTO.getIsRead() != null) {
            wrapper.eq(UserMessage::getIsRead, queryDTO.getIsRead());
        }

        // Order by create time desc
        wrapper.orderByDesc(UserMessage::getCreateTime);

        // Pagination
        Page<UserMessage> messagePage = userMessageMapper.selectPage(
                new Page<>(queryDTO.getPage(), queryDTO.getSize()),
                wrapper
        );

        // Convert to VO
        Page<UserMessageVO> voPage = new Page<>();
        BeanUtils.copyProperties(messagePage, voPage);
        voPage.setRecords(messagePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public MessageStatisticsVO getMessageStatistics(Long userId) {
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMessage::getUserId, userId);

        List<UserMessage> allMessages = userMessageMapper.selectList(wrapper);

        MessageStatisticsVO stats = new MessageStatisticsVO();
        stats.setTotalCount((long) allMessages.size());
        stats.setUnreadCount(allMessages.stream().filter(m -> !m.getIsRead()).count());
        stats.setOrderCount(allMessages.stream().filter(m -> m.getType() == 1).count());
        stats.setCouponCount(allMessages.stream().filter(m -> m.getType() == 2).count());
        stats.setSystemCount(allMessages.stream().filter(m -> m.getType() == 3).count());
        stats.setPromotionCount(allMessages.stream().filter(m -> m.getType() == 4).count());
        stats.setReviewLikeCount(allMessages.stream().filter(m -> m.getType() == 5).count());

        return stats;
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return userMessageMapper.selectCount(
                new LambdaQueryWrapper<UserMessage>()
                        .eq(UserMessage::getUserId, userId)
                        .eq(UserMessage::getIsRead, false)
        );
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long messageId) {
        UserMessage message = userMessageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND);
        }

        if (!message.getUserId().equals(userId)) {
            throw new BusinessException(ResponseCode.FORBIDDEN);
        }

        message.setIsRead(true);
        userMessageMapper.updateById(message);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<UserMessage> unreadMessages = userMessageMapper.selectList(
                new LambdaQueryWrapper<UserMessage>()
                        .eq(UserMessage::getUserId, userId)
                        .eq(UserMessage::getIsRead, false)
        );

        unreadMessages.forEach(msg -> msg.setIsRead(true));
        unreadMessages.forEach(userMessageMapper::updateById);
    }

    @Override
    @Transactional
    public void deleteMessage(Long userId, Long messageId) {
        UserMessage message = userMessageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND);
        }

        if (!message.getUserId().equals(userId)) {
            throw new BusinessException(ResponseCode.FORBIDDEN);
        }

        userMessageMapper.deleteById(messageId);
    }

    @Override
    @Transactional
    public void sendSystemMessage(SendMessageDTO messageDTO) {
        // Broadcast to all users
        if (messageDTO.getUserId() == 0) {
            List<User> allUsers = userMapper.selectList(
                    new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
            );

            for (User user : allUsers) {
                createMessage(user.getId(), 3, messageDTO.getTitle(),
                        messageDTO.getContent(), messageDTO.getRelatedId());
            }
        } else {
            // Send to specific user
            createMessage(messageDTO.getUserId(), 3, messageDTO.getTitle(),
                    messageDTO.getContent(), messageDTO.getRelatedId());
        }
    }

    @Override
    public void sendOrderMessage(Long userId, Long orderId, String title, String content) {
        createMessage(userId, 1, title, content, orderId);
    }

    @Override
    public void sendCouponMessage(Long userId, Long couponId, String title, String content) {
        createMessage(userId, 2, title, content, couponId);
    }

    @Override
    @Transactional
    public void sendPromotionMessage(Integer vipLevel, String title, String content) {
        // Get users with specified VIP level
        List<VipMember> vipMembers = vipMemberMapper.selectList(
                new LambdaQueryWrapper<VipMember>()
                        .eq(VipMember::getVipLevel, vipLevel)
        );

        for (VipMember vip : vipMembers) {
            createMessage(vip.getUserId(), 4, title, content, null);
        }
    }

    @Override
    public void sendReviewLikeMessage(Long reviewUserId, Long reviewId, String likerUsername, String movieTitle) {
        String title = "影评收到新点赞";
        String content = String.format("用户「%s」赞了你在《%s》下的影评", likerUsername, movieTitle);
        createMessage(reviewUserId, 5, title, content, reviewId);
        log.info("Sent review like notification to user {} for review {} from liker {}",
                reviewUserId, reviewId, likerUsername);
    }

    @Override
    @Transactional
    public void checkExpiringCoupons() {
        // Find coupons expiring in 3 days
        LocalDateTime threeDaysLater = LocalDateTime.now().plusDays(3);

        List<UserCoupon> expiringCoupons = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getStatus, 0) // Unused
                        .le(UserCoupon::getExpireTime, threeDaysLater)
                        .ge(UserCoupon::getExpireTime, LocalDateTime.now())
        );

        for (UserCoupon coupon : expiringCoupons) {
            // Check if notification already sent today
            boolean alreadyNotified = userMessageMapper.selectCount(
                    new LambdaQueryWrapper<UserMessage>()
                            .eq(UserMessage::getUserId, coupon.getUserId())
                            .eq(UserMessage::getType, 2)
                            .eq(UserMessage::getRelatedId, coupon.getId())
                            .ge(UserMessage::getCreateTime, LocalDateTime.now().toLocalDate().atStartOfDay())
            ) > 0;

            if (!alreadyNotified) {
                CouponTemplate template = couponTemplateMapper.selectById(coupon.getTemplateId());
                if (template != null) {
                    String title = "优惠券即将过期提醒";
                    String content = String.format("您的优惠券「%s」将于 %s 过期，请尽快使用",
                            template.getName(),
                            coupon.getExpireTime().toLocalDate());

                    createMessage(coupon.getUserId(), 2, title, content, coupon.getId());
                    log.info("Sent expiring coupon notification to user {} for coupon {}",
                            coupon.getUserId(), coupon.getId());
                }
            }
        }
    }

    /**
     * Create message helper method
     */
    private void createMessage(Long userId, Integer type, String title, String content, Long relatedId) {
        UserMessage message = new UserMessage();
        message.setUserId(userId);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setIsRead(false);
        userMessageMapper.insert(message);
    }

    /**
     * Convert UserMessage to UserMessageVO
     */
    private UserMessageVO convertToVO(UserMessage message) {
        UserMessageVO vo = new UserMessageVO();
        BeanUtils.copyProperties(message, vo);

        // Set type text
        vo.setTypeText(getTypeText(message.getType()));

        // Set relative time
        vo.setTimeAgo(getTimeAgo(message.getCreateTime()));

        return vo;
    }

    private String getTypeText(Integer type) {
        if (type == null) return "通知";
        return switch (type) {
            case 1 -> "订单";
            case 2 -> "优惠券";
            case 3 -> "系统";
            case 4 -> "促销";
            case 5 -> "点赞";
            default -> "通知";
        };
    }

    private String getTimeAgo(LocalDateTime dateTime) {
        if (dateTime == null) return "";

        long minutes = ChronoUnit.MINUTES.between(dateTime, LocalDateTime.now());
        if (minutes < 60) return minutes + "分钟前";

        long hours = ChronoUnit.HOURS.between(dateTime, LocalDateTime.now());
        if (hours < 24) return hours + "小时前";

        long days = ChronoUnit.DAYS.between(dateTime, LocalDateTime.now());
        if (days < 30) return days + "天前";

        return dateTime.toLocalDate().toString();
    }
}
