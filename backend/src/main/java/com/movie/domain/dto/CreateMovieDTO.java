package com.movie.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Create Movie DTO (Admin)
 */
@Data
public class CreateMovieDTO {
    @NotBlank(message = "Movie title is required")
    private String title;

    private String poster;

    @NotBlank(message = "Director is required")
    private String director;

    private String actors;

    private String genre;

    @NotNull(message = "Duration is required")
    private Integer duration;

    private String releaseDate;

    private String description;

    private Integer status;
}
