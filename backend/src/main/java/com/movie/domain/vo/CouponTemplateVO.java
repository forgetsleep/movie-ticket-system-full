package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Coupon Template VO
 */
@Data
public class CouponTemplateVO {
    private Long id;
    private String name;
    private Integer type;
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;
    private Integer remainingStock;
    private Integer perUserLimit;
    private Integer validDays;
    private Integer vipLevel;
    private Integer status;
}
