package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.domain.dto.LoginDTO;
import com.movie.domain.dto.RegisterDTO;
import com.movie.domain.vo.LoginVO;
import com.movie.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 */
@Tag(name = "Authentication", description = "User authentication APIs")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * User login
     */
    @Operation(summary = "User login")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success(loginVO);
    }

    /**
     * User registration
     */
    @Operation(summary = "User registration")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success("Registration successful", null);
    }
}
