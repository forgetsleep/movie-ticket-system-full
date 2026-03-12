package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * User Profile VO
 * 用户个人资料视图对象
 */
@Data
public class UserProfileVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 会员状态：0-非会员 1-VIP会员
     */
    private Integer vipStatus;

    /**
     * 会员等级
     */
    private String memberLevel;

    /**
     * 积分
     */
    private Integer points;

    /**
     * 观影总数
     */
    private Long totalViewings;

    /**
     * 总消费金额
     */
    private BigDecimal totalSpending;

    /**
     * 收藏数量
     */
    private Long favoriteCount;

    /**
     * 评论数量
     */
    private Long reviewCount;

    /**
     * 观影时长（小时）
     */
    private Long totalViewingHours;

    /**
     * 最喜爱的类型
     */
    private String favoriteGenre;

    /**
     * 最近观影记录（前5条）
     */
    private List<ViewingHistoryVO> recentViewings;

    /**
     * 类型偏好分布
     */
    private Map<String, Long> genrePreference;

    /**
     * 观影趋势（最近12个月）
     */
    private List<MonthlyViewingVO> monthlyTrend;
}
