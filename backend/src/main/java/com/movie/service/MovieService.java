package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.domain.entity.Movie;
import com.movie.domain.vo.MovieVO;

import java.util.List;

/**
 * Movie Service Interface
 */
public interface MovieService {

    /**
     * Get movie page with pagination
     */
    Page<MovieVO> getMoviePage(Integer page, Integer size, Integer status, String keyword);

    /**
     * Get movie detail by ID
     */
    MovieVO getMovieDetail(Long movieId);

    /**
     * Get now showing movies
     */
    List<MovieVO> getNowShowingMovies(Integer limit);

    /**
     * Get coming soon movies
     */
    List<MovieVO> getComingSoonMovies(Integer limit);

    /**
     * Search movies by keyword
     */
    List<MovieVO> searchMovies(String keyword);

    /**
     * Record user view behavior
     */
    void recordViewBehavior(Long userId, Long movieId);
}
