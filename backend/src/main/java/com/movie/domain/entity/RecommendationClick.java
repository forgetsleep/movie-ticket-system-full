package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Recommendation Click Entity
 * 推荐点击记录实体
 */
@Data
@TableName("recommendation_click")
public class RecommendationClick {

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
     * 点击时的推荐位置
     */
    private Integer position;

    /**
     * 来源页面: home, movie_detail
     */
    private String sourcePage;

    /**
     * 对应的展示记录ID
     */
    private Long exposureId;

    /**
     * 点击时间
     */
    private LocalDateTime createdTime;
}
