package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * User Preference Entity
 * 用户偏好实体类
 */
@Data
@TableName("user_preference")
public class UserPreference {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 喜爱的电影类型（JSON数组）
     */
    private String favoriteGenres;

    /**
     * 偏好的影院ID列表（JSON数组）
     */
    private String preferredCinemas;

    /**
     * 座位偏好：1-中间 2-后排 3-前排 4-无偏好
     */
    private Integer seatPreference;

    /**
     * 是否开启通知：0-关闭 1-开启
     */
    private Integer notificationEnabled;

    /**
     * 邮件通知：0-关闭 1-开启
     */
    private Integer emailNotification;

    /**
     * 短信通知：0-关闭 1-开启
     */
    private Integer smsNotification;

    /**
     * 电影上映提醒：0-关闭 1-开启
     */
    private Integer movieReminder;

    /**
     * 优惠券过期提醒：0-关闭 1-开启
     */
    private Integer couponReminder;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
