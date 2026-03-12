package com.movie.domain.vo;

import lombok.Data;

import java.time.YearMonth;

/**
 * Monthly Viewing VO
 * 月度观影统计视图对象
 */
@Data
public class MonthlyViewingVO {

    /**
     * 年月
     */
    private YearMonth yearMonth;

    /**
     * 观影次数
     */
    private Long viewingCount;

    /**
     * 消费金额
     */
    private java.math.BigDecimal spending;

    /**
     * 观影电影数
     */
    private Long movieCount;
}
