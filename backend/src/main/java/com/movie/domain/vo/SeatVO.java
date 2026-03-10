package com.movie.domain.vo;

import lombok.Data;

/**
 * Seat Status VO
 */
@Data
public class SeatVO {
    private Long id;
    private Integer seatRow;
    private Integer seatCol;
    private String seatCode;
    private Integer status; // 1: available, 2: reserved, 3: sold
}
