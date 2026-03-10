package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.vo.CouponTemplateVO;
import com.movie.domain.vo.UserCouponVO;
import com.movie.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Coupon Controller
 */
@Tag(name = "Coupon Management", description = "Coupon management APIs")
@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /**
     * Get available coupon templates
     */
    @Operation(summary = "Get available coupon templates")
    @GetMapping("/templates")
    public Result<List<CouponTemplateVO>> getAvailableTemplates() {
        List<CouponTemplateVO> templates = couponService.getAvailableTemplates();
        return Result.success(templates);
    }

    /**
     * Get coupon template detail
     */
    @Operation(summary = "Get coupon template detail")
    @GetMapping("/templates/{id}")
    public Result<CouponTemplateVO> getTemplateDetail(
            @Parameter(description = "Template ID") @PathVariable("id") Long id
    ) {
        CouponTemplateVO template = couponService.getTemplateDetail(id);
        return Result.success(template);
    }

    /**
     * Get user coupons
     */
    @Operation(summary = "Get user coupons")
    @GetMapping("/my")
    public Result<List<UserCouponVO>> getUserCoupons() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<UserCouponVO> coupons = couponService.getUserCoupons(userId);
        return Result.success(coupons);
    }

    /**
     * Get available user coupons for order
     */
    @Operation(summary = "Get available user coupons for order")
    @GetMapping("/available")
    public Result<List<UserCouponVO>> getAvailableCoupons(
            @Parameter(description = "Order amount") @RequestParam BigDecimal orderAmount
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<UserCouponVO> coupons = couponService.getAvailableUserCoupons(userId, orderAmount);
        return Result.success(coupons);
    }

    /**
     * Claim coupon
     */
    @Operation(summary = "Claim coupon")
    @PostMapping("/claim/{templateId}")
    public Result<Void> claimCoupon(
            @Parameter(description = "Template ID") @PathVariable("templateId") Long templateId
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        couponService.claimCoupon(userId, templateId);
        return Result.success("Coupon claimed successfully", null);
    }
}
