package com.movie.domain.vo;

import lombok.Data;

/**
 * Genre Statistics VO
 * 类型统计视图对象
 */
@Data
public class GenreStatsVO {
    /**
     * 类型名称
     */
    private String genre;

    /**
     * 订单数量
     */
    private Long orderCount;

    /**
     * 评论数量
     */
    private Long reviewCount;

    /**
     * 收藏数量
     */
    private Long favoriteCount;

    /**
     * 平均评分
     */
    private Double avgRating;
}
