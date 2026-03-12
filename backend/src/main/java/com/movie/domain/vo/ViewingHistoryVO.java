package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Viewing History VO
 * 观影历史视图对象
 */
@Data
public class ViewingHistoryVO {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 电影ID
     */
    private Long movieId;

    /**
     * 电影名称
     */
    private String movieName;

    /**
     * 电影海报
     */
    private String moviePoster;

    /**
     * 类型
     */
    private String genre;

    /**
     * 评分
     */
    private Double rating;

    /**
     * 影院名称
     */
    private String cinemaName;

    /**
     * 观影日期
     */
    private LocalDate viewingDate;

    /**
     * 放映时间
     */
    private String showTime;

    /**
     * 座位信息
     */
    private String seats;

    /**
     * 消费金额
     */
    private BigDecimal amount;

    /**
     * 订单状态：0-待支付 1-已支付 2-已取消 3-已退款
     */
    private Integer orderStatus;

    /**
     * 是否已评论
     */
    private Boolean hasReviewed;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
