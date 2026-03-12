package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.domain.vo.RecommendationStatisticsVO;
import com.movie.service.RecommendationStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Recommendation Statistics Controller
 * 推荐系统统计控制器
 */
@Tag(name = "Recommendation Statistics", description = "Recommendation performance tracking APIs")
@RestController
@RequestMapping("/recommend/stats")
@RequiredArgsConstructor
public class RecommendationStatisticsController {

    private final RecommendationStatisticsService statisticsService;

    /**
     * Get overall recommendation statistics
     * 获取整体推荐统计
     */
    @Operation(summary = "Get overall statistics", description = "获取推荐系统整体性能统计（管理员）")
    @GetMapping("/overall")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<RecommendationStatisticsVO> getOverallStatistics() {
        RecommendationStatisticsVO stats = statisticsService.getOverallStatistics();
        return Result.success("Statistics retrieved successfully", stats);
    }

    /**
     * Get statistics by recommendation type
     * 获取按类型统计
     */
    @Operation(summary = "Get statistics by type", description = "获取特定推荐类型的统计数据")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<RecommendationStatisticsVO> getStatisticsByType(
            @Parameter(description = "Recommendation type: personalized, similar, hot")
            @PathVariable("type") String type
    ) {
        RecommendationStatisticsVO stats = statisticsService.getStatisticsByType(type);
        return Result.success("Statistics retrieved successfully", stats);
    }

    /**
     * Record recommendation click (frontend tracking)
     * 记录推荐点击
     */
    @Operation(summary = "Record click", description = "记录用户点击推荐电影")
    @PostMapping("/click")
    public Result<Void> recordClick(
            @Parameter(description = "Movie ID") @RequestParam Long movieId,
            @Parameter(description = "Recommendation type") @RequestParam String recommendationType,
            @Parameter(description = "Position in list") @RequestParam Integer position,
            @Parameter(description = "Source page") @RequestParam String sourcePage,
            @Parameter(description = "Exposure ID") @RequestParam(required = false) Long exposureId
    ) {
        Long userId = com.movie.common.utils.SecurityUtils.getCurrentUserId();
        statisticsService.recordClick(userId, movieId, recommendationType, position, sourcePage, exposureId);
        return Result.success();
    }

    /**
     * Record recommendation exposure (backend tracking)
     * 记录推荐展示（内部调用）
     */
    @Operation(summary = "Record exposure", description = "记录推荐展示（内部使用）")
    @PostMapping("/exposure")
    public Result<Long> recordExposure(
            @Parameter(description = "Movie ID") @RequestParam Long movieId,
            @Parameter(description = "Recommendation type") @RequestParam String recommendationType,
            @Parameter(description = "Position in list") @RequestParam Integer position,
            @Parameter(description = "Source page") @RequestParam String sourcePage
    ) {
        Long userId = com.movie.common.utils.SecurityUtils.getCurrentUserId();
        statisticsService.recordExposure(userId, movieId, recommendationType, position, sourcePage);
        return Result.success();
    }
}
