package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Daily Trend VO
 * 每日趋势视图对象
 */
@Data
public class DailyTrendVO {
    /**
     * 日期
     */
    private LocalDate date;

    /**
     * 展示次数
     */
    private Long exposures;

    /**
     * 点击次数
     */
    private Long clicks;

    /**
     * 转化次数
     */
    private Long conversions;

    /**
     * 点击率（百分比）
     */
    private BigDecimal clickRate;

    /**
     * 转化率（百分比）
     */
    private BigDecimal conversionRate;
}
