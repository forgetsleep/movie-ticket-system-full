package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.constants.Constants;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.dto.CreateReviewDTO;
import com.movie.domain.entity.Movie;
import com.movie.domain.entity.MovieReview;
import com.movie.domain.entity.User;
import com.movie.domain.vo.ReviewVO;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.MovieReviewMapper;
import com.movie.mapper.UserMapper;
import com.movie.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Review Service Implementation
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final MovieReviewMapper reviewMapper;
    private final MovieMapper movieMapper;
    private final UserMapper userMapper;
    private final com.movie.mapper.UserBehaviorMapper userBehaviorMapper;

    @Override
    @Transactional
    public void createReview(Long userId, CreateReviewDTO createReviewDTO) {
        // Check if movie exists
        Movie movie = movieMapper.selectById(createReviewDTO.getMovieId());
        if (movie == null) {
            throw new BusinessException(ResponseCode.MOVIE_NOT_FOUND);
        }

        // Check if user already reviewed
        Long existingCount = reviewMapper.selectCount(
                new LambdaQueryWrapper<MovieReview>()
                        .eq(MovieReview::getUserId, userId)
                        .eq(MovieReview::getMovieId, createReviewDTO.getMovieId())
        );

        if (existingCount > 0) {
            throw new BusinessException(ResponseCode.CONFLICT, "You have already reviewed this movie");
        }

        // Create review
        MovieReview review = new MovieReview();
        review.setMovieId(createReviewDTO.getMovieId());
        review.setUserId(userId);
        review.setRating(createReviewDTO.getRating());
        review.setContent(createReviewDTO.getContent());
        review.setStatus(1); // Auto-approve

        reviewMapper.insert(review);

        // Record behavior
        com.movie.domain.entity.UserBehavior behavior = new com.movie.domain.entity.UserBehavior();
        behavior.setUserId(userId);
        behavior.setMovieId(createReviewDTO.getMovieId());
        behavior.setBehaviorType(Constants.BEHAVIOR_TYPE_REVIEW);
        userBehaviorMapper.insert(behavior);
    }

    @Override
    public Page<ReviewVO> getMovieReviews(Long movieId, Integer page, Integer size) {
        LambdaQueryWrapper<MovieReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MovieReview::getMovieId, movieId)
                .eq(MovieReview::getStatus, 1)
                .orderByDesc(MovieReview::getCreateTime);

        Page<MovieReview> reviewPage = reviewMapper.selectPage(new Page<>(page, size), wrapper);

        Page<ReviewVO> voPage = new Page<>();
        BeanUtils.copyProperties(reviewPage, voPage);

        // Get user IDs
        List<Long> userIds = reviewPage.getRecords().stream()
                .map(MovieReview::getUserId)
                .distinct()
                .collect(Collectors.toList());

        // Batch fetch users
        final Map<Long, User> userMap;
        if (!userIds.isEmpty()) {
            userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
        } else {
            userMap = new HashMap<>();
        }

        voPage.setRecords(reviewPage.getRecords().stream()
                .map(review -> {
                    ReviewVO vo = new ReviewVO();
                    BeanUtils.copyProperties(review, vo);
                    User user = userMap.get(review.getUserId());
                    if (user != null) {
                        vo.setUsername(user.getUsername());
                        vo.setNickname(user.getNickname());
                        vo.setAvatar(user.getAvatar());
                    }
                    return vo;
                })
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        MovieReview review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "Review not found");
        }

        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(ResponseCode.FORBIDDEN);
        }

        reviewMapper.deleteById(reviewId);
    }

    @Override
    public Page<ReviewVO> getUserReviews(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<MovieReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MovieReview::getUserId, userId)
                .orderByDesc(MovieReview::getCreateTime);

        Page<MovieReview> reviewPage = reviewMapper.selectPage(new Page<>(page, size), wrapper);

        Page<ReviewVO> voPage = new Page<>();
        BeanUtils.copyProperties(reviewPage, voPage);

        // Get movie IDs
        List<Long> movieIds = reviewPage.getRecords().stream()
                .map(MovieReview::getMovieId)
                .distinct()
                .collect(Collectors.toList());

        // Batch fetch movies
        final Map<Long, Movie> movieMap;
        if (!movieIds.isEmpty()) {
            movieMap = movieMapper.selectBatchIds(movieIds).stream()
                    .collect(Collectors.toMap(Movie::getId, m -> m));
        } else {
            movieMap = new HashMap<>();
        }

        User user = userMapper.selectById(userId);

        voPage.setRecords(reviewPage.getRecords().stream()
                .map(review -> {
                    ReviewVO vo = new ReviewVO();
                    BeanUtils.copyProperties(review, vo);
                    Movie movie = movieMap.get(review.getMovieId());
                    // Note: Movie ID is already in the VO from the review
                    vo.setUsername(user != null ? user.getUsername() : null);
                    vo.setNickname(user != null ? user.getNickname() : null);
                    vo.setAvatar(user != null ? user.getAvatar() : null);
                    return vo;
                })
                .collect(Collectors.toList()));

        return voPage;
    }
}
