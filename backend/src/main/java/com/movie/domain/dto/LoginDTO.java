package com.movie.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Login DTO
 */
@Data
public class LoginDTO {
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @NotBlank(message = "Password cannot be blank")
    private String password;
}
