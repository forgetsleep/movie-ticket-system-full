package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.constants.Constants;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.entity.CouponTemplate;
import com.movie.domain.entity.UserCoupon;
import com.movie.domain.entity.VipMember;
import com.movie.domain.vo.CouponTemplateVO;
import com.movie.domain.vo.UserCouponVO;
import com.movie.mapper.CouponTemplateMapper;
import com.movie.mapper.UserCouponMapper;
import com.movie.mapper.VipMemberMapper;
import com.movie.service.CouponService;
import com.movie.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Coupon Service Implementation
 */
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponTemplateMapper couponTemplateMapper;
    private final UserCouponMapper userCouponMapper;
    private final VipMemberMapper vipMemberMapper;
    private final StringRedisTemplate redisTemplate;
    private final MessageService messageService;

    @Override
    public List<CouponTemplateVO> getAvailableTemplates() {
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponTemplate::getStatus, 1)
                .gt(CouponTemplate::getRemainingStock, 0);

        return couponTemplateMapper.selectList(wrapper).stream()
                .map(this::convertTemplateToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserCouponVO> getUserCoupons(Long userId) {
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId)
                .orderByDesc(UserCoupon::getCreateTime);

        return convertToVOList(userCouponMapper.selectList(wrapper));
    }

    @Override
    public List<UserCouponVO> getAvailableUserCoupons(Long userId, BigDecimal orderAmount) {
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, Constants.COUPON_STATUS_UNUSED)
                .gt(UserCoupon::getExpireTime, LocalDateTime.now());

        List<UserCoupon> coupons = userCouponMapper.selectList(wrapper);

        // Filter by minimum amount
        return coupons.stream()
                .filter(coupon -> {
                    CouponTemplate template = couponTemplateMapper.selectById(coupon.getTemplateId());
                    if (template == null) return false;
                    return template.getMinAmount() == null ||
                            orderAmount.compareTo(template.getMinAmount()) >= 0;
                })
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void claimCoupon(Long userId, Long templateId) {
        // Get template
        CouponTemplate template = couponTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException(ResponseCode.COUPON_NOT_FOUND);
        }

        if (template.getStatus() != 1) {
            throw new BusinessException(ResponseCode.COUPON_NOT_AVAILABLE);
        }

        // Check stock using Redis
        String stockKey = Constants.REDIS_KEY_COUPON_STOCK + templateId;

        // Get current stock from Redis or initialize from database
        String currentStock = redisTemplate.opsForValue().get(stockKey);
        if (currentStock == null) {
            // Initialize stock in Redis from database
            redisTemplate.opsForValue().set(stockKey, String.valueOf(template.getRemainingStock()), 1, TimeUnit.DAYS);
        }

        // Decrement stock
        Long remaining = redisTemplate.opsForValue().decrement(stockKey);

        if (remaining < 0) {
            redisTemplate.opsForValue().increment(stockKey);
            throw new BusinessException(ResponseCode.COUPON_LIMIT_EXCEEDED);
        }

        try {
            // Check user limit
            long claimedCount = userCouponMapper.selectCount(
                    new LambdaQueryWrapper<UserCoupon>()
                            .eq(UserCoupon::getUserId, userId)
                            .eq(UserCoupon::getTemplateId, templateId)
            );

            if (claimedCount >= template.getPerUserLimit()) {
                throw new BusinessException(ResponseCode.COUPON_LIMIT_EXCEEDED);
            }

            // Check VIP level requirement
            if (template.getVipLevel() != null && template.getVipLevel() > 1) {
                VipMember vipMember = vipMemberMapper.selectOne(
                        new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
                );
                if (vipMember == null || vipMember.getVipLevel() < template.getVipLevel()) {
                    throw new BusinessException(ResponseCode.VIP_EXPIRED, "VIP level required");
                }
            }

            // Create user coupon
            UserCoupon userCoupon = new UserCoupon();
            userCoupon.setUserId(userId);
            userCoupon.setTemplateId(templateId);
            userCoupon.setStatus(Constants.COUPON_STATUS_UNUSED);
            userCoupon.setExpireTime(LocalDateTime.now().plusDays(template.getValidDays()));

            userCouponMapper.insert(userCoupon);

            // Update template stock in database
            template.setRemainingStock(template.getRemainingStock() - 1);
            couponTemplateMapper.updateById(template);

            // Send coupon claim notification
            messageService.sendCouponMessage(
                    userId,
                    userCoupon.getId(),
                    "优惠券领取成功",
                    String.format("恭喜您成功领取优惠券「%s」，有效期至 %s",
                            template.getName(),
                            userCoupon.getExpireTime().toLocalDate())
            );

        } catch (BusinessException e) {
            // Rollback Redis stock
            redisTemplate.opsForValue().increment(stockKey);
            throw e;
        }
    }

    @Override
    public CouponTemplateVO getTemplateDetail(Long templateId) {
        CouponTemplate template = couponTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException(ResponseCode.COUPON_NOT_FOUND);
        }
        return convertTemplateToVO(template);
    }

    private List<UserCouponVO> convertToVOList(List<UserCoupon> coupons) {
        return coupons.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private UserCouponVO convertToVO(UserCoupon userCoupon) {
        UserCouponVO vo = new UserCouponVO();
        vo.setId(userCoupon.getId());
        vo.setTemplateId(userCoupon.getTemplateId());
        vo.setStatus(userCoupon.getStatus());
        vo.setExpireTime(userCoupon.getExpireTime());

        // Get template info
        CouponTemplate template = couponTemplateMapper.selectById(userCoupon.getTemplateId());
        if (template != null) {
            vo.setCouponName(template.getName());
            vo.setType(template.getType());
            vo.setDiscountValue(template.getDiscountValue());
            vo.setMinAmount(template.getMinAmount());
            vo.setMaxDiscount(template.getMaxDiscount());
        }

        // Check if can use
        vo.setCanUse(userCoupon.getStatus() == Constants.COUPON_STATUS_UNUSED &&
                userCoupon.getExpireTime().isAfter(LocalDateTime.now()));

        return vo;
    }

    private CouponTemplateVO convertTemplateToVO(CouponTemplate template) {
        CouponTemplateVO vo = new CouponTemplateVO();
        BeanUtils.copyProperties(template, vo);
        return vo;
    }
}
