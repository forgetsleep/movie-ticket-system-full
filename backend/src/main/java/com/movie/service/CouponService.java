package com.movie.service;

import com.movie.domain.vo.CouponTemplateVO;
import com.movie.domain.vo.UserCouponVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Coupon Service Interface
 */
public interface CouponService {

    /**
     * Get available coupon templates
     */
    List<CouponTemplateVO> getAvailableTemplates();

    /**
     * Get user coupons
     */
    List<UserCouponVO> getUserCoupons(Long userId);

    /**
     * Get available user coupons
     */
    List<UserCouponVO> getAvailableUserCoupons(Long userId, BigDecimal orderAmount);

    /**
     * Claim coupon
     */
    void claimCoupon(Long userId, Long templateId);

    /**
     * Get coupon template detail
     */
    CouponTemplateVO getTemplateDetail(Long templateId);
}
