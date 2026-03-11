package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Refund Record VO
 */
@Data
public class RefundRecordVO {
    private Long id;
    private Long orderId;
    private String orderNo;
    private String movieTitle;
    private BigDecimal refundAmount;
    private Integer pointsRefunded;
    private String reason;
    private Integer status;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime approveTime;
    private LocalDateTime refundTime;
}
