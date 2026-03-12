package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.domain.vo.AnalyticsDashboardVO;
import com.movie.service.AdminAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Analytics Controller
 * 管理员数据分析控制器
 */
@Tag(name = "Admin Analytics", description = "管理员数据分析API")
@RestController
@RequestMapping("/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;

    /**
     * Get analytics dashboard
     * 获取数据分析面板
     */
    @Operation(summary = "Get analytics dashboard", description = "获取推荐系统数据分析面板（默认7天）")
    @GetMapping("/dashboard")
    public Result<AnalyticsDashboardVO> getDashboard() {
        AnalyticsDashboardVO dashboard = analyticsService.getDashboard();
        return Result.success("Dashboard retrieved successfully", dashboard);
    }

    /**
     * Get analytics dashboard with custom time range
     * 获取自定义时间范围的数据分析
     */
    @Operation(summary = "Get dashboard with custom range", description = "获取指定时间范围的数据分析")
    @GetMapping("/dashboard/{days}")
    public Result<AnalyticsDashboardVO> getDashboard(
            @Parameter(description = "Time range in days (1-90)") @PathVariable Integer days
    ) {
        // 限制范围在1-90天
        if (days < 1) days = 1;
        if (days > 90) days = 90;

        AnalyticsDashboardVO dashboard = analyticsService.getDashboard(days);
        return Result.success("Dashboard retrieved successfully", dashboard);
    }
}
