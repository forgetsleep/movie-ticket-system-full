package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Analytics Dashboard VO
 * 数据分析面板视图对象
 */
@Data
public class AnalyticsDashboardVO {

    /**
     * 推荐系统整体统计
     */
    private RecommendationStatisticsVO recommendationStats;

    /**
     * 用户观影偏好分布
     * key: 类型名称, value: 数量
     */
    private Map<String, Long> genrePreferenceDistribution;

    /**
     * 热门类型排行（按订单数）
     */
    private List<GenreStatsVO> topGenres;

    /**
     * 推荐效果趋势（最近7天）
     */
    private List<DailyTrendVO> weeklyTrend;

    /**
     * 用户行为统计
     */
    private UserBehaviorStatsVO userBehaviorStats;

    /**
     * 系统健康度评分
     */
    private Double systemHealthScore;

    /**
     * 优化建议
     */
    private List<String> optimizationSuggestions;
}
