-- 推荐系统性能优化索引
-- 创建日期: 2025-01-11
-- 说明: 为推荐系统查询添加复合索引，提升查询性能

-- 1. 用户行为表复合索引
-- 用于: 获取用户最近行为、行为类型统计
-- 查询示例: SELECT * FROM user_behavior WHERE user_id = ? AND behavior_type = ? ORDER BY create_time DESC LIMIT 50
CREATE INDEX idx_user_behavior_query
ON user_behavior(user_id, behavior_type, create_time DESC);

-- 2. 用户行为表电影索引
-- 用于: 查找某部电影的所有用户行为
-- 查询示例: SELECT * FROM user_behavior WHERE movie_id = ? ORDER BY create_time DESC
CREATE INDEX idx_user_behavior_movie
ON user_behavior(movie_id, create_time DESC);

-- 3. 电影评论表评分索引
-- 用于: 计算电影平均评分、获取高分电影
-- 查询示例: SELECT AVG(rating) FROM movie_review WHERE movie_id = ?
CREATE INDEX idx_movie_review_rating
ON movie_review(movie_id, rating);

-- 4. 电影评论表创建时间索引
-- 用于: 获取最新评论
CREATE INDEX idx_movie_review_time
ON movie_review(create_time DESC);

-- 5. 订单表用户状态索引
-- 用于: 获取用户订单历史、统计用户购票行为
-- 查询示例: SELECT * FROM orders WHERE user_id = ? AND status = ? ORDER BY create_time DESC
CREATE INDEX idx_orders_user_status
ON orders(user_id, status, create_time DESC);

-- 6. 订单表排期索引
-- 用于: 统计场次热度
CREATE INDEX idx_orders_schedule
ON orders(schedule_id, status);

-- 7. 用户收藏表复合索引
-- 用于: 获取用户收藏列表、检查收藏状态
CREATE INDEX idx_user_favorite_user
ON user_favorite(user_id, create_time DESC);

-- 8. 用户收藏表电影索引
-- 用于: 统计电影收藏数量
CREATE INDEX idx_user_favorite_movie
ON user_favorite(movie_id);

-- 9. 电影表状态评分索引
-- 用于: 获取高分热门电影
CREATE INDEX idx_movie_status_rating
ON movie(status, rating DESC, create_time DESC);

-- 10. 电影表类型索引
-- 用于: 按类型查找电影
CREATE INDEX idx_movie_genre
ON movie(genre, status);

-- 分析表以更新索引统计信息
ANALYZE TABLE user_behavior;
ANALYZE TABLE movie_review;
ANALYZE TABLE orders;
ANALYZE TABLE user_favorite;
ANALYZE TABLE movie;
