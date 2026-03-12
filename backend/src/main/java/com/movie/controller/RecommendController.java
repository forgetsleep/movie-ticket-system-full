package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.vo.MovieVO;
import com.movie.service.RecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Enhanced Recommend Controller
 * 优化版推荐控制器 - 新增相似电影、热门电影、个性化推荐
 */
@Tag(name = "Recommendation", description = "Enhanced movie recommendation APIs")
@RestController
@RequestMapping("/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    /**
     * Get personalized movie recommendations
     * 获取个性化推荐
     */
    @Operation(summary = "Get personalized movie recommendations", description = "基于用户行为、偏好、VIP等级的智能推荐")
    @GetMapping("/movies")
    public Result<List<MovieVO>> getRecommendedMovies(
            @Parameter(description = "Limit (default: 10)") @RequestParam(defaultValue = "10") Integer limit,
            @Parameter(description = "Refresh cache (bypass cache if true)") @RequestParam(required = false) Boolean refresh
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<MovieVO> movies = recommendService.getRecommendedMovies(userId, limit, refresh);
        return Result.success(movies);
    }

    /**
     * Get similar movies
     * 获取相似电影推荐
     */
    @Operation(summary = "Get similar movies", description = "基于类型、导演、演员的相似度推荐")
    @GetMapping("/similar/{movieId}")
    public Result<List<MovieVO>> getSimilarMovies(
            @Parameter(description = "Movie ID") @PathVariable("movieId") Long movieId,
            @Parameter(description = "Limit (default: 10)") @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<MovieVO> movies = recommendService.getSimilarMovies(movieId, limit);
        return Result.success(movies);
    }

    /**
     * Get hot/trending movies
     * 获取热门电影排行
     */
    @Operation(summary = "Get hot movies", description = "获取周期内热门电影排行（日/周/月）")
    @GetMapping("/hot")
    public Result<List<MovieVO>> getHotMovies(
            @Parameter(description = "Period: daily, weekly, monthly (default: weekly)") @RequestParam(defaultValue = "weekly") String period,
            @Parameter(description = "Limit (default: 10)") @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<MovieVO> movies = recommendService.getHotMovies(period, limit);
        return Result.success(movies);
    }

    /**
     * Toggle favorite
     * 切换收藏状态
     */
    @Operation(summary = "Toggle favorite", description = "添加或取消收藏电影")
    @PostMapping("/favorite/{movieId}")
    public Result<Boolean> toggleFavorite(
            @Parameter(description = "Movie ID") @PathVariable("movieId") Long movieId
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        Boolean isFavorited = recommendService.toggleFavorite(userId, movieId);
        String message = isFavorited ? "Added to favorites" : "Removed from favorites";
        return Result.success(message, isFavorited);
    }

    /**
     * Get user favorites
     * 获取用户收藏列表
     */
    @Operation(summary = "Get user favorites", description = "获取用户收藏的所有电影")
    @GetMapping("/favorites")
    public Result<List<MovieVO>> getUserFavorites() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<MovieVO> movies = recommendService.getUserFavorites(userId);
        return Result.success(movies);
    }
}
