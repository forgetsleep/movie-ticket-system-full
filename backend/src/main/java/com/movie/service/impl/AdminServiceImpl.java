package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.dto.CreateMovieDTO;
import com.movie.domain.dto.CreateScheduleDTO;
import com.movie.domain.entity.Hall;
import com.movie.domain.entity.Movie;
import com.movie.domain.entity.MovieReview;
import com.movie.domain.entity.MovieSchedule;
import com.movie.domain.vo.MovieVO;
import com.movie.domain.vo.ScheduleVO;
import com.movie.mapper.HallMapper;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.MovieReviewMapper;
import com.movie.mapper.MovieScheduleMapper;
import com.movie.mapper.SeatStatusMapper;
import com.movie.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Admin Service Implementation
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final MovieMapper movieMapper;
    private final MovieScheduleMapper scheduleMapper;
    private final MovieReviewMapper reviewMapper;
    private final HallMapper hallMapper;
    private final SeatStatusMapper seatStatusMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ==================== Movie Management ====================

    @Override
    public Page<MovieVO> getAllMovies(Integer page, Integer size) {
        Page<Movie> moviePage = movieMapper.selectPage(new Page<>(page, size), null);

        Page<MovieVO> voPage = new Page<>();
        BeanUtils.copyProperties(moviePage, voPage);

        voPage.setRecords(moviePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(java.util.stream.Collectors.toList()));

        return voPage;
    }

    @Override
    public Long getMoviesByStatus(Integer status) {
        return movieMapper.selectCount(
                new LambdaQueryWrapper<Movie>().eq(Movie::getStatus, status)
        );
    }

    @Override
    @Transactional
    public Movie createMovie(CreateMovieDTO movieDTO) {
        Movie movie = new Movie();
        BeanUtils.copyProperties(movieDTO, movie);

        // Set default rating if not provided
        if (movie.getRating() == null) {
            movie.setRating(java.math.BigDecimal.valueOf(0.0));
        }

        // Set default status if not provided
        if (movie.getStatus() == null) {
            movie.setStatus(1); // Default to showing
        }

        int result = movieMapper.insert(movie);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to create movie");
        }

        return movie;
    }

    @Override
    @Transactional
    public Movie updateMovie(Long movieId, CreateMovieDTO movieDTO) {
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Movie not found");
        }

        BeanUtils.copyProperties(movieDTO, movie, "id");

        int result = movieMapper.updateById(movie);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to update movie");
        }

        return movie;
    }

    @Override
    @Transactional
    public void deleteMovie(Long movieId) {
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Movie not found");
        }

        int result = movieMapper.deleteById(movieId);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to delete movie");
        }
    }

    @Override
    @Transactional
    public void updateMovieStatus(Long movieId, Integer status) {
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Movie not found");
        }

        movie.setStatus(status);
        movieMapper.updateById(movie);
    }

    // ==================== Schedule Management ====================

    @Override
    public Page<?> getAllSchedules(Integer page, Integer size) {
        Page<MovieSchedule> schedulePage = scheduleMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<MovieSchedule>().orderByDesc(MovieSchedule::getStartTime)
        );

        Page<ScheduleVO> voPage = new Page<>();
        BeanUtils.copyProperties(schedulePage, voPage);

        voPage.setRecords(schedulePage.getRecords().stream()
                .map(this::convertToScheduleVO)
                .collect(java.util.stream.Collectors.toList()));

        return voPage;
    }

    @Override
    @Transactional
    public Object createSchedule(CreateScheduleDTO scheduleDTO) {
        // Validate movie exists
        Movie movie = movieMapper.selectById(scheduleDTO.getMovieId());
        if (movie == null) {
            throw new BusinessException(ResponseCode.MOVIE_NOT_FOUND);
        }

        // Validate hall exists
        Hall hall = hallMapper.selectById(scheduleDTO.getHallId());
        if (hall == null) {
            throw new BusinessException(ResponseCode.ERROR, "Hall not found");
        }

        MovieSchedule schedule = new MovieSchedule();
        BeanUtils.copyProperties(scheduleDTO, schedule);

        // Parse date strings
        try {
            LocalDateTime startTime = LocalDateTime.parse(scheduleDTO.getStartTime(), DATE_FORMATTER);
            LocalDateTime endTime = LocalDateTime.parse(scheduleDTO.getEndTime(), DATE_FORMATTER);
            schedule.setStartTime(startTime);
            schedule.setEndTime(endTime);
        } catch (Exception e) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "Invalid date format. Use yyyy-MM-dd HH:mm:ss");
        }

        // Set default values
        if (schedule.getAvailableSeats() == null) {
            schedule.setAvailableSeats(hall.getTotalSeats());
        }
        schedule.setStatus(1); // Default to available

        int result = scheduleMapper.insert(schedule);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to create schedule");
        }

        return convertToScheduleVO(schedule);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long scheduleId) {
        MovieSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Schedule not found");
        }

        // Delete related seat statuses
        seatStatusMapper.delete(
                new LambdaQueryWrapper<com.movie.domain.entity.SeatStatus>()
                        .eq(com.movie.domain.entity.SeatStatus::getScheduleId, scheduleId)
        );

        // Delete schedule
        scheduleMapper.deleteById(scheduleId);
    }

    @Override
    @Transactional
    public void updateScheduleStatus(Long scheduleId, Integer status) {
        MovieSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Schedule not found");
        }

        schedule.setStatus(status);
        scheduleMapper.updateById(schedule);
    }

    // ==================== Review Management ====================

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        int result = reviewMapper.deleteById(reviewId);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Review not found");
        }
    }

    @Override
    @Transactional
    public void updateReviewStatus(Long reviewId, Integer status) {
        MovieReview review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Review not found");
        }

        review.setStatus(status);
        reviewMapper.updateById(review);
    }

    // ==================== Helper Methods ====================

    private MovieVO convertToVO(Movie movie) {
        MovieVO vo = new MovieVO();
        BeanUtils.copyProperties(movie, vo);
        return vo;
    }

    private ScheduleVO convertToScheduleVO(MovieSchedule schedule) {
        ScheduleVO vo = new ScheduleVO();
        BeanUtils.copyProperties(schedule, vo);

        // Get movie info
        Movie movie = movieMapper.selectById(schedule.getMovieId());
        if (movie != null) {
            vo.setMovieTitle(movie.getTitle());
            vo.setMoviePoster(movie.getPoster());
        }

        // Get hall info
        Hall hall = hallMapper.selectById(schedule.getHallId());
        if (hall != null) {
            vo.setHallName(hall.getName());
        }

        return vo;
    }
}
