package com.movie.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * Create Schedule DTO (Admin)
 */
@Data
public class CreateScheduleDTO {
    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotNull(message = "Hall ID is required")
    private Long hallId;

    @NotNull(message = "Start time is required")
    private String startTime;

    @NotNull(message = "End time is required")
    private String endTime;

    @NotNull(message = "Price is required")
    private BigDecimal price;

    private Integer availableSeats;
}
