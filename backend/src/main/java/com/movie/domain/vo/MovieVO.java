package com.movie.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Movie VO
 */
@Data
public class MovieVO {
    private Long id;
    private String title;
    private String poster;
    private String director;
    private String actors;
    private String genre;
    private Integer duration;

    // 临时忽略日期字段以避免序列化问题
    @JsonIgnore
    private LocalDate releaseDate;

    private String description;
    private BigDecimal rating;
    private Integer status;

    // 推荐理由（仅用于推荐场景）
    private String recommendationReason;
    private String reasonType; // "genre_match", "high_rating", "similar", "trending"
}
