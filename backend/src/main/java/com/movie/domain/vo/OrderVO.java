package com.movie.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Order VO
 */
@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private String ticketNo;
    private Long userId;
    private Long scheduleId;
    private String movieTitle;
    private String moviePoster;
    private String cinemaName;
    private String hallName;
    private String hallType;
    private LocalDateTime startTime;
    private List<SeatInfo> seats;
    private Integer ticketCount;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private Long couponId;
    private Integer pointsUsed;
    private Integer pointsEarned;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;

    @Data
    public static class SeatInfo {
        private Integer row;
        private Integer col;
        private String seatCode;
    }
}
