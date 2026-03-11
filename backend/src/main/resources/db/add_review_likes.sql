-- 影论点赞功能数据库设计
USE movie_ticket_system;

-- 1. 在movie_review表添加like_count字段
ALTER TABLE movie_review ADD COLUMN like_count INT DEFAULT 0 COMMENT '点赞数';

-- 2. 创建review_like表存储点赞记录
CREATE TABLE IF NOT EXISTS review_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    review_id BIGINT NOT NULL COMMENT '影评ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    UNIQUE KEY uk_review_user (review_id, user_id) COMMENT '同一用户对同一影评只能点赞一次',
    INDEX idx_review_id (review_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (review_id) REFERENCES movie_review(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='影评点赞表';

-- 3. 初始化现有影评的点赞数为0
UPDATE movie_review SET like_count = 0 WHERE like_count IS NULL;
