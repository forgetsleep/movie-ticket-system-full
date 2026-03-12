package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.domain.entity.RecommendationClick;
import com.movie.domain.entity.RecommendationConversion;
import com.movie.domain.entity.RecommendationExposure;
import com.movie.domain.vo.RecommendationStatisticsVO;
import com.movie.mapper.RecommendationClickMapper;
import com.movie.mapper.RecommendationConversionMapper;
import com.movie.mapper.RecommendationExposureMapper;
import com.movie.service.RecommendationStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Recommendation Statistics Service Implementation
 * 推荐统计服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationStatisticsServiceImpl implements RecommendationStatisticsService {

    private final RecommendationExposureMapper exposureMapper;
    private final RecommendationClickMapper clickMapper;
    private final RecommendationConversionMapper conversionMapper;

    @Override
    @Transactional
    public void recordExposure(Long userId, Long movieId, String recommendationType,
                               Integer position, String sourcePage) {
        try {
            RecommendationExposure exposure = new RecommendationExposure();
            exposure.setUserId(userId != null ? userId : 0L);
            exposure.setMovieId(movieId);
            exposure.setRecommendationType(recommendationType);
            exposure.setPosition(position);
            exposure.setSourcePage(sourcePage);
            exposure.setCreatedTime(LocalDateTime.now());

            exposureMapper.insert(exposure);
            log.debug("Recorded exposure: userId={}, movieId={}, type={}, position={}",
                     userId, movieId, recommendationType, position);
        } catch (Exception e) {
            log.error("Failed to record exposure", e);
            // Don't throw exception to avoid affecting main business logic
        }
    }

    @Override
    @Transactional
    public void recordClick(Long userId, Long movieId, String recommendationType,
                            Integer position, String sourcePage, Long exposureId) {
        try {
            RecommendationClick click = new RecommendationClick();
            click.setUserId(userId != null ? userId : 0L);
            click.setMovieId(movieId);
            click.setRecommendationType(recommendationType);
            click.setPosition(position);
            click.setSourcePage(sourcePage);
            click.setExposureId(exposureId);
            click.setCreatedTime(LocalDateTime.now());

            clickMapper.insert(click);
            log.debug("Recorded click: userId={}, movieId={}, type={}, position={}",
                     userId, movieId, recommendationType, position);
        } catch (Exception e) {
            log.error("Failed to record click", e);
            // Don't throw exception to avoid affecting main business logic
        }
    }

    @Override
    @Transactional
    public void recordConversion(Long userId, Long movieId, Long orderId, BigDecimal amount) {
        try {
            // Try to find recent exposure to track recommendation type
            Long recentExposureId = findRecentExposure(userId, movieId, 30);

            RecommendationConversion conversion = new RecommendationConversion();
            conversion.setUserId(userId);
            conversion.setMovieId(movieId);
            conversion.setOrderId(orderId);
            conversion.setAmount(amount);
            conversion.setCreatedTime(LocalDateTime.now());

            // If we found a recent exposure, try to get its type
            if (recentExposureId != null) {
                RecommendationExposure exposure = exposureMapper.selectById(recentExposureId);
                if (exposure != null) {
                    conversion.setRecommendationType(exposure.getRecommendationType());
                }
            }

            conversionMapper.insert(conversion);
            log.debug("Recorded conversion: userId={}, movieId={}, orderId={}, amount={}",
                     userId, movieId, orderId, amount);
        } catch (Exception e) {
            log.error("Failed to record conversion", e);
            // Don't throw exception to avoid affecting main business logic
        }
    }

    @Override
    public RecommendationStatisticsVO getOverallStatistics() {
        RecommendationStatisticsVO stats = new RecommendationStatisticsVO();

        // Total exposures (last 30 days)
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        Long totalExposures = exposureMapper.selectCount(
                new LambdaQueryWrapper<RecommendationExposure>()
                        .ge(RecommendationExposure::getCreatedTime, thirtyDaysAgo)
        );
        stats.setTotalExposures(totalExposures);

        // Total clicks (last 30 days)
        Long totalClicks = clickMapper.selectCount(
                new LambdaQueryWrapper<RecommendationClick>()
                        .ge(RecommendationClick::getCreatedTime, thirtyDaysAgo)
        );
        stats.setTotalClicks(totalClicks);

        // Total conversions (last 30 days)
        Long totalConversions = conversionMapper.selectCount(
                new LambdaQueryWrapper<RecommendationConversion>()
                        .ge(RecommendationConversion::getCreatedTime, thirtyDaysAgo)
        );
        stats.setTotalConversions(totalConversions);

        // Calculate rates
        if (totalExposures > 0) {
            BigDecimal clickRate = BigDecimal.valueOf(totalClicks * 100.0 / totalExposures)
                    .setScale(2, RoundingMode.HALF_UP);
            stats.setClickRate(clickRate);

            BigDecimal conversionRate = BigDecimal.valueOf(totalConversions * 100.0 / totalExposures)
                    .setScale(2, RoundingMode.HALF_UP);
            stats.setConversionRate(conversionRate);

            BigDecimal conversionsPer100 = BigDecimal.valueOf(totalConversions * 100.0 / totalExposures)
                    .setScale(2, RoundingMode.HALF_UP);
            stats.setConversionsPer100Exposures(conversionsPer100);
        }

        // Calculate click rates by type
        stats.setPersonalizedClickRate(calculateClickRateByType("personalized", thirtyDaysAgo));
        stats.setSimilarClickRate(calculateClickRateByType("similar", thirtyDaysAgo));
        stats.setHotClickRate(calculateClickRateByType("hot", thirtyDaysAgo));

        // Calculate effectiveness score (0-100)
        stats.setEffectivenessScore(calculateEffectivenessScore(stats));

        return stats;
    }

    @Override
    public RecommendationStatisticsVO getStatisticsByType(String recommendationType) {
        RecommendationStatisticsVO stats = new RecommendationStatisticsVO();

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        // Total exposures for this type
        Long totalExposures = exposureMapper.selectCount(
                new LambdaQueryWrapper<RecommendationExposure>()
                        .eq(RecommendationExposure::getRecommendationType, recommendationType)
                        .ge(RecommendationExposure::getCreatedTime, thirtyDaysAgo)
        );
        stats.setTotalExposures(totalExposures);

        // Total clicks for this type
        Long totalClicks = clickMapper.selectCount(
                new LambdaQueryWrapper<RecommendationClick>()
                        .eq(RecommendationClick::getRecommendationType, recommendationType)
                        .ge(RecommendationClick::getCreatedTime, thirtyDaysAgo)
        );
        stats.setTotalClicks(totalClicks);

        // Total conversions for this type
        Long totalConversions = conversionMapper.selectCount(
                new LambdaQueryWrapper<RecommendationConversion>()
                        .eq(RecommendationConversion::getRecommendationType, recommendationType)
                        .ge(RecommendationConversion::getCreatedTime, thirtyDaysAgo)
        );
        stats.setTotalConversions(totalConversions);

        // Calculate rates
        if (totalExposures > 0) {
            BigDecimal clickRate = BigDecimal.valueOf(totalClicks * 100.0 / totalExposures)
                    .setScale(2, RoundingMode.HALF_UP);
            stats.setClickRate(clickRate);

            BigDecimal conversionRate = BigDecimal.valueOf(totalConversions * 100.0 / totalExposures)
                    .setScale(2, RoundingMode.HALF_UP);
            stats.setConversionRate(conversionRate);
        }

        stats.setEffectivenessScore(calculateEffectivenessScore(stats));

        return stats;
    }

    @Override
    public Long findRecentExposure(Long userId, Long movieId, Integer daysAgo) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(daysAgo);

        RecommendationExposure exposure = exposureMapper.selectOne(
                new LambdaQueryWrapper<RecommendationExposure>()
                        .eq(RecommendationExposure::getUserId, userId)
                        .eq(RecommendationExposure::getMovieId, movieId)
                        .ge(RecommendationExposure::getCreatedTime, cutoffTime)
                        .orderByDesc(RecommendationExposure::getCreatedTime)
                        .last("LIMIT 1")
        );

        return exposure != null ? exposure.getId() : null;
    }

    /**
     * Calculate click rate by recommendation type
     */
    private BigDecimal calculateClickRateByType(String type, LocalDateTime since) {
        Long exposures = exposureMapper.selectCount(
                new LambdaQueryWrapper<RecommendationExposure>()
                        .eq(RecommendationExposure::getRecommendationType, type)
                        .ge(RecommendationExposure::getCreatedTime, since)
        );

        if (exposures == 0) {
            return BigDecimal.ZERO;
        }

        Long clicks = clickMapper.selectCount(
                new LambdaQueryWrapper<RecommendationClick>()
                        .eq(RecommendationClick::getRecommendationType, type)
                        .ge(RecommendationClick::getCreatedTime, since)
        );

        return BigDecimal.valueOf(clicks * 100.0 / exposures)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate overall effectiveness score (0-100)
     * Based on click rate (40%), conversion rate (40%), and engagement diversity (20%)
     */
    private Double calculateEffectivenessScore(RecommendationStatisticsVO stats) {
        double score = 0.0;

        // Click rate contribution (40%)
        // Good click rate: >10% = 40 points, 5-10% = 20-40 points, <5% = 0-20 points
        double clickRate = stats.getClickRate() != null ? stats.getClickRate().doubleValue() : 0.0;
        double clickScore = Math.min(clickRate * 4, 40.0);

        // Conversion rate contribution (40%)
        // Good conversion rate: >2% = 40 points, 1-2% = 20-40 points, <1% = 0-20 points
        double conversionRate = stats.getConversionRate() != null ? stats.getConversionRate().doubleValue() : 0.0;
        double conversionScore = Math.min(conversionRate * 20, 40.0);

        // Type diversity contribution (20%)
        // Bonus if all three types have reasonable click rates
        double diversityScore = 0.0;
        if (stats.getPersonalizedClickRate() != null && stats.getPersonalizedClickRate().doubleValue() > 0) {
            diversityScore += 7;
        }
        if (stats.getSimilarClickRate() != null && stats.getSimilarClickRate().doubleValue() > 0) {
            diversityScore += 7;
        }
        if (stats.getHotClickRate() != null && stats.getHotClickRate().doubleValue() > 0) {
            diversityScore += 6;
        }

        score = clickScore + conversionScore + diversityScore;

        return Math.min(Math.round(score * 100) / 100.0, 100.0);
    }
}
