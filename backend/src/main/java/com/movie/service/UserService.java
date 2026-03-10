package com.movie.service;

import com.movie.domain.dto.LoginDTO;
import com.movie.domain.dto.RegisterDTO;
import com.movie.domain.entity.User;
import com.movie.domain.vo.LoginVO;

/**
 * User Service Interface
 */
public interface UserService {

    /**
     * User login
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * User registration
     */
    void register(RegisterDTO registerDTO);

    /**
     * Get user info by ID
     */
    User getUserById(Long userId);

    /**
     * Get current user info
     */
    LoginVO.UserInfoVO getCurrentUser(Long userId);

    /**
     * Update user info
     */
    void updateUser(Long userId, User user);

    /**
     * Change password
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
