package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.vo.MonthlyViewingVO;
import com.movie.domain.vo.UserPreferenceVO;
import com.movie.domain.vo.UserProfileVO;
import com.movie.domain.vo.ViewingHistoryVO;
import com.movie.service.UserPreferenceService;
import com.movie.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * User Profile Controller
 * 用户个人资料控制器
 */
@Tag(name = "User Profile", description = "User profile and preference management APIs")
@RestController
@RequestMapping("/user/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final UserPreferenceService userPreferenceService;

    /**
     * 获取用户个人资料统计
     */
    @Operation(summary = "Get user profile statistics")
    @GetMapping
    public Result<UserProfileVO> getUserProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        UserProfileVO profile = userProfileService.getUserProfile(userId);
        return Result.success(profile);
    }

    /**
     * 获取用户观影历史
     */
    @Operation(summary = "Get viewing history")
    @GetMapping("/history")
    public Result<List<ViewingHistoryVO>> getViewingHistory(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ViewingHistoryVO> history = userProfileService.getViewingHistory(userId, page, pageSize);
        return Result.success(history);
    }

    /**
     * 获取用户观影历史总数
     */
    @Operation(summary = "Get viewing history count")
    @GetMapping("/history/count")
    public Result<Long> getViewingHistoryCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        Long count = userProfileService.getViewingHistoryCount(userId);
        return Result.success(count);
    }

    /**
     * 获取用户类型偏好分布
     */
    @Operation(summary = "Get genre preference distribution")
    @GetMapping("/genre-preference")
    public Result<Map<String, Long>> getGenrePreference() {
        Long userId = SecurityUtils.getCurrentUserId();
        Map<String, Long> preference = userProfileService.getGenrePreference(userId);
        return Result.success(preference);
    }

    /**
     * 获取用户月度观影趋势
     */
    @Operation(summary = "Get monthly viewing trend")
    @GetMapping("/monthly-trend")
    public Result<List<MonthlyViewingVO>> getMonthlyViewingTrend(
            @RequestParam(defaultValue = "6") Integer months
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<MonthlyViewingVO> trend = userProfileService.getMonthlyViewingTrend(userId, months);
        return Result.success(trend);
    }

    /**
     * 获取用户观影统计数据
     */
    @Operation(summary = "Get viewing statistics")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getViewingStats() {
        Long userId = SecurityUtils.getCurrentUserId();
        Map<String, Object> stats = userProfileService.getViewingStats(userId);
        return Result.success(stats);
    }

    /**
     * 获取用户偏好设置
     */
    @Operation(summary = "Get user preference settings")
    @GetMapping("/preference")
    public Result<UserPreferenceVO> getUserPreference() {
        Long userId = SecurityUtils.getCurrentUserId();
        UserPreferenceVO preference = userPreferenceService.getUserPreference(userId);
        return Result.success(preference);
    }

    /**
     * 更新用户偏好设置
     */
    @Operation(summary = "Update user preference settings")
    @PutMapping("/preference")
    public Result<Void> updateUserPreference(@RequestBody UserPreferenceVO preferenceVO) {
        Long userId = SecurityUtils.getCurrentUserId();
        Boolean success = userPreferenceService.updateUserPreference(userId, preferenceVO);
        return success ? Result.success() : Result.error("Failed to update preference");
    }

    /**
     * 更新用户偏好请求DTO
     */
    @Data
    public static class UpdatePreferenceRequest {
        private List<String> favoriteGenres;
        private List<Long> preferredCinemas;
        private Integer seatPreference;
        private Boolean notificationEnabled;
        private Boolean emailNotification;
        private Boolean smsNotification;
        private Boolean movieReminder;
        private Boolean couponReminder;
    }
}
