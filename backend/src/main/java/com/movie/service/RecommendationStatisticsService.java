package com.movie.service;

import com.movie.domain.vo.RecommendationStatisticsVO;

/**
 * Recommendation Statistics Service Interface
 * 推荐统计服务接口
 */
public interface RecommendationStatisticsService {

    /**
     * Record recommendation exposure (when recommendations are shown to user)
     * 记录推荐展示
     *
     * @param userId 用户ID（0表示未登录）
     * @param movieId 电影ID
     * @param recommendationType 推荐类型: personalized, similar, hot
     * @param position 推荐位置（1-10）
     * @param sourcePage 来源页面: home, movie_detail
     */
    void recordExposure(Long userId, Long movieId, String recommendationType,
                       Integer position, String sourcePage);

    /**
     * Record recommendation click (when user clicks on a recommended movie)
     * 记录推荐点击
     *
     * @param userId 用户ID（0表示未登录）
     * @param movieId 电影ID
     * @param recommendationType 推荐类型: personalized, similar, hot
     * @param position 推荐位置
     * @param sourcePage 来源页面
     * @param exposureId 对应的展示记录ID
     */
    void recordClick(Long userId, Long movieId, String recommendationType,
                    Integer position, String sourcePage, Long exposureId);

    /**
     * Record recommendation conversion (when user completes a purchase)
     * 记录推荐转化
     *
     * @param userId 用户ID
     * @param movieId 电影ID
     * @param orderId 订单ID
     * @param amount 订单金额
     */
    void recordConversion(Long userId, Long movieId, Long orderId, java.math.BigDecimal amount);

    /**
     * Get overall recommendation statistics
     * 获取推荐系统整体统计
     *
     * @return 统计数据
     */
    RecommendationStatisticsVO getOverallStatistics();

    /**
     * Get statistics by recommendation type
     * 获取按类型统计的推荐数据
     *
     * @param recommendationType 推荐类型
     * @return 统计数据
     */
    RecommendationStatisticsVO getStatisticsByType(String recommendationType);

    /**
     * Try to find the most recent recommendation exposure for a user-movie pair
     * 查找用户最近的推荐展示记录
     *
     * @param userId 用户ID
     * @param movieId 电影ID
     * @param daysAgo 查找最近多少天内的记录
     * @return 展示记录ID，如果没有找到返回null
     */
    Long findRecentExposure(Long userId, Long movieId, Integer daysAgo);
}
