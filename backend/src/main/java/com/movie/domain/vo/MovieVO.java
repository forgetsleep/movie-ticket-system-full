package com.movie.domain.vo;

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
    private LocalDate releaseDate;
    private String description;
    private BigDecimal rating;
    private Integer status;
}
