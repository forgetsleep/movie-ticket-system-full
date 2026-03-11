package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.dto.CreateReviewDTO;
import com.movie.domain.vo.ReviewVO;
import com.movie.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Review Controller
 */
@Tag(name = "Review Management", description = "Movie review APIs")
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * Create review
     */
    @Operation(summary = "Create movie review")
    @PostMapping
    public Result<Void> createReview(@Valid @RequestBody CreateReviewDTO createReviewDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        reviewService.createReview(userId, createReviewDTO);
        return Result.success("Review created successfully", null);
    }

    /**
     * Get movie reviews
     */
    @Operation(summary = "Get movie reviews")
    @GetMapping("/movie/{movieId}")
    public Page<ReviewVO> getMovieReviews(
            @Parameter(description = "Movie ID") @PathVariable("movieId") Long movieId,
            @Parameter(description = "Page number (default: 1)") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size (default: 10)") @RequestParam(defaultValue = "10") Integer size
    ) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return reviewService.getMovieReviews(movieId, currentUserId, page, size);
    }

    /**
     * Get user reviews
     */
    @Operation(summary = "Get user reviews")
    @GetMapping("/my")
    public Page<ReviewVO> getUserReviews(
            @Parameter(description = "Page number (default: 1)") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size (default: 10)") @RequestParam(defaultValue = "10") Integer size
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        return reviewService.getUserReviews(userId, page, size);
    }

    /**
     * Delete review
     */
    @Operation(summary = "Delete review")
    @DeleteMapping("/{id}")
    public Result<Void> deleteReview(
            @Parameter(description = "Review ID") @PathVariable("id") Long id
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        reviewService.deleteReview(userId, id);
        return Result.success("Review deleted successfully", null);
    }

    /**
     * Toggle like/unlike a review
     */
    @Operation(summary = "Like or unlike a review")
    @PostMapping("/{id}/like")
    public Result<Boolean> toggleLikeReview(
            @Parameter(description = "Review ID") @PathVariable("id") Long id
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        Boolean isLiked = reviewService.toggleLikeReview(userId, id);
        String message = isLiked ? "Review liked" : "Review unliked";
        return Result.success(message, isLiked);
    }
}
