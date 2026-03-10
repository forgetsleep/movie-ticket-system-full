package com.movie.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * Create Order DTO
 */
@Data
public class CreateOrderDTO {
    @NotNull(message = "Schedule ID cannot be null")
    private Long scheduleId;

    @NotEmpty(message = "Seats cannot be empty")
    private List<SeatSelection> seats;

    private Long couponId;

    private Integer pointsUsed;

    @Data
    public static class SeatSelection {
        private Integer row;
        private Integer col;
        private String seatCode;
    }
}
