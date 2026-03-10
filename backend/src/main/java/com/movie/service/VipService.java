package com.movie.service;

import com.movie.domain.vo.LoginVO.UserInfoVO;

/**
 * VIP Service Interface
 */
public interface VipService {

    /**
     * Get user VIP info
     */
    UserInfoVO getUserVipInfo(Long userId);

    /**
     * Upgrade VIP level (simplified)
     */
    void upgradeVipLevel(Long userId, Integer newLevel);
}
