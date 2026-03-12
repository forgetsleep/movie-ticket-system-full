-- ============================================
-- User Preference Table
-- 用户偏好表
-- ============================================

CREATE TABLE IF NOT EXISTS user_preference (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    favorite_genres VARCHAR(500) COMMENT '喜爱的电影类型（JSON数组）',
    preferred_cinemas TEXT COMMENT '偏好的影院ID列表（JSON数组）',
    seat_preference TINYINT DEFAULT 1 COMMENT '座位偏好：1-中间 2-后排 3-前排 4-无偏好',
    notification_enabled TINYINT DEFAULT 1 COMMENT '是否开启通知：0-关闭 1-开启',
    email_notification TINYINT DEFAULT 0 COMMENT '邮件通知：0-关闭 1-开启',
    sms_notification TINYINT DEFAULT 0 COMMENT '短信通知：0-关闭 1-开启',
    movie_reminder TINYINT DEFAULT 1 COMMENT '电影上映提醒：0-关闭 1-开启',
    coupon_reminder TINYINT DEFAULT 1 COMMENT '优惠券过期提醒：0-关闭 1-开启',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户偏好表';

-- Create indexes
CREATE INDEX idx_user_preference ON user_preference(user_id);
