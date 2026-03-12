package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.domain.entity.*;
import com.movie.domain.vo.*;
import com.movie.mapper.*;
import com.movie.service.AdminAnalyticsService;
import com.movie.service.RecommendationStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin Analytics Service Implementation
 * 管理员数据分析服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAnalyticsServiceImpl implements AdminAnalyticsService {

    private final RecommendationStatisticsService statisticsService;
    private final UserMapper userMapper;
    private final MovieMapper movieMapper;
    private final OrderMapper orderMapper;
    private final MovieReviewMapper movieReviewMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final UserBehaviorMapper userBehaviorMapper;
    private final RecommendationExposureMapper exposureMapper;
    private final RecommendationClickMapper clickMapper;
    private final RecommendationConversionMapper conversionMapper;
    private final VipMemberMapper vipMemberMapper;

    @Override
    public AnalyticsDashboardVO getDashboard() {
        return getDashboard(7); // 默认7天
    }

    @Override
    public AnalyticsDashboardVO getDashboard(Integer days) {
        AnalyticsDashboardVO dashboard = new AnalyticsDashboardVO();

        // 1. 推荐系统统计
        dashboard.setRecommendationStats(statisticsService.getOverallStatistics());

        // 2. 用户观影偏好分布
        dashboard.setGenrePreferenceDistribution(calculateGenrePreference(days));

        // 3. 热门类型排行
        dashboard.setTopGenres(getTopGenres(days));

        // 4. 每日趋势
        dashboard.setWeeklyTrend(getDailyTrend(days));

        // 5. 用户行为统计
        dashboard.setUserBehaviorStats(calculateUserBehaviorStats());

        // 6. 系统健康度评分
        dashboard.setSystemHealthScore(calculateSystemHealthScore(dashboard));

        // 7. 优化建议
        dashboard.setOptimizationSuggestions(generateOptimizationSuggestions(dashboard));

        return dashboard;
    }

    /**
     * 计算用户观影偏好分布
     */
    private Map<String, Long> calculateGenrePreference(Integer days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);

        // 统计订单中的电影类型
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 1) // 已支付
                        .ge(Order::getCreateTime, startTime)
        );

        Map<String, Long> genreCount = new HashMap<>();

        for (Order order : orders) {
            // 获取电影信息（这里需要根据scheduleId获取movieId）
            // 简化处理：直接统计user_behavior中的类型偏好
        }

        // 从用户行为中统计类型偏好
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(
                new LambdaQueryWrapper<UserBehavior>()
                        .ge(UserBehavior::getCreateTime, startTime)
                        .in(UserBehavior::getBehaviorType,
                             Arrays.asList(1, 2, 3)) // VIEW, FAVORITE, PURCHASE
                        .last("LIMIT 1000")
        );

        Set<Long> movieIds = behaviors.stream()
                .map(UserBehavior::getMovieId)
                .collect(Collectors.toSet());

        if (!movieIds.isEmpty()) {
            List<Movie> movies = movieMapper.selectBatchIds(new ArrayList<>(movieIds));

            for (Movie movie : movies) {
                if (movie.getGenre() != null) {
                    String[] genres = movie.getGenre().split(",");
                    for (String genre : genres) {
                        genreCount.merge(genre.trim(), 1L, Long::sum);
                    }
                }
            }
        }

        // 排序并取前10
        return genreCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * 获取热门类型排行
     */
    private List<GenreStatsVO> getTopGenres(Integer days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);

        // 获取所有电影
        List<Movie> movies = movieMapper.selectList(
                new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
        );

        Map<String, GenreStatsVO> genreStatsMap = new HashMap<>();

        for (Movie movie : movies) {
            if (movie.getGenre() == null) continue;

            String[] genres = movie.getGenre().split(",");
            for (String genre : genres) {
                String g = genre.trim();

                genreStatsMap.computeIfAbsent(g, k -> {
                    GenreStatsVO stats = new GenreStatsVO();
                    stats.setGenre(g);
                    stats.setOrderCount(0L);
                    stats.setReviewCount(0L);
                    stats.setFavoriteCount(0L);
                    return stats;
                });

                GenreStatsVO stats = genreStatsMap.get(g);

                // 统计订单数（简化处理，实际需要join查询）
                // 统计评论数
                Long reviewCount = movieReviewMapper.selectCount(
                        new LambdaQueryWrapper<MovieReview>()
                                .eq(MovieReview::getMovieId, movie.getId())
                                .ge(MovieReview::getCreateTime, startTime)
                );
                stats.setReviewCount(stats.getReviewCount() + reviewCount);

                // 统计收藏数
                Long favoriteCount = userFavoriteMapper.selectCount(
                        new LambdaQueryWrapper<UserFavorite>()
                                .eq(UserFavorite::getMovieId, movie.getId())
                );
                stats.setFavoriteCount(stats.getFavoriteCount() + favoriteCount);

                // 计算平均评分
                if (movie.getRating() != null) {
                    double currentAvg = stats.getAvgRating() != null ? stats.getAvgRating() : 0.0;
                    double newAvg = (currentAvg + movie.getRating().doubleValue()) / 2.0;
                    stats.setAvgRating(Math.round(newAvg * 10) / 10.0);
                } else {
                    stats.setAvgRating(stats.getAvgRating() != null ? stats.getAvgRating() : 0.0);
                }
            }
        }

        // 排序并返回前10
        return genreStatsMap.values().stream()
                .sorted((a, b) -> Long.compare(b.getOrderCount(), a.getOrderCount()))
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * 获取每日趋势
     */
    private List<DailyTrendVO> getDailyTrend(Integer days) {
        List<DailyTrendVO> trend = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime startTime = date.atStartOfDay();
            LocalDateTime endTime = date.plusDays(1).atStartOfDay();

            DailyTrendVO dailyTrend = new DailyTrendVO();
            dailyTrend.setDate(date);

            // 统计展示次数
            Long exposures = exposureMapper.selectCount(
                    new LambdaQueryWrapper<RecommendationExposure>()
                            .ge(RecommendationExposure::getCreatedTime, startTime)
                            .lt(RecommendationExposure::getCreatedTime, endTime)
            );
            dailyTrend.setExposures(exposures);

            // 统计点击次数
            Long clicks = clickMapper.selectCount(
                    new LambdaQueryWrapper<RecommendationClick>()
                            .ge(RecommendationClick::getCreatedTime, startTime)
                            .lt(RecommendationClick::getCreatedTime, endTime)
            );
            dailyTrend.setClicks(clicks);

            // 统计转化次数
            Long conversions = conversionMapper.selectCount(
                    new LambdaQueryWrapper<RecommendationConversion>()
                            .ge(RecommendationConversion::getCreatedTime, startTime)
                            .lt(RecommendationConversion::getCreatedTime, endTime)
            );
            dailyTrend.setConversions(conversions);

            // 计算比率
            if (exposures > 0) {
                dailyTrend.setClickRate(BigDecimal.valueOf(clicks * 100.0 / exposures)
                        .setScale(2, RoundingMode.HALF_UP));
                dailyTrend.setConversionRate(BigDecimal.valueOf(conversions * 100.0 / exposures)
                        .setScale(2, RoundingMode.HALF_UP));
            } else {
                dailyTrend.setClickRate(BigDecimal.ZERO);
                dailyTrend.setConversionRate(BigDecimal.ZERO);
            }

            trend.add(dailyTrend);
        }

        return trend;
    }

    /**
     * 计算用户行为统计
     */
    private UserBehaviorStatsVO calculateUserBehaviorStats() {
        UserBehaviorStatsVO stats = new UserBehaviorStatsVO();

        // 总用户数
        Long totalUsers = userMapper.selectCount(null);
        stats.setTotalUsers(totalUsers);

        // 活跃用户数（最近7天有行为）
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<UserBehavior> activeBehaviors = userBehaviorMapper.selectList(
                new LambdaQueryWrapper<UserBehavior>()
                        .ge(UserBehavior::getCreateTime, sevenDaysAgo)
                        .select(UserBehavior::getUserId)
                        .groupBy(UserBehavior::getUserId)
        );
        Long activeUsers = (long) activeBehaviors.size();
        stats.setActiveUsers(activeUsers);

        // 平均每用户观看电影数
        List<UserBehavior> viewBehaviors = userBehaviorMapper.selectList(
                new LambdaQueryWrapper<UserBehavior>()
                        .eq(UserBehavior::getBehaviorType, 1) // VIEW
        );
        if (totalUsers > 0) {
            stats.setAvgMoviesPerUser(Math.round(viewBehaviors.size() * 100.0 / totalUsers) / 100.0);
        } else {
            stats.setAvgMoviesPerUser(0.0);
        }

        // 平均每用户评论数
        Long totalReviews = movieReviewMapper.selectCount(null);
        if (totalUsers > 0) {
            stats.setAvgReviewsPerUser(Math.round(totalReviews * 100.0 / totalUsers) / 100.0);
        } else {
            stats.setAvgReviewsPerUser(0.0);
        }

        // VIP用户数
        LocalDateTime now = LocalDateTime.now();
        Long vipUsers = vipMemberMapper.selectCount(
                new LambdaQueryWrapper<VipMember>()
                        .gt(VipMember::getExpireTime, now)
                        .gt(VipMember::getVipLevel, 0)
        );
        stats.setVipUsers(vipUsers);

        // VIP用户占比
        if (totalUsers > 0) {
            stats.setVipUserRatio(BigDecimal.valueOf(vipUsers * 100.0 / totalUsers)
                    .setScale(2, RoundingMode.HALF_UP));
        } else {
            stats.setVipUserRatio(BigDecimal.ZERO);
        }

        return stats;
    }

    /**
     * 计算系统健康度评分
     */
    private Double calculateSystemHealthScore(AnalyticsDashboardVO dashboard) {
        double score = 0.0;

        // 推荐效果评分 (40%)
        Double effectivenessScore = dashboard.getRecommendationStats().getEffectivenessScore();
        if (effectivenessScore != null) {
            score += effectivenessScore * 0.4;
        }

        // 用户活跃度 (30%)
        long totalUsers = dashboard.getUserBehaviorStats().getTotalUsers();
        long activeUsers = dashboard.getUserBehaviorStats().getActiveUsers();
        if (totalUsers > 0) {
            double activeRatio = (double) activeUsers / totalUsers;
            score += activeRatio * 30.0;
        }

        // VIP转化率 (20%)
        BigDecimal vipRatio = dashboard.getUserBehaviorStats().getVipUserRatio();
        if (vipRatio != null) {
            score += vipRatio.doubleValue() * 0.2;
        }

        // 系统稳定性 (10%)
        score += 10.0; // 假设系统稳定

        return Math.min(Math.round(score * 100) / 100.0, 100.0);
    }

    /**
     * 生成优化建议
     */
    private List<String> generateOptimizationSuggestions(AnalyticsDashboardVO dashboard) {
        List<String> suggestions = new ArrayList<>();

        // 检查推荐效果
        Double effectivenessScore = dashboard.getRecommendationStats().getEffectivenessScore();
        if (effectivenessScore != null && effectivenessScore < 60.0) {
            suggestions.add("推荐系统效果评分较低，建议调整推荐算法权重或增加用户行为数据收集");
        }

        // 检查点击率
        BigDecimal clickRate = dashboard.getRecommendationStats().getClickRate();
        if (clickRate != null && clickRate.doubleValue() < 5.0) {
            suggestions.add("推荐点击率低于5%，建议优化推荐理由展示，增加用户信任度");
        }

        // 检查转化率
        BigDecimal conversionRate = dashboard.getRecommendationStats().getConversionRate();
        if (conversionRate != null && conversionRate.doubleValue() < 1.0) {
            suggestions.add("推荐转化率低于1%，建议优化电影详情页信息和购票流程");
        }

        // 检查VIP占比
        BigDecimal vipRatio = dashboard.getUserBehaviorStats().getVipUserRatio();
        if (vipRatio != null && vipRatio.doubleValue() < 10.0) {
            suggestions.add("VIP用户占比较低，建议加强VIP特权推广和优惠券活动");
        }

        // 检查活跃度
        long totalUsers = dashboard.getUserBehaviorStats().getTotalUsers();
        long activeUsers = dashboard.getUserBehaviorStats().getActiveUsers();
        if (totalUsers > 0 && (double) activeUsers / totalUsers < 0.3) {
            suggestions.add("用户活跃度低于30%，建议增加运营活动，提升用户粘性");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("系统运行良好，继续保持！");
        }

        return suggestions;
    }
}
