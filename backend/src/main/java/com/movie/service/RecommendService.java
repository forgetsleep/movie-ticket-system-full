package com.movie.service;

import com.movie.domain.vo.MovieVO;

import java.util.List;

/**
 * Enhanced Recommend Service Interface
 * 优化版推荐服务接口 - 支持相似电影推荐、热门度统计
 */
public interface RecommendService {

    /**
     * Get recommended movies for user (based on viewing history, behavior, and preferences)
     * 个性化推荐 - 基于用户历史行为、偏好、VIP等级
     * @param refresh 如果为true，绕过缓存强制刷新
     */
    List<MovieVO> getRecommendedMovies(Long userId, Integer limit, Boolean refresh);

    /**
     * Get similar movies based on genre, director, and actors
     * 获取相似电影推荐
     */
    List<MovieVO> getSimilarMovies(Long movieId, Integer limit);

    /**
     * Get hot/trending movies within a period
     * 获取热门电影排行
     * @param period daily, weekly, or monthly
     * @param limit maximum number of movies to return
     */
    List<MovieVO> getHotMovies(String period, Integer limit);

    /**
     * Toggle favorite (add/remove)
     * 切换收藏状态
     * @return true if favorited, false if unfavorited
     */
    Boolean toggleFavorite(Long userId, Long movieId);

    /**
     * Get user's favorite movies
     * 获取用户收藏列表
     */
    List<MovieVO> getUserFavorites(Long userId);
}
