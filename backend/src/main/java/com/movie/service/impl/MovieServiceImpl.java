package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.constants.Constants;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.entity.Movie;
import com.movie.domain.entity.UserBehavior;
import com.movie.domain.vo.MovieVO;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.UserBehaviorMapper;
import com.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Movie Service Implementation
 */
@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieMapper movieMapper;
    private final UserBehaviorMapper userBehaviorMapper;

    @Override
    public Page<MovieVO> getMoviePage(Integer page, Integer size, Integer status, String keyword) {
        // Build query wrapper
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Movie::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Movie::getTitle, keyword)
                    .or().like(Movie::getDirector, keyword)
                    .or().like(Movie::getActors, keyword)
                    .or().like(Movie::getGenre, keyword));
        }

        // Order by rating and release date
        wrapper.orderByDesc(Movie::getRating)
                .orderByDesc(Movie::getReleaseDate);

        // Execute pagination query
        Page<Movie> moviePage = movieMapper.selectPage(
                new Page<>(page, size),
                wrapper
        );

        // Convert to VO
        Page<MovieVO> voPage = new Page<>();
        BeanUtils.copyProperties(moviePage, voPage);
        voPage.setRecords(moviePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public MovieVO getMovieDetail(Long movieId) {
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) {
            throw new BusinessException(ResponseCode.MOVIE_NOT_FOUND);
        }
        return convertToVO(movie);
    }

    @Override
    public List<MovieVO> getNowShowingMovies(Integer limit) {
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Movie::getStatus, 1) // Now showing
                .orderByDesc(Movie::getRating)
                .last("LIMIT " + (limit != null ? limit : 10));

        return movieMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MovieVO> getComingSoonMovies(Integer limit) {
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Movie::getStatus, 2) // Coming soon
                .orderByAsc(Movie::getReleaseDate)
                .last("LIMIT " + (limit != null ? limit : 10));

        return movieMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MovieVO> searchMovies(String keyword) {
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(Movie::getTitle, keyword)
                        .or().like(Movie::getDirector, keyword)
                        .or().like(Movie::getActors, keyword)
                        .or().like(Movie::getGenre, keyword))
                .orderByDesc(Movie::getRating);

        return movieMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void recordViewBehavior(Long userId, Long movieId) {
        if (userId == null || movieId == null) {
            return;
        }

        // Record view behavior
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setMovieId(movieId);
        behavior.setBehaviorType(Constants.BEHAVIOR_TYPE_VIEW);

        userBehaviorMapper.insert(behavior);
    }

    /**
     * Convert Movie entity to MovieVO
     */
    private MovieVO convertToVO(Movie movie) {
        MovieVO vo = new MovieVO();
        BeanUtils.copyProperties(movie, vo);
        return vo;
    }
}
