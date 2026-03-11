package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Movie Schedule VO
 */
@Data
public class ScheduleVO {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private String moviePoster;
    private Long hallId;
    private String hallName;
    private String hallType;
    private Long cinemaId;
    private String cinemaName;
    private String cinemaAddress;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal price;
    private Integer availableSeats;
    private Integer status;
    private Integer rowCount;
    private Integer colCount;
}
