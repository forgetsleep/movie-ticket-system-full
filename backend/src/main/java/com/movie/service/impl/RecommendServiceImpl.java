package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.constants.Constants;
import com.movie.domain.entity.Movie;
import com.movie.domain.entity.UserBehavior;
import com.movie.domain.entity.UserFavorite;
import com.movie.domain.vo.MovieVO;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.UserBehaviorMapper;
import com.movie.mapper.UserFavoriteMapper;
import com.movie.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Recommend Service Implementation (Simple collaborative filtering)
 */
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final UserBehaviorMapper userBehaviorMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final MovieMapper movieMapper;

    @Override
    public List<MovieVO> getRecommendedMovies(Long userId, Integer limit) {
        if (userId == null) {
            // Return popular movies for non-logged users
            return movieMapper.selectList(
                    new LambdaQueryWrapper<Movie>()
                            .eq(Movie::getStatus, 1)
                            .orderByDesc(Movie::getRating)
                            .last("LIMIT " + (limit != null ? limit : 10))
            ).stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
        }

        // Get user's viewing history
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(
                new LambdaQueryWrapper<UserBehavior>()
                        .eq(UserBehavior::getUserId, userId)
                        .orderByDesc(UserBehavior::getCreateTime)
                        .last("LIMIT 50")
        );

        if (behaviors.isEmpty()) {
            // New user - return popular movies
            return movieMapper.selectList(
                    new LambdaQueryWrapper<Movie>()
                            .eq(Movie::getStatus, 1)
                            .orderByDesc(Movie::getRating)
                            .last("LIMIT " + (limit != null ? limit : 10))
            ).stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
        }

        // Get genres user is interested in
        Set<Long> viewedMovieIds = behaviors.stream()
                .map(UserBehavior::getMovieId)
                .collect(Collectors.toSet());

        final Set<String> interestedGenres;
        if (!viewedMovieIds.isEmpty()) {
            List<Movie> viewedMovies = movieMapper.selectBatchIds(new ArrayList<>(viewedMovieIds));
            interestedGenres = viewedMovies.stream()
                    .map(Movie::getGenre)
                    .filter(Objects::nonNull)
                    .flatMap(g -> Arrays.stream(g.split(",")))
                    .collect(Collectors.toSet());
        } else {
            interestedGenres = new HashSet<>();
        }

        // Find similar movies by genre
        List<Movie> recommendedMovies = movieMapper.selectList(
                new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
                        .notIn(Movie::getId, viewedMovieIds)
                        .orderByDesc(Movie::getRating)
                        .last("LIMIT " + (limit != null ? limit * 2 : 20))
        ).stream()
                .filter(m -> {
                    if (interestedGenres.isEmpty()) return true;
                    String genre = m.getGenre();
                    if (genre == null) return false;
                    return Arrays.stream(genre.split(","))
                            .anyMatch(interestedGenres::contains);
                })
                .limit(limit != null ? limit : 10)
                .collect(Collectors.toList());

        return recommendedMovies.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void toggleFavorite(Long userId, Long movieId) {
        // Check if movie exists
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) {
            throw new com.movie.common.exception.BusinessException(
                    com.movie.common.result.ResponseCode.MOVIE_NOT_FOUND
            );
        }

        // Check if already favorited
        UserFavorite existing = userFavoriteMapper.selectOne(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getMovieId, movieId)
        );

        if (existing != null) {
            // Remove from favorites
            userFavoriteMapper.deleteById(existing.getId());
        } else {
            // Add to favorites
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setMovieId(movieId);
            userFavoriteMapper.insert(favorite);

            // Record behavior
            UserBehavior behavior = new UserBehavior();
            behavior.setUserId(userId);
            behavior.setMovieId(movieId);
            behavior.setBehaviorType(Constants.BEHAVIOR_TYPE_FAVORITE);
            userBehaviorMapper.insert(behavior);
        }
    }

    @Override
    public List<MovieVO> getUserFavorites(Long userId) {
        List<UserFavorite> favorites = userFavoriteMapper.selectList(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .orderByDesc(UserFavorite::getCreateTime)
        );

        if (favorites.isEmpty()) {
            return List.of();
        }

        List<Long> movieIds = favorites.stream()
                .map(UserFavorite::getMovieId)
                .collect(Collectors.toList());

        if (movieIds.isEmpty()) {
            return List.of();
        }

        return movieMapper.selectBatchIds(movieIds).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private MovieVO convertToVO(Movie movie) {
        MovieVO vo = new MovieVO();
        BeanUtils.copyProperties(movie, vo);
        return vo;
    }
}
