package com.movie.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * User Message VO
 */
@Data
public class UserMessageVO {
    private Long id;
    private Integer type;
    private String typeText; // 订单、优惠券、系统、促销
    private String title;
    private String content;
    private Long relatedId;
    private Boolean isRead;
    private LocalDateTime createTime;
    private String timeAgo; // Relative time display, e.g., "3 minutes ago"
}
