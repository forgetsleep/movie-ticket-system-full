package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.vo.LoginVO;
import com.movie.service.VipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * VIP Controller
 */
@Tag(name = "VIP Management", description = "VIP membership management APIs")
@RestController
@RequestMapping("/vip")
@RequiredArgsConstructor
public class VipController {

    private final VipService vipService;

    /**
     * Get user VIP info
     */
    @Operation(summary = "Get user VIP info")
    @GetMapping("/info")
    public Result<LoginVO.UserInfoVO> getUserVipInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        LoginVO.UserInfoVO vipInfo = vipService.getUserVipInfo(userId);
        return Result.success(vipInfo);
    }

    /**
     * Upgrade VIP level
     */
    @Operation(summary = "Upgrade VIP level")
    @PostMapping("/upgrade")
    public Result<Void> upgradeVipLevel(@RequestParam Integer level) {
        Long userId = SecurityUtils.getCurrentUserId();
        vipService.upgradeVipLevel(userId, level);
        return Result.success("VIP upgraded successfully", null);
    }
}
