package com.movie.domain.vo;

import lombok.Data;

/**
 * Message Statistics VO
 */
@Data
public class MessageStatisticsVO {
    private Long totalCount;
    private Long unreadCount;
    private Long orderCount;
    private Long couponCount;
    private Long systemCount;
    private Long promotionCount;
    private Long reviewLikeCount;
}
