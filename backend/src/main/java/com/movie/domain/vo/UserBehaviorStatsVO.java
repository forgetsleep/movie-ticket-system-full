package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * User Behavior Stats VO
 * 用户行为统计视图对象
 */
@Data
public class UserBehaviorStatsVO {
    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 活跃用户数（最近7天有行为）
     */
    private Long activeUsers;

    /**
     * 平均每用户观看电影数
     */
    private Double avgMoviesPerUser;

    /**
     * 平均每用户评论数
     */
    private Double avgReviewsPerUser;

    /**
     * VIP用户数
     */
    private Long vipUsers;

    /**
     * VIP用户占比
     */
    private BigDecimal vipUserRatio;
}
