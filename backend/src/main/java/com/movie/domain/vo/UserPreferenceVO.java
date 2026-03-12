package com.movie.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * User Preference Setting VO
 * 用户偏好设置视图对象
 */
@Data
public class UserPreferenceVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 喜爱的电影类型列表
     */
    private List<String> favoriteGenres;

    /**
     * 偏好的影院ID列表
     */
    private List<Long> preferredCinemas;

    /**
     * 座位偏好：1-中间 2-后排 3-前排 4-无偏好
     */
    private Integer seatPreference;

    /**
     * 是否开启通知
     */
    private Boolean notificationEnabled;

    /**
     * 邮件通知
     */
    private Boolean emailNotification;

    /**
     * 短信通知
     */
    private Boolean smsNotification;

    /**
     * 电影上映提醒
     */
    private Boolean movieReminder;

    /**
     * 优惠券过期提醒
     */
    private Boolean couponReminder;
}
