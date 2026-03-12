package com.movie.service;

import com.movie.domain.vo.UserPreferenceVO;

/**
 * User Preference Service Interface
 * 用户偏好服务接口
 */
public interface UserPreferenceService {

    /**
     * 获取用户偏好设置
     *
     * @param userId 用户ID
     * @return 用户偏好信息
     */
    UserPreferenceVO getUserPreference(Long userId);

    /**
     * 更新用户偏好设置
     *
     * @param userId 用户ID
     * @param preferenceVO 偏好设置信息
     * @return 是否成功
     */
    Boolean updateUserPreference(Long userId, UserPreferenceVO preferenceVO);

    /**
     * 初始化用户偏好（新用户注册时调用）
     *
     * @param userId 用户ID
     */
    void initUserPreference(Long userId);
}
