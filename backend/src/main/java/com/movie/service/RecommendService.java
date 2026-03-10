package com.movie.service;

import com.movie.domain.vo.MovieVO;

import java.util.List;

/**
 * Recommend Service Interface
 */
public interface RecommendService {

    /**
     * Get recommended movies for user (based on viewing history)
     */
    List<MovieVO> getRecommendedMovies(Long userId, Integer limit);

    /**
     * Toggle favorite
     */
    void toggleFavorite(Long userId, Long movieId);

    /**
     * Get user favorites
     */
    List<MovieVO> getUserFavorites(Long userId);
}
