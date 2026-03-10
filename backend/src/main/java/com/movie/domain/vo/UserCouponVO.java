package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * User Coupon VO
 */
@Data
public class UserCouponVO {
    private Long id;
    private Long templateId;
    private String couponName;
    private Integer type;
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;
    private Integer status;
    private LocalDateTime expireTime;
    private Boolean canUse;
}
