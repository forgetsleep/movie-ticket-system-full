package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.entity.User;
import com.movie.domain.vo.LoginVO;
import com.movie.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * User Controller
 */
@Tag(name = "User Management", description = "User profile management APIs")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Get current user info
     */
    @Operation(summary = "Get current user info")
    @GetMapping("/info")
    public Result<LoginVO.UserInfoVO> getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        LoginVO.UserInfoVO userInfo = userService.getCurrentUser(userId);
        return Result.success(userInfo);
    }

    /**
     * Update user info
     */
    @Operation(summary = "Update user info")
    @PutMapping("/info")
    public Result<Void> updateUser(@RequestBody UpdateUserRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = new User();
        user.setNickname(request.getNickname());
        user.setAvatar(request.getAvatar());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        userService.updateUser(userId, user);
        return Result.success("User info updated successfully", null);
    }

    /**
     * Change password
     */
    @Operation(summary = "Change password")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return Result.success("Password changed successfully", null);
    }

    /**
     * Update user request DTO
     */
    @Data
    public static class UpdateUserRequest {
        private String nickname;
        private String avatar;
        private String phone;
        private String email;
    }

    /**
     * Change password request DTO
     */
    @Data
    public static class ChangePasswordRequest {
        @NotBlank(message = "Old password cannot be blank")
        private String oldPassword;

        @NotBlank(message = "New password cannot be blank")
        private String newPassword;
    }
}
