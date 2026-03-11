package com.movie.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Send Message DTO (Admin)
 */
@Data
@Schema(description = "Send system message")
public class SendMessageDTO {

    @NotNull(message = "Target user ID is required")
    @Schema(description = "Target user ID (0 for broadcast)")
    private Long userId;

    @NotBlank(message = "Title is required")
    @Schema(description = "Message title")
    private String title;

    @NotBlank(message = "Content is required")
    @Schema(description = "Message content")
    private String content;

    @Schema(description = "Related entity ID")
    private Long relatedId;
}
