package com.movie.service;

import com.movie.domain.vo.MonthlyViewingVO;
import com.movie.domain.vo.UserProfileVO;
import com.movie.domain.vo.ViewingHistoryVO;

import java.util.List;
import java.util.Map;

/**
 * User Profile Service Interface
 * 用户个人资料服务接口
 */
public interface UserProfileService {

    /**
     * 获取用户个人资料统计
     *
     * @param userId 用户ID
     * @return 用户个人资料信息
     */
    UserProfileVO getUserProfile(Long userId);

    /**
     * 获取用户观影历史
     *
     * @param userId 用户ID
     * @param page 页码（从1开始）
     * @param pageSize 每页大小
     * @return 观影历史列表
     */
    List<ViewingHistoryVO> getViewingHistory(Long userId, Integer page, Integer pageSize);

    /**
     * 获取用户观影历史总数
     *
     * @param userId 用户ID
     * @return 总记录数
     */
    Long getViewingHistoryCount(Long userId);

    /**
     * 获取用户类型偏好分布
     *
     * @param userId 用户ID
     * @return 类型偏好映射（类型名称 -> 观影次数）
     */
    Map<String, Long> getGenrePreference(Long userId);

    /**
     * 获取用户月度观影趋势
     *
     * @param userId 用户ID
     * @param months 月数（最多12个月）
     * @return 月度观影统计列表
     */
    List<MonthlyViewingVO> getMonthlyViewingTrend(Long userId, Integer months);

    /**
     * 获取用户最爱类型
     *
     * @param userId 用户ID
     * @return 最爱的类型名称
     */
    String getFavoriteGenre(Long userId);

    /**
     * 获取用户观影统计数据
     *
     * @param userId 用户ID
     * @return 观影统计（观影次数、总时长、总消费等）
     */
    Map<String, Object> getViewingStats(Long userId);
}
