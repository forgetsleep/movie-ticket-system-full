package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.constants.Constants;
import com.movie.domain.entity.*;
import com.movie.domain.vo.MovieVO;
import com.movie.mapper.*;
import com.movie.service.RecommendService;
import com.movie.service.RecommendationStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enhanced Recommend Service Implementation
 * 优化版推荐系统实现 - 支持多因素加权、时间衰减、VIP个性化
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final UserBehaviorMapper userBehaviorMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final MovieMapper movieMapper;
    private final MovieReviewMapper movieReviewMapper;
    private final OrderMapper orderMapper;
    private final VipMemberMapper vipMemberMapper;
    private final RecommendationStatisticsService statisticsService;
    private final CacheManager cacheManager;

    // 权重配置
    private static final double GENRE_WEIGHT = 0.40;      // 类型匹配度权重
    private static final double RATING_WEIGHT = 0.30;     // 电影评分权重
    private static final double TIME_WEIGHT = 0.20;       // 时间衰减权重
    private static final double INTERACTION_WEIGHT = 0.10; // 用户互动率权重

    // 时间衰减周期（天）
    private static final int TIME_DECAY_DAYS = 30;

    @Override
    @Cacheable(value = "recommendations", key = "#userId != null ? #userId + '_' + #limit : 'guest_' + #limit", unless = "#refresh")
    public List<MovieVO> getRecommendedMovies(Long userId, Integer limit, Boolean refresh) {
        // 如果要求刷新，清除缓存
        if (Boolean.TRUE.equals(refresh) && userId != null) {
            org.springframework.cache.Cache cache = cacheManager.getCache("recommendations");
            if (cache != null) {
                cache.evict(userId + "_" + limit);
                log.info("Cleared recommendation cache for user {}", userId);
            }
        }

        // 未登录用户 - 返回热门电影
        if (userId == null) {
            return getHotMoviesForGuest(limit);
        }

        // 检查用户VIP等级
        VipMember vipInfo = vipMemberMapper.selectOne(
                new LambdaQueryWrapper<VipMember>()
                        .eq(VipMember::getUserId, userId)
                        .gt(VipMember::getExpireTime, LocalDateTime.now())
        );
        boolean isVip = vipInfo != null && vipInfo.getVipLevel() > 0;

        // 获取用户行为（最近20条）
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(
                new LambdaQueryWrapper<UserBehavior>()
                        .eq(UserBehavior::getUserId, userId)
                        .orderByDesc(UserBehavior::getCreateTime)
                        .last("LIMIT 20")
        );

        // 新用户无行为 - 返回热门电影
        if (behaviors.isEmpty()) {
            return getHotMoviesForGuest(limit);
        }

        // 分析用户偏好
        UserPreference preference = analyzeUserPreference(userId, behaviors);

        // 获取候选电影（排除已观看）
        Set<Long> viewedMovieIds = behaviors.stream()
                .map(UserBehavior::getMovieId)
                .collect(Collectors.toSet());

        List<Movie> candidates = movieMapper.selectList(
                new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1) // 上映中
                        .notIn(Movie::getId, viewedMovieIds)
                        .orderByDesc(Movie::getRating)
                        .last("LIMIT " + (limit * 3)) // 获取3倍候选数量
        );

        // 计算每个候选电影的推荐分数
        Map<Movie, Double> scoredMovies = new HashMap<>();
        for (Movie movie : candidates) {
            double score = calculateRecommendationScore(movie, preference, isVip);
            scoredMovies.put(movie, score);
        }

        // 排序并取Top N
        List<Movie> recommended = scoredMovies.entrySet().stream()
                .sorted(Map.Entry.<Movie, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 添加多样性：70%主推荐 + 20%探索性 + 10%随机
        recommended = addDiversity(recommended, candidates, limit, viewedMovieIds);

        // 转换为VO并添加推荐理由
        List<MovieVO> result = new ArrayList<>();
        for (Movie movie : recommended) {
            double score = scoredMovies.getOrDefault(movie, 0.0);
            String reason = generateRecommendationReason(movie, preference, score, "personalized");
            result.add(convertToVOWithReason(movie, reason, "genre_match"));
        }

        // 异步记录推荐展示
        trackRecommendationExposures(userId, result, "personalized", "home");

        return result;
    }

    @Override
    @Cacheable(value = "similarMovies", key = "#movieId + '_' + #limit")
    public List<MovieVO> getSimilarMovies(Long movieId, Integer limit) {
        // 获取目标电影
        Movie targetMovie = movieMapper.selectById(movieId);
        if (targetMovie == null) {
            return List.of();
        }

        // 获取所有候选电影
        List<Movie> candidates = movieMapper.selectList(
                new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
                        .ne(Movie::getId, movieId)
        );

        // 计算相似度
        Map<Movie, Double> similarityMap = new HashMap<>();
        for (Movie candidate : candidates) {
            double similarity = calculateSimilarity(targetMovie, candidate);
            similarityMap.put(candidate, similarity);
        }

        // 排序并取Top N
        List<MovieVO> result = similarityMap.entrySet().stream()
                .sorted(Map.Entry.<Movie, Double>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Movie movie = entry.getKey();
                    String reason = generateRecommendationReason(movie, null, entry.getValue(), "similar");
                    return convertToVOWithReason(movie, reason, "similar");
                })
                .collect(Collectors.toList());

        // 异步记录推荐展示（相似电影）
        trackRecommendationExposures(null, result, "similar", "movie_detail");

        return result;
    }

    @Override
    @Cacheable(value = "hotMovies", key = "#period + '_' + #limit")
    public List<MovieVO> getHotMovies(String period, Integer limit) {
        LocalDateTime startTime = getPeriodStartTime(period);

        // 获取所有上映中的电影
        List<Movie> movies = movieMapper.selectList(
                new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
        );

        // 计算热门度分数
        Map<Movie, Double> hotScoreMap = new HashMap<>();
        for (Movie movie : movies) {
            double hotScore = calculateHotScore(movie.getId(), startTime);
            hotScoreMap.put(movie, hotScore);
        }

        // 排序并返回Top N
        List<MovieVO> result = hotScoreMap.entrySet().stream()
                .sorted(Map.Entry.<Movie, Double>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Movie movie = entry.getKey();
                    String reason = generateRecommendationReason(movie, null, entry.getValue(), "hot");
                    return convertToVOWithReason(movie, reason, "trending");
                })
                .collect(Collectors.toList());

        // 异步记录推荐展示（热门电影）
        trackRecommendationExposures(null, result, "hot", "home");

        return result;
    }

    @Override
    @Transactional
    public Boolean toggleFavorite(Long userId, Long movieId) {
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
            return false; // Unfavorited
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

            return true; // Favorited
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

    // ==================== 私有辅助方法 ====================

    /**
     * 分析用户偏好
     */
    private UserPreference analyzeUserPreference(Long userId, List<UserBehavior> behaviors) {
        UserPreference preference = new UserPreference();

        Set<Long> movieIds = behaviors.stream()
                .map(UserBehavior::getMovieId)
                .collect(Collectors.toSet());

        if (movieIds.isEmpty()) {
            return preference;
        }

        // 获取用户观看的电影
        List<Movie> viewedMovies = movieMapper.selectBatchIds(new ArrayList<>(movieIds));

        // 统计类型偏好
        Map<String, Integer> genreCount = new HashMap<>();
        for (Movie movie : viewedMovies) {
            if (movie.getGenre() != null) {
                String[] genres = movie.getGenre().split(",");
                for (String genre : genres) {
                    genreCount.merge(genre.trim(), 1, Integer::sum);
                }
            }
        }

        preference.preferredGenres = genreCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        // 计算平均评分偏好
        preference.avgRating = viewedMovies.stream()
                .filter(m -> m.getRating() != null)
                .mapToDouble(m -> m.getRating().doubleValue())
                .average()
                .orElse(7.0);

        return preference;
    }

    /**
     * 计算推荐分数（多因素加权）
     */
    private double calculateRecommendationScore(Movie movie, UserPreference preference, boolean isVip) {
        double score = 0.0;

        // 1. 类型匹配度 (40%)
        double genreScore = calculateGenreMatch(movie.getGenre(), preference.preferredGenres);
        score += genreScore * GENRE_WEIGHT;

        // 2. 电影评分 (30%)
        double ratingScore = movie.getRating() != null ? movie.getRating().doubleValue() / 10.0 : 0.5;
        score += ratingScore * RATING_WEIGHT;

        // 3. 时间衰减 (20%) - 新电影权重更高
        double timeScore = calculateTimeDecay(movie.getCreateTime());
        score += timeScore * TIME_WEIGHT;

        // 4. 用户互动率 (10%)
        double interactionScore = calculateInteractionRate(movie.getId());
        score += interactionScore * INTERACTION_WEIGHT;

        // VIP个性化调整
        if (isVip) {
            // VIP用户优先推荐高分电影
            if (movie.getRating() != null && movie.getRating().doubleValue() >= 8.0) {
                score *= 1.2;
            }
        } else {
            // 普通用户推荐高性价比（评分高但不一定最新）
            if (movie.getRating() != null && movie.getRating().doubleValue() >= 7.0) {
                score *= 1.1;
            }
        }

        return score;
    }

    /**
     * 计算类型匹配度
     */
    private double calculateGenreMatch(String movieGenre, Set<String> preferredGenres) {
        if (movieGenre == null || movieGenre.isEmpty() || preferredGenres.isEmpty()) {
            return 0.5; // 默认中等分数
        }

        Set<String> movieGenres = Arrays.stream(movieGenre.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        // Jaccard相似系数
        Set<String> intersection = new HashSet<>(movieGenres);
        intersection.retainAll(preferredGenres);

        Set<String> union = new HashSet<>(movieGenres);
        union.addAll(preferredGenres);

        if (union.isEmpty()) {
            return 0.5;
        }

        return (double) intersection.size() / union.size();
    }

    /**
     * 计算时间衰减因子
     */
    private double calculateTimeDecay(LocalDateTime movieTime) {
        if (movieTime == null) {
            return 0.5;
        }

        long daysSince = ChronoUnit.DAYS.between(movieTime, LocalDateTime.now());
        // 使用指数衰减：exp(-days/30)，30天衰减周期
        return Math.exp(-(double) daysSince / TIME_DECAY_DAYS);
    }

    /**
     * 计算用户互动率
     */
    private double calculateInteractionRate(Long movieId) {
        // 统计评论数、收藏数、订单数
        long reviewCount = movieReviewMapper.selectCount(
                new LambdaQueryWrapper<MovieReview>().eq(MovieReview::getMovieId, movieId)
        );

        long favoriteCount = userFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>().eq(UserFavorite::getMovieId, movieId)
        );

        long orderCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getScheduleId, movieId)
                        .ne(Order::getStatus, 0) // 排除已取消订单
        );

        // 归一化：假设最大值分别为100、50、30
        double normalizedScore = (reviewCount / 100.0) + (favoriteCount / 50.0) + (orderCount / 30.0);
        return Math.min(normalizedScore, 1.0);
    }

    /**
     * 计算两部电影相似度
     */
    private double calculateSimilarity(Movie movie1, Movie movie2) {
        double similarity = 0.0;

        // 类型相似度 (40%)
        double genreSim = calculateGenreSimilarity(movie1.getGenre(), movie2.getGenre());
        similarity += genreSim * 0.4;

        // 导演相似度 (30%)
        double directorSim = calculateStringSimilarity(movie1.getDirector(), movie2.getDirector());
        similarity += directorSim * 0.3;

        // 演员相似度 (30%)
        double actorSim = calculateActorSimilarity(movie1.getActors(), movie2.getActors());
        similarity += actorSim * 0.3;

        return similarity;
    }

    /**
     * 计算类型相似度（Jaccard系数）
     */
    private double calculateGenreSimilarity(String genre1, String genre2) {
        if (genre1 == null || genre2 == null) {
            return 0.0;
        }

        Set<String> set1 = Arrays.stream(genre1.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        Set<String> set2 = Arrays.stream(genre2.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    /**
     * 计算字符串相似度
     */
    private double calculateStringSimilarity(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return 0.0;
        }
        return str1.equalsIgnoreCase(str2) ? 1.0 : 0.0;
    }

    /**
     * 计算演员相似度
     */
    private double calculateActorSimilarity(String actors1, String actors2) {
        if (actors1 == null || actors2 == null) {
            return 0.0;
        }

        Set<String> set1 = Arrays.stream(actors1.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        Set<String> set2 = Arrays.stream(actors2.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    /**
     * 计算热门度分数
     */
    private double calculateHotScore(Long movieId, LocalDateTime startTime) {
        // 订单数量 × 2.0
        long orderCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 1) // 已支付
                        .ge(Order::getCreateTime, startTime)
        );

        // 评论数量 × 1.5
        long reviewCount = movieReviewMapper.selectCount(
                new LambdaQueryWrapper<MovieReview>()
                        .eq(MovieReview::getMovieId, movieId)
                        .ge(MovieReview::getCreateTime, startTime)
        );

        // 收藏数量 × 1.0
        long favoriteCount = userFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getMovieId, movieId)
                        .ge(UserFavorite::getCreateTime, startTime)
        );

        // 平均评分 × 0.5
        List<MovieReview> reviews = movieReviewMapper.selectList(
                new LambdaQueryWrapper<MovieReview>()
                        .eq(MovieReview::getMovieId, movieId)
                        .isNotNull(MovieReview::getRating)
        );
        double avgRating = reviews.stream()
                .mapToInt(MovieReview::getRating)
                .average()
                .orElse(0.0);

        return (orderCount * 2.0) + (reviewCount * 1.5) + (favoriteCount * 1.0) + (avgRating * 0.5);
    }

    /**
     * 获取周期开始时间
     */
    private LocalDateTime getPeriodStartTime(String period) {
        LocalDateTime now = LocalDateTime.now();
        return switch (period.toLowerCase()) {
            case "daily" -> now.minusDays(1);
            case "weekly" -> now.minusWeeks(1);
            case "monthly" -> now.minusMonths(1);
            default -> now.minusWeeks(1);
        };
    }

    /**
     * 获取热门电影（未登录用户）
     */
    private List<MovieVO> getHotMoviesForGuest(Integer limit) {
        return movieMapper.selectList(
                new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
                        .orderByDesc(Movie::getRating)
                        .last("LIMIT " + (limit != null ? limit : 10))
        ).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 添加推荐多样性
     */
    private List<Movie> addDiversity(List<Movie> mainRecommend, List<Movie> candidates,
                                     Integer limit, Set<Long> viewedIds) {
        List<Movie> result = new ArrayList<>();

        // 70% 主推荐
        int mainCount = (int) (limit * 0.7);
        result.addAll(mainRecommend.subList(0, Math.min(mainRecommend.size(), mainCount)));

        // 20% 探索性推荐（中等相关性）
        int exploreCount = (int) (limit * 0.2);
        if (result.size() < limit) {
            List<Movie> exploreMovies = candidates.stream()
                    .filter(m -> !result.contains(m) && !viewedIds.contains(m.getId()))
                    .filter(m -> m.getRating() != null && m.getRating().doubleValue() >= 6.0)
                    .limit(exploreCount)
                    .collect(Collectors.toList());
            result.addAll(exploreMovies);
        }

        // 10% 随机推荐（新电影或冷门电影）
        int randomCount = limit - result.size();
        if (randomCount > 0) {
            List<Movie> randomMovies = candidates.stream()
                    .filter(m -> !result.contains(m) && !viewedIds.contains(m.getId()))
                    .sorted((m1, m2) -> m2.getCreateTime().compareTo(m1.getCreateTime())) // 最新电影优先
                    .limit(randomCount)
                    .collect(Collectors.toList());
            result.addAll(randomMovies);
        }

        return result;
    }

    /**
     * 转换为VO（无推荐理由）
     */
    private MovieVO convertToVO(Movie movie) {
        return convertToVOWithReason(movie, null, null);
    }

    /**
     * 转换为VO（带推荐理由）
     */
    private MovieVO convertToVOWithReason(Movie movie, String reason, String reasonType) {
        MovieVO vo = new MovieVO();
        BeanUtils.copyProperties(movie, vo);
        vo.setRecommendationReason(reason);
        vo.setReasonType(reasonType);
        return vo;
    }

    /**
     * 生成推荐理由
     */
    private String generateRecommendationReason(Movie movie, UserPreference preference, double score, String type) {
        return switch (type) {
            case "personalized" -> generatePersonalizedReason(movie, preference, score);
            case "similar" -> "因为你的观影偏好相似";
            case "hot" -> generateHotReason(movie);
            default -> null;
        };
    }

    /**
     * 生成个性化推荐理由
     */
    private String generatePersonalizedReason(Movie movie, UserPreference preference, double score) {
        List<String> reasons = new ArrayList<>();

        // 类型匹配
        if (movie.getGenre() != null && !preference.preferredGenres.isEmpty()) {
            Set<String> movieGenres = Arrays.stream(movie.getGenre().split(","))
                    .map(String::trim)
                    .collect(Collectors.toSet());

            movieGenres.retainAll(preference.preferredGenres);
            if (!movieGenres.isEmpty()) {
                reasons.add("符合你的" + String.join("、", movieGenres) + "偏好");
            }
        }

        // 高评分
        if (movie.getRating() != null && movie.getRating().doubleValue() >= 8.0) {
            reasons.add("高分好评");
        } else if (movie.getRating() != null && movie.getRating().doubleValue() >= 7.0) {
            reasons.add("口碑不错");
        }

        // 新片
        if (movie.getCreateTime() != null) {
            long daysSince = ChronoUnit.DAYS.between(movie.getCreateTime(), LocalDateTime.now());
            if (daysSince <= 7) {
                reasons.add("最新上映");
            }
        }

        return reasons.isEmpty() ? "为你精选" : String.join(" · ", reasons);
    }

    /**
     * 生成热门电影推荐理由
     */
    private String generateHotReason(Movie movie) {
        List<String> reasons = new ArrayList<>();

        if (movie.getRating() != null && movie.getRating().doubleValue() >= 8.0) {
            reasons.add("高分热门");
        }

        if (movie.getCreateTime() != null) {
            long daysSince = ChronoUnit.DAYS.between(movie.getCreateTime(), LocalDateTime.now());
            if (daysSince <= 30) {
                reasons.add("近期热映");
            }
        }

        return reasons.isEmpty() ? "热门推荐" : String.join(" · ", reasons);
    }

    /**
     * 异步记录推荐展示事件
     */
    @Async("statisticsExecutor")
    private void trackRecommendationExposures(Long userId, List<MovieVO> movies,
                                             String recommendationType, String sourcePage) {
        try {
            for (int i = 0; i < movies.size(); i++) {
                statisticsService.recordExposure(
                        userId,
                        movies.get(i).getId(),
                        recommendationType,
                        i + 1,  // 位置从1开始
                        sourcePage
                );
            }
            log.debug("Recorded {} {} exposures", movies.size(), recommendationType);
        } catch (Exception e) {
            log.error("Failed to track recommendation exposures", e);
            // Don't propagate exception to avoid affecting main flow
        }
    }

    /**
     * 用户偏好内部类
     */
    private static class UserPreference {
        Set<String> preferredGenres = new HashSet<>();
        double avgRating = 7.0;
    }
}
