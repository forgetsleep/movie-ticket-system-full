package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.common.security.JwtUtils;
import com.movie.domain.dto.LoginDTO;
import com.movie.domain.dto.RegisterDTO;
import com.movie.domain.entity.User;
import com.movie.domain.entity.VipMember;
import com.movie.domain.vo.LoginVO;
import com.movie.mapper.UserMapper;
import com.movie.mapper.VipMemberMapper;
import com.movie.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * User Service Implementation
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final VipMemberMapper vipMemberMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // Authenticate using Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUsername(),
                        loginDTO.getPassword()
                )
        );

        // Get user from database
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        // Check if user is disabled
        if (user.getStatus() == 0) {
            throw new BusinessException(ResponseCode.USER_DISABLED);
        }

        // Generate JWT token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        // Get VIP member info
        VipMember vipMember = vipMemberMapper.selectOne(
                new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, user.getId())
        );

        // Build user info
        LoginVO.UserInfoVO userInfo = new LoginVO.UserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getEmail(),
                vipMember != null ? vipMember.getVipLevel() : 1,
                vipMember != null ? vipMember.getPoints() : 0,
                user.getRole()
        );

        return new LoginVO(token, userInfo);
    }

    @Override
    @Transactional
    public void register(RegisterDTO registerDTO) {
        // Check if username already exists
        User existingUser = userMapper.selectByUsername(registerDTO.getUsername());
        if (existingUser != null) {
            throw new BusinessException(ResponseCode.USER_ALREADY_EXISTS);
        }

        // Create new user
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(1);
        user.setRole("USER"); // Default role for new users

        // Save user
        int result = userMapper.insert(user);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to create user");
        }

        // Create default VIP member record
        VipMember vipMember = new VipMember();
        vipMember.setUserId(user.getId());
        vipMember.setVipLevel(1); // Default level
        vipMember.setPoints(0); // Default points
        vipMember.setExpireTime(null); // No expiration for basic member

        vipMemberMapper.insert(vipMember);
    }

    @Override
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    public LoginVO.UserInfoVO getCurrentUser(Long userId) {
        User user = getUserById(userId);

        // Get VIP member info
        VipMember vipMember = vipMemberMapper.selectOne(
                new LambdaQueryWrapper<VipMember>().eq(VipMember::getUserId, userId)
        );

        return new LoginVO.UserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getEmail(),
                vipMember != null ? vipMember.getVipLevel() : 1,
                vipMember != null ? vipMember.getPoints() : 0,
                user.getRole()
        );
    }

    @Override
    @Transactional
    public void updateUser(Long userId, User user) {
        User existingUser = getUserById(userId);

        // Update only allowed fields
        if (user.getNickname() != null) {
            existingUser.setNickname(user.getNickname());
        }
        if (user.getAvatar() != null) {
            existingUser.setAvatar(user.getAvatar());
        }
        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone());
        }
        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }

        int result = userMapper.updateById(existingUser);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to update user");
        }
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResponseCode.INVALID_PASSWORD);
        }

        // Encode and update new password
        user.setPassword(passwordEncoder.encode(newPassword));
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ERROR, "Failed to change password");
        }
    }
}
