-- Create user message table
CREATE TABLE IF NOT EXISTS user_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Message ID',
    user_id BIGINT NOT NULL COMMENT 'User ID',
    type TINYINT NOT NULL DEFAULT 1 COMMENT 'Message type: 1-order, 2-coupon, 3-system, 4-promotion',
    title VARCHAR(200) NOT NULL COMMENT 'Message title',
    content TEXT NOT NULL COMMENT 'Message content',
    related_id BIGINT DEFAULT NULL COMMENT 'Related entity ID (order_id, coupon_id, etc.)',
    is_read BOOLEAN DEFAULT FALSE COMMENT 'Read status',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User message notification table';
