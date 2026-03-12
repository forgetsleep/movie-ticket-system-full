package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movie.domain.entity.UserPreference;
import com.movie.domain.vo.UserPreferenceVO;
import com.movie.mapper.UserPreferenceMapper;
import com.movie.service.UserPreferenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * User Preference Service Implementation
 * 用户偏好服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserPreferenceServiceImpl implements UserPreferenceService {

    private final UserPreferenceMapper userPreferenceMapper;
    private final ObjectMapper objectMapper;

    @Override
    public UserPreferenceVO getUserPreference(Long userId) {
        UserPreference preference = userPreferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>()
                        .eq(UserPreference::getUserId, userId)
        );

        if (preference == null) {
            // 返回默认偏好
            return createDefaultPreferenceVO(userId);
        }

        return convertToVO(preference);
    }

    @Override
    public Boolean updateUserPreference(Long userId, UserPreferenceVO preferenceVO) {
        UserPreference preference = userPreferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>()
                        .eq(UserPreference::getUserId, userId)
        );

        if (preference == null) {
            // 创建新偏好
            preference = new UserPreference();
            preference.setUserId(userId);
            preference.setCreateTime(LocalDateTime.now());
        }

        // 更新字段
        try {
            if (preferenceVO.getFavoriteGenres() != null) {
                preference.setFavoriteGenres(objectMapper.writeValueAsString(preferenceVO.getFavoriteGenres()));
            }
            if (preferenceVO.getPreferredCinemas() != null) {
                preference.setPreferredCinemas(objectMapper.writeValueAsString(preferenceVO.getPreferredCinemas()));
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize preference data", e);
            return false;
        }

        if (preferenceVO.getSeatPreference() != null) {
            preference.setSeatPreference(preferenceVO.getSeatPreference());
        }
        if (preferenceVO.getNotificationEnabled() != null) {
            preference.setNotificationEnabled(preferenceVO.getNotificationEnabled() ? 1 : 0);
        }
        if (preferenceVO.getEmailNotification() != null) {
            preference.setEmailNotification(preferenceVO.getEmailNotification() ? 1 : 0);
        }
        if (preferenceVO.getSmsNotification() != null) {
            preference.setSmsNotification(preferenceVO.getSmsNotification() ? 1 : 0);
        }
        if (preferenceVO.getMovieReminder() != null) {
            preference.setMovieReminder(preferenceVO.getMovieReminder() ? 1 : 0);
        }
        if (preferenceVO.getCouponReminder() != null) {
            preference.setCouponReminder(preferenceVO.getCouponReminder() ? 1 : 0);
        }

        preference.setUpdateTime(LocalDateTime.now());

        int result;
        if (preference.getId() == null) {
            result = userPreferenceMapper.insert(preference);
        } else {
            result = userPreferenceMapper.updateById(preference);
        }

        return result > 0;
    }

    @Override
    public void initUserPreference(Long userId) {
        UserPreference preference = new UserPreference();
        preference.setUserId(userId);
        preference.setSeatPreference(1); // 默认中间座位
        preference.setNotificationEnabled(1); // 默认开启通知
        preference.setMovieReminder(1); // 默认开启电影提醒
        preference.setCouponReminder(1); // 默认开启优惠券提醒
        preference.setEmailNotification(0);
        preference.setSmsNotification(0);
        preference.setCreateTime(LocalDateTime.now());
        preference.setUpdateTime(LocalDateTime.now());

        userPreferenceMapper.insert(preference);

        log.info("Initialized preference for user: {}", userId);
    }

    private UserPreferenceVO convertToVO(UserPreference preference) {
        UserPreferenceVO vo = new UserPreferenceVO();
        vo.setUserId(preference.getUserId());
        vo.setSeatPreference(preference.getSeatPreference());
        vo.setNotificationEnabled(preference.getNotificationEnabled() == 1);
        vo.setEmailNotification(preference.getEmailNotification() == 1);
        vo.setSmsNotification(preference.getSmsNotification() == 1);
        vo.setMovieReminder(preference.getMovieReminder() == 1);
        vo.setCouponReminder(preference.getCouponReminder() == 1);

        // 解析JSON
        if (preference.getFavoriteGenres() != null) {
            try {
                vo.setFavoriteGenres(objectMapper.readValue(
                        preference.getFavoriteGenres(),
                        new TypeReference<List<String>>() {}
                ));
            } catch (JsonProcessingException e) {
                log.error("Failed to parse favorite genres: {}", preference.getFavoriteGenres(), e);
                vo.setFavoriteGenres(new ArrayList<>());
            }
        }

        if (preference.getPreferredCinemas() != null) {
            try {
                vo.setPreferredCinemas(objectMapper.readValue(
                        preference.getPreferredCinemas(),
                        new TypeReference<List<Long>>() {}
                ));
            } catch (JsonProcessingException e) {
                log.error("Failed to parse preferred cinemas: {}", preference.getPreferredCinemas(), e);
                vo.setPreferredCinemas(new ArrayList<>());
            }
        }

        return vo;
    }

    private UserPreferenceVO createDefaultPreferenceVO(Long userId) {
        UserPreferenceVO vo = new UserPreferenceVO();
        vo.setUserId(userId);
        vo.setSeatPreference(1);
        vo.setNotificationEnabled(true);
        vo.setEmailNotification(false);
        vo.setSmsNotification(false);
        vo.setMovieReminder(true);
        vo.setCouponReminder(true);
        return vo;
    }
}
