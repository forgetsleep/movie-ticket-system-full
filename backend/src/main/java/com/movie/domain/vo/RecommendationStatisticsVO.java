package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Recommendation Statistics VO
 * 推荐系统统计数据视图对象
 */
@Data
public class RecommendationStatisticsVO {

    /**
     * 总展示次数
     */
    private Long totalExposures;

    /**
     * 总点击次数
     */
    private Long totalClicks;

    /**
     * 总转化次数
     */
    private Long totalConversions;

    /**
     * 点击率（百分比）
     */
    private BigDecimal clickRate;

    /**
     * 转化率（百分比）
     */
    private BigDecimal conversionRate;

    /**
     * 平均每展示100次的转化数
     */
    private BigDecimal conversionsPer100Exposures;

    /**
     * 个性化推荐点击率
     */
    private BigDecimal personalizedClickRate;

    /**
     * 相似电影点击率
     */
    private BigDecimal similarClickRate;

    /**
     * 热门电影点击率
     */
    private BigDecimal hotClickRate;

    /**
     * 推荐效果评分（0-100）
     */
    private Double effectivenessScore;
}
