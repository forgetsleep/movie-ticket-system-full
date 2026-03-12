package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.domain.entity.*;
import com.movie.domain.vo.*;
import com.movie.mapper.*;
import com.movie.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * User Profile Service Implementation
 * 用户个人资料服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final MovieReviewMapper reviewMapper;
    private final UserFavoriteMapper favoriteMapper;
    private final MovieScheduleMapper scheduleMapper;
    private final MovieMapper movieMapper;
    private final CinemaMapper cinemaMapper;
    private final HallMapper hallMapper;

    @Override
    public UserProfileVO getUserProfile(Long userId) {
        UserProfileVO profile = new UserProfileVO();

        // 获取用户基本信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }

        profile.setUserId(userId);
        profile.setUsername(user.getUsername());
        profile.setNickname(user.getNickname());
        profile.setAvatar(user.getAvatar());
        profile.setVipStatus(0); // 默认非VIP
        profile.setMemberLevel("普通会员"); // 默认等级
        profile.setPoints(0); // 默认积分

        // 获取观影统计
        Map<String, Object> stats = getViewingStats(userId);
        profile.setTotalViewings((Long) stats.get("totalViewings"));
        profile.setTotalSpending((BigDecimal) stats.get("totalSpending"));
        profile.setTotalViewingHours((Long) stats.get("totalViewingHours"));
        profile.setFavoriteCount(getFavoriteCount(userId));
        profile.setReviewCount(getReviewCount(userId));

        // 获取最爱的类型
        profile.setFavoriteGenre(getFavoriteGenre(userId));

        // 获取类型偏好分布
        profile.setGenrePreference(getGenrePreference(userId));

        // 获取最近观影记录（前5条）
        profile.setRecentViewings(getViewingHistory(userId, 1, 5));

        // 获取月度趋势（最近6个月）
        profile.setMonthlyTrend(getMonthlyViewingTrend(userId, 6));

        return profile;
    }

    @Override
    public List<ViewingHistoryVO> getViewingHistory(Long userId, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;

        // 查询用户的已支付订单
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getUserId, userId)
                .eq(Order::getStatus, 1) // 1-已支付
                .orderByDesc(Order::getCreateTime)
                .last("LIMIT " + offset + ", " + pageSize);

        List<Order> orders = orderMapper.selectList(orderWrapper);

        return orders.stream().map(this::convertToViewingHistoryVO).collect(Collectors.toList());
    }

    @Override
    public Long getViewingHistoryCount(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .eq(Order::getStatus, 1);
        return orderMapper.selectCount(wrapper);
    }

    @Override
    public Map<String, Long> getGenrePreference(Long userId) {
        // 查询用户所有已支付订单
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getUserId, userId)
                .eq(Order::getStatus, 1);
        List<Order> orders = orderMapper.selectList(orderWrapper);

        // 统计各类型观看次数
        Map<String, Long> genreCount = new HashMap<>();
        for (Order order : orders) {
            MovieSchedule schedule = scheduleMapper.selectById(order.getScheduleId());
            if (schedule != null) {
                Movie movie = movieMapper.selectById(schedule.getMovieId());
                if (movie != null && movie.getGenre() != null) {
                    String[] genres = movie.getGenre().split("/");
                    for (String genre : genres) {
                        genre = genre.trim();
                        genreCount.put(genre, genreCount.getOrDefault(genre, 0L) + 1);
                    }
                }
            }
        }

        return genreCount;
    }

    @Override
    public List<MonthlyViewingVO> getMonthlyViewingTrend(Long userId, Integer months) {
        months = Math.min(months, 12); // 最多12个月
        List<MonthlyViewingVO> trend = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            YearMonth yearMonth = YearMonth.now().minusMonths(i);
            LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

            // 查询该月的订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getUserId, userId)
                    .eq(Order::getStatus, 1)
                    .between(Order::getCreateTime, startOfMonth, endOfMonth);

            List<Order> orders = orderMapper.selectList(wrapper);

            MonthlyViewingVO monthly = new MonthlyViewingVO();
            monthly.setYearMonth(yearMonth);
            monthly.setViewingCount((long) orders.size());
            monthly.setSpending(orders.stream()
                    .map(Order::getFinalAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            monthly.setMovieCount((long) orders.stream()
                    .map(Order::getScheduleId)
                    .distinct()
                    .count());

            trend.add(monthly);
        }

        return trend;
    }

    @Override
    public String getFavoriteGenre(Long userId) {
        Map<String, Long> genrePreference = getGenrePreference(userId);
        return genrePreference.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("未设定");
    }

    @Override
    public Map<String, Object> getViewingStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 查询用户所有已支付订单
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getUserId, userId)
                .eq(Order::getStatus, 1);
        List<Order> orders = orderMapper.selectList(orderWrapper);

        // 观影总数
        stats.put("totalViewings", (long) orders.size());

        // 总消费金额
        BigDecimal totalSpending = orders.stream()
                .map(Order::getFinalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalSpending", totalSpending);

        // 观影时长（假设每部电影2小时）
        long totalHours = orders.size() * 2L;
        stats.put("totalViewingHours", totalHours);

        return stats;
    }

    /**
     * 将订单转换为观影历史VO
     */
    private ViewingHistoryVO convertToViewingHistoryVO(Order order) {
        ViewingHistoryVO vo = new ViewingHistoryVO();
        vo.setOrderId(order.getId());
        vo.setAmount(order.getFinalAmount());
        vo.setOrderStatus(order.getStatus());
        vo.setSeats(order.getSeats());
        vo.setCreateTime(order.getCreateTime());

        // 获取排期信息
        MovieSchedule schedule = scheduleMapper.selectById(order.getScheduleId());
        if (schedule != null) {
            // 从startTime提取日期和时间
            LocalDateTime startTime = schedule.getStartTime();
            if (startTime != null) {
                vo.setViewingDate(startTime.toLocalDate());
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                vo.setShowTime(startTime.format(timeFormatter));
            }

            // 获取电影信息
            Movie movie = movieMapper.selectById(schedule.getMovieId());
            if (movie != null) {
                vo.setMovieId(movie.getId());
                vo.setMovieName(movie.getTitle());
                vo.setMoviePoster(movie.getPoster());
                vo.setGenre(movie.getGenre());
                // rating是BigDecimal类型，转换为Double
                if (movie.getRating() != null) {
                    vo.setRating(movie.getRating().doubleValue());
                }
            }

            // 获取影院信息（通过Hall表）
            Hall hall = hallMapper.selectById(schedule.getHallId());
            if (hall != null) {
                Cinema cinema = cinemaMapper.selectById(hall.getCinemaId());
                if (cinema != null) {
                    vo.setCinemaName(cinema.getName());
                }
            }
        }

        // 检查是否已评论（查询该用户对该电影的评论）
        if (schedule != null) {
            LambdaQueryWrapper<MovieReview> reviewWrapper = new LambdaQueryWrapper<>();
            reviewWrapper.eq(MovieReview::getUserId, order.getUserId())
                    .eq(MovieReview::getMovieId, schedule.getMovieId());
            long reviewCount = reviewMapper.selectCount(reviewWrapper);
            vo.setHasReviewed(reviewCount > 0);
        } else {
            vo.setHasReviewed(false);
        }

        return vo;
    }

    private Long getFavoriteCount(Long userId) {
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFavorite::getUserId, userId);
        return favoriteMapper.selectCount(wrapper);
    }

    private Long getReviewCount(Long userId) {
        LambdaQueryWrapper<MovieReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MovieReview::getUserId, userId);
        return reviewMapper.selectCount(wrapper);
    }
}
