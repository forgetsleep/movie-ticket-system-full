package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.domain.dto.CreateReviewDTO;
import com.movie.domain.vo.ReviewVO;

/**
 * Review Service Interface
 */
public interface ReviewService {

    /**
     * Create review
     */
    void createReview(Long userId, CreateReviewDTO createReviewDTO);

    /**
     * Get movie reviews with pagination
     */
    Page<ReviewVO> getMovieReviews(Long movieId, Long currentUserId, Integer page, Integer size);

    /**
     * Delete review
     */
    void deleteReview(Long userId, Long reviewId);

    /**
     * Get user reviews
     */
    Page<ReviewVO> getUserReviews(Long userId, Integer page, Integer size);

    /**
     * Toggle like/unlike a review
     * @return true if liked, false if unliked
     */
    Boolean toggleLikeReview(Long userId, Long reviewId);
}
