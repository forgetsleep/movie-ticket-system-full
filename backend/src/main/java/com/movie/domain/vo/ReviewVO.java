package com.movie.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Review VO
 */
@Data
public class ReviewVO {
    private Long id;
    private Long movieId;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Integer rating;
    private String content;
    private LocalDateTime createTime;
}
