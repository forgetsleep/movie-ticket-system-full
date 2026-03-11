package com.movie.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Refund Request DTO
 */
@Data
public class RefundRequestDTO {
    @NotNull(message = "Order ID cannot be null")
    private Long orderId;

    @NotBlank(message = "Refund reason cannot be blank")
    private String reason;
}
