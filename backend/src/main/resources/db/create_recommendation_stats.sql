-- 推荐系统统计追踪表
-- 创建日期: 2025-01-11
-- 用途: 记录推荐展示、点击、转化数据，用于分析和优化推荐算法

-- 推荐展示记录表
CREATE TABLE IF NOT EXISTS recommendation_exposure (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID（0表示未登录）',
    movie_id BIGINT NOT NULL COMMENT '电影ID',
    recommendation_type VARCHAR(20) NOT NULL COMMENT '推荐类型: personalized, similar, hot',
    position INT NOT NULL COMMENT '推荐位置（1-10）',
    source_page VARCHAR(50) COMMENT '来源页面: home, movie_detail',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '展示时间',
    INDEX idx_user_movie (user_id, movie_id),
    INDEX idx_type_time (recommendation_type, created_time),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐展示记录表';

-- 推荐点击记录表
CREATE TABLE IF NOT EXISTS recommendation_click (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID（0表示未登录）',
    movie_id BIGINT NOT NULL COMMENT '电影ID',
    recommendation_type VARCHAR(20) NOT NULL COMMENT '推荐类型: personalized, similar, hot',
    position INT NOT NULL COMMENT '点击时的推荐位置',
    source_page VARCHAR(50) COMMENT '来源页面: home, movie_detail',
    exposure_id BIGINT COMMENT '对应的展示记录ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点击时间',
    INDEX idx_user_movie (user_id, movie_id),
    INDEX idx_type_time (recommendation_type, created_time),
    INDEX idx_exposure (exposure_id),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐点击记录表';

-- 推荐转化记录表（购票）
CREATE TABLE IF NOT EXISTS recommendation_conversion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    movie_id BIGINT NOT NULL COMMENT '电影ID',
    recommendation_type VARCHAR(20) COMMENT '推荐类型（如果能追溯到）',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '转化时间',
    INDEX idx_user_movie (user_id, movie_id),
    INDEX idx_order (order_id),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐转化记录表';

-- 分析表以更新索引统计信息
ANALYZE TABLE recommendation_exposure;
ANALYZE TABLE recommendation_click;
ANALYZE TABLE recommendation_conversion;
