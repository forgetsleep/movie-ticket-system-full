package com.movie.common.utils;

import com.movie.common.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Security Utils Configuration
 */
@Configuration
@RequiredArgsConstructor
public class SecurityUtilsConfig {

    private final JwtUtils jwtUtils;

    @PostConstruct
    public void init() {
        SecurityUtils.setJwtUtils(jwtUtils);
    }
}
