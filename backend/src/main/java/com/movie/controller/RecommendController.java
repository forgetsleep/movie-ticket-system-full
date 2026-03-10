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
 * Recommend Controller
 */
@Tag(name = "Recommendation", description = "Movie recommendation APIs")
@RestController
@RequestMapping("/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    /**
     * Get recommended movies
     */
    @Operation(summary = "Get personalized movie recommendations")
    @GetMapping("/movies")
    public Result<List<MovieVO>> getRecommendedMovies(
            @Parameter(description = "Limit (default: 10)") @RequestParam(defaultValue = "10") Integer limit
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<MovieVO> movies = recommendService.getRecommendedMovies(userId, limit);
        return Result.success(movies);
    }

    /**
     * Toggle favorite
     */
    @Operation(summary = "Add/remove movie from favorites")
    @PostMapping("/favorite/{movieId}")
    public Result<Void> toggleFavorite(
            @Parameter(description = "Movie ID") @PathVariable("movieId") Long movieId
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        recommendService.toggleFavorite(userId, movieId);
        return Result.success("Favorite updated successfully", null);
    }

    /**
     * Get user favorites
     */
    @Operation(summary = "Get user's favorite movies")
    @GetMapping("/favorites")
    public Result<List<MovieVO>> getUserFavorites() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<MovieVO> movies = recommendService.getUserFavorites(userId);
        return Result.success(movies);
    }
}
