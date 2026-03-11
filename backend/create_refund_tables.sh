#!/bin/bash

# 连接数据库并创建表
mysql -u root movie_ticket_system << 'EOF'

-- Create refund_record table
CREATE TABLE IF NOT EXISTS refund_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    order_id BIGINT NOT NULL COMMENT 'Order ID',
    order_no VARCHAR(50) NOT NULL COMMENT 'Order number',
    user_id BIGINT NOT NULL COMMENT 'User ID',
    refund_amount DECIMAL(10, 2) NOT NULL COMMENT 'Refund amount',
    points_refunded INT DEFAULT 0 COMMENT 'Points refunded',
    coupon_returned INT DEFAULT 0 COMMENT 'Coupon returned (0-no, 1-yes)',
    reason VARCHAR(255) NOT NULL COMMENT 'Refund reason',
    status TINYINT DEFAULT 0 COMMENT 'Refund status: 0-pending, 1-approved, 2-rejected, 3-completed',
    reject_reason VARCHAR(255) COMMENT 'Rejection reason',
    approve_time DATETIME COMMENT 'Approval time',
    refund_time DATETIME COMMENT 'Refund completion time',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Refund record table';

-- Check and add ticket_no column if not exists
ALTER TABLE orders ADD COLUMN IF NOT EXISTS ticket_no VARCHAR(50) COMMENT 'Ticket number' AFTER order_no;

SELECT 'Tables created successfully' AS Result;

EOF
