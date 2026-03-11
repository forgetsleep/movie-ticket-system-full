package com.movie.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Message Query DTO
 */
@Data
@Schema(description = "Message query parameters")
public class MessageQueryDTO {

    @Schema(description = "Message type (1-order, 2-coupon, 3-system, 4-promotion)")
    private Integer type;

    @Schema(description = "Read status (null-all, false-unread, true-read)")
    private Boolean isRead;

    @Schema(description = "Page number (default 1)")
    private Integer page = 1;

    @Schema(description = "Page size (default 20)")
    private Integer size = 20;
}
