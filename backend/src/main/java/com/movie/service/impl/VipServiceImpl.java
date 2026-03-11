package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.entity.VipMember;
import com.movie.domain.vo.LoginVO;
import com.movie.mapper.VipMemberMapper;
import com.movie.service.VipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * VIP Service Implementation
 */
@Service
@RequiredArgsConstructor
public class VipServiceImpl implements VipService {

    private final VipMemberMapper vipMemberMapper;

    @Override
    public LoginVO.UserInfoVO getUserVipInfo(Long userId) {
        VipMember vipMember = vipMemberMapper.selectOne(
                new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
        );

        if (vipMember == null) {
            // Create default VIP record
            vipMember = new VipMember();
            vipMember.setUserId(userId);
            vipMember.setVipLevel(1);
            vipMember.setPoints(0);
            vipMember.setExpireTime(null);
            vipMemberMapper.insert(vipMember);
        }

        return new LoginVO.UserInfoVO(
                null,
                null,
                null,
                null,
                null,
                null,
                vipMember.getVipLevel(),
                vipMember.getPoints(),
                null
        );
    }

    @Override
    @Transactional
    public void upgradeVipLevel(Long userId, Integer newLevel) {
        if (newLevel < 1 || newLevel > 4) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "Invalid VIP level");
        }

        VipMember vipMember = vipMemberMapper.selectOne(
                new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
        );

        if (vipMember == null) {
            vipMember = new VipMember();
            vipMember.setUserId(userId);
            vipMember.setVipLevel(newLevel);
            vipMember.setPoints(0);
            vipMember.setExpireTime(LocalDateTime.now().plusYears(1));
            vipMemberMapper.insert(vipMember);
        } else {
            vipMember.setVipLevel(newLevel);
            if (vipMember.getExpireTime() == null || vipMember.getExpireTime().isBefore(LocalDateTime.now())) {
                vipMember.setExpireTime(LocalDateTime.now().plusYears(1));
            } else {
                vipMember.setExpireTime(vipMember.getExpireTime().plusYears(1));
            }
            vipMemberMapper.updateById(vipMember);
        }
    }
}
