package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.domain.dto.CreateMovieDTO;
import com.movie.domain.dto.CreateScheduleDTO;
import com.movie.domain.entity.Movie;
import com.movie.domain.vo.MovieVO;

/**
 * Admin Service Interface
 */
public interface AdminService {

    // Movie Management
    Page<MovieVO> getAllMovies(Integer page, Integer size);
    Long getMoviesByStatus(Integer status);
    Movie createMovie(CreateMovieDTO movieDTO);
    Movie updateMovie(Long movieId, CreateMovieDTO movieDTO);
    void deleteMovie(Long movieId);
    void updateMovieStatus(Long movieId, Integer status);

    // Schedule Management
    Page<?> getAllSchedules(Integer page, Integer size);
    Object createSchedule(CreateScheduleDTO scheduleDTO);
    void deleteSchedule(Long scheduleId);
    void updateScheduleStatus(Long scheduleId, Integer status);

    // Review Management
    void deleteReview(Long reviewId);
    void updateReviewStatus(Long reviewId, Integer status);
}
