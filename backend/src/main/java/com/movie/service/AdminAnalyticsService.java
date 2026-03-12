package com.movie.service;

import com.movie.domain.vo.AnalyticsDashboardVO;

/**
 * Admin Analytics Service Interface
 * 管理员数据分析服务接口
 */
public interface AdminAnalyticsService {

    /**
     * Get complete analytics dashboard
     * 获取完整的数据分析面板
     */
    AnalyticsDashboardVO getDashboard();

    /**
     * Get analytics dashboard with custom time range
     * 获取自定义时间范围的数据分析
     * @param days 时间范围（天数）
     */
    AnalyticsDashboardVO getDashboard(Integer days);
}
