package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Recommendation Exposure Entity
 * 推荐展示记录实体
 */
@Data
@TableName("recommendation_exposure")
public class RecommendationExposure {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（0表示未登录）
     */
    private Long userId;

    /**
     * 电影ID
     */
    private Long movieId;

    /**
     * 推荐类型: personalized, similar, hot
     */
    private String recommendationType;

    /**
     * 推荐位置（1-10）
     */
    private Integer position;

    /**
     * 来源页面: home, movie_detail
     */
    private String sourcePage;

    /**
     * 展示时间
     */
    private LocalDateTime createdTime;
}
