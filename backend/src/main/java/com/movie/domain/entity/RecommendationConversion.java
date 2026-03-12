package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Recommendation Conversion Entity
 * 推荐转化记录实体
 */
@Data
@TableName("recommendation_conversion")
public class RecommendationConversion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 电影ID
     */
    private Long movieId;

    /**
     * 推荐类型（如果能追溯到）
     */
    private String recommendationType;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 转化时间
     */
    private LocalDateTime createdTime;
}
