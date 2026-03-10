-- Movie Ticket System Database Initialization Script
-- Drop database if exists
DROP DATABASE IF EXISTS movie_ticket_system;

-- Create database
CREATE DATABASE movie_ticket_system
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE movie_ticket_system;

-- ============================================
-- 1. User & VIP Module
-- ============================================

-- User table
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT 'Username',
    password VARCHAR(100) NOT NULL COMMENT 'Password (BCrypt encrypted)',
    nickname VARCHAR(50) COMMENT 'Nickname',
    avatar VARCHAR(255) COMMENT 'Avatar URL',
    phone VARCHAR(20) COMMENT 'Phone number',
    email VARCHAR(100) COMMENT 'Email',
    status TINYINT DEFAULT 1 COMMENT '1:Active 0:Disabled',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User table';

-- VIP member table
CREATE TABLE vip_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    vip_level TINYINT DEFAULT 1 COMMENT '1:Normal 2:Silver 3:Gold 4:Diamond',
    points INT DEFAULT 0 COMMENT 'Points balance',
    expire_time DATETIME COMMENT 'VIP expiration time',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='VIP member table';

-- ============================================
-- 2. Cinema & Movie Module
-- ============================================

-- Movie table
CREATE TABLE movie (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL COMMENT 'Movie title',
    poster VARCHAR(255) COMMENT 'Poster URL',
    director VARCHAR(100) COMMENT 'Director',
    actors TEXT COMMENT 'Actors (comma separated)',
    genre VARCHAR(50) COMMENT 'Genre',
    duration INT COMMENT 'Duration in minutes',
    release_date DATE COMMENT 'Release date',
    description TEXT COMMENT 'Movie description',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT 'Average rating',
    status TINYINT DEFAULT 1 COMMENT '1:Showing 2:Coming Soon 3:Ended',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_release_date (release_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Movie table';

-- Cinema table
CREATE TABLE cinema (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT 'Cinema name',
    address VARCHAR(255) COMMENT 'Address',
    phone VARCHAR(20) COMMENT 'Phone',
    facilities TEXT COMMENT 'Facilities (JSON format)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Cinema table';

-- Hall table
CREATE TABLE hall (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cinema_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL COMMENT 'Hall name',
    type VARCHAR(20) COMMENT 'Type: IMAX/3D/2D/Dolby',
    row_count INT NOT NULL COMMENT 'Number of rows',
    col_count INT NOT NULL COMMENT 'Number of columns',
    total_seats INT NOT NULL COMMENT 'Total seats',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cinema_id) REFERENCES cinema(id) ON DELETE CASCADE,
    INDEX idx_cinema_id (cinema_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Hall table';

-- Movie schedule table
CREATE TABLE movie_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id BIGINT NOT NULL,
    hall_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL COMMENT 'Start time',
    end_time DATETIME NOT NULL COMMENT 'End time',
    price DECIMAL(10,2) NOT NULL COMMENT 'Ticket price',
    available_seats INT NOT NULL COMMENT 'Available seats',
    status TINYINT DEFAULT 1 COMMENT '1:Available 2:Full 3:Cancelled',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movie(id),
    FOREIGN KEY (hall_id) REFERENCES hall(id),
    INDEX idx_movie_id (movie_id),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Movie schedule table';

-- Seat status table (for real-time seat management)
CREATE TABLE seat_status (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    schedule_id BIGINT NOT NULL,
    seat_row INT NOT NULL COMMENT 'Row number',
    seat_col INT NOT NULL COMMENT 'Column number',
    seat_code VARCHAR(20) NOT NULL COMMENT 'Seat code (e.g., A01, B05)',
    status TINYINT DEFAULT 1 COMMENT '1:Available 2:Reserved 3:Sold',
    user_id BIGINT COMMENT 'User who reserved (for temporary lock)',
    lock_expire_time DATETIME COMMENT 'Reservation lock expire time',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (schedule_id) REFERENCES movie_schedule(id) ON DELETE CASCADE,
    UNIQUE KEY uk_schedule_seat (schedule_id, seat_code),
    INDEX idx_schedule_id (schedule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seat status table';

-- ============================================
-- 3. Order & Payment Module
-- ============================================

-- Order table
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT 'Order number',
    user_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    seats TEXT NOT NULL COMMENT 'Selected seats (JSON format)',
    ticket_count INT NOT NULL COMMENT 'Number of tickets',
    original_amount DECIMAL(10,2) NOT NULL COMMENT 'Original amount',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Discount amount',
    final_amount DECIMAL(10,2) NOT NULL COMMENT 'Final amount',
    coupon_id BIGINT COMMENT 'Used coupon ID',
    points_used INT DEFAULT 0 COMMENT 'Points used',
    points_earned INT DEFAULT 0 COMMENT 'Points earned',
    status TINYINT DEFAULT 0 COMMENT '0:Pending 1:Paid 2:Cancelled 3:Refunded',
    pay_time DATETIME COMMENT 'Payment time',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (schedule_id) REFERENCES movie_schedule(id),
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order table';

-- Payment record table
CREATE TABLE payment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL COMMENT 'Order number',
    pay_type VARCHAR(20) COMMENT 'Payment type: Alipay/WeChat',
    trade_no VARCHAR(100) COMMENT 'Third-party trade number',
    amount DECIMAL(10,2) NOT NULL COMMENT 'Payment amount',
    status TINYINT DEFAULT 0 COMMENT '0:Pending 1:Success 2:Failed',
    notify_time DATETIME COMMENT 'Payment notify time',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    INDEX idx_order_no (order_no),
    INDEX idx_trade_no (trade_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Payment record table';

-- ============================================
-- 4. Coupon Module
-- ============================================

-- Coupon template table
CREATE TABLE coupon_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT 'Coupon name',
    type TINYINT NOT NULL COMMENT '1:Money Off 2:Discount 3:Fixed Amount',
    discount_value DECIMAL(10,2) NOT NULL COMMENT 'Discount value',
    min_amount DECIMAL(10,2) COMMENT 'Minimum amount to use',
    max_discount DECIMAL(10,2) COMMENT 'Maximum discount',
    stock INT NOT NULL COMMENT 'Total stock',
    remaining_stock INT NOT NULL COMMENT 'Remaining stock',
    per_user_limit INT DEFAULT 1 COMMENT 'Limit per user',
    valid_days INT COMMENT 'Valid days after claimed',
    vip_level TINYINT DEFAULT 1 COMMENT 'Minimum VIP level required',
    status TINYINT DEFAULT 1 COMMENT '1:Enabled 0:Disabled',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Coupon template table';

-- User coupon table
CREATE TABLE user_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    status TINYINT DEFAULT 1 COMMENT '1:Unused 2:Used 3:Expired',
    order_id BIGINT COMMENT 'Order ID when used',
    use_time DATETIME COMMENT 'Usage time',
    expire_time DATETIME NOT NULL COMMENT 'Expiration time',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (template_id) REFERENCES coupon_template(id),
    INDEX idx_user_id (user_id),
    INDEX idx_template_id (template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User coupon table';

-- ============================================
-- 5. Review & Recommendation Module
-- ============================================

-- Movie review table
CREATE TABLE movie_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating TINYINT NOT NULL COMMENT 'Rating 1-5',
    content TEXT COMMENT 'Review content',
    status TINYINT DEFAULT 1 COMMENT '1:Visible 0:Hidden',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    INDEX idx_movie_id (movie_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Movie review table';

-- User behavior table (for recommendation)
CREATE TABLE user_behavior (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    behavior_type TINYINT NOT NULL COMMENT '1:View 2:Favorite 3:Purchase 4:Review',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE,
    INDEX idx_user_behavior (user_id, movie_id, behavior_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User behavior table';

-- User favorite table
CREATE TABLE user_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_movie (user_id, movie_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User favorite table';

-- ============================================
-- Initial Data
-- ============================================

-- Insert default admin user (password: admin123, BCrypt encrypted)
INSERT INTO sys_user (username, password, nickname, phone, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Administrator', '13800138000', 1);

-- Insert sample movies
INSERT INTO movie (title, poster, director, actors, genre, duration, release_date, description, rating, status) VALUES
('流浪地球2', 'https://example.com/poster1.jpg', '郭帆', '吴京,刘德华,李雪健,沙溢', '科幻/冒险', 173, '2023-01-22', '太阳即将毁灭，人类在地球表面建造出巨大的推进器，寻找新的家园。', 8.3, 1),
('满江红', 'https://example.com/poster2.jpg', '张艺谋', '沈腾,易烊千玺,张译,雷佳音', '剧情/悬疑', 159, '2023-01-22', '南宋绍兴年间，岳飞死后四年，秦桧率兵与金国会谈。', 7.9, 1),
('无名', 'https://example.com/poster3.jpg', '程耳', '梁朝伟,王一博,周迅', '剧情/动作', 128, '2023-01-22', '隐蔽战线与党的地下工作者们，用无私的牺牲换来了黎明的曙光。', 7.5, 1),
('深海', 'https://example.com/poster4.jpg', '田晓鹏', '参宿', '动画/奇幻', 112, '2023-01-22', '一位少女在神秘海底世界中追寻探索，邂逅一段独特的生命旅程。', 7.8, 1);

-- Insert sample cinemas
INSERT INTO cinema (name, address, phone, facilities) VALUES
('万达影城（CBD店）', '北京市朝阳区建国路93号万达广场', '010-12345678', '{"IMAX": true, "3D": true, "Dolby": true, "Parking": true}'),
('博纳国际影城（五棵松店）', '北京市海淀区复兴路69号', '010-87654321', '{"IMAX": true, "3D": true, "Dolby": false, "Parking": true}'),
('星美国际影城（中关村店）', '北京市海淀区中关村大街19号', '010-11112222', '{"IMAX": false, "3D": true, "Dolby": true, "Parking": false}');

-- Insert sample halls
INSERT INTO hall (cinema_id, name, type, row_count, col_count, total_seats) VALUES
(1, 'IMAX 1号厅', 'IMAX', 10, 16, 160),
(1, '3D 2号厅', '3D', 8, 14, 112),
(2, 'IMAX 1号厅', 'IMAX', 9, 15, 135),
(2, '杜比厅', 'Dolby', 7, 12, 84),
(3, '1号厅', '2D', 8, 13, 104),
(3, '2号厅', '2D', 8, 13, 104);

-- Insert sample schedules (tomorrow)
INSERT INTO movie_schedule (movie_id, hall_id, start_time, end_time, price, available_seats, status) VALUES
(1, 1, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:30:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '13:30:00'), 68.00, 160, 1),
(1, 1, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '17:00:00'), 68.00, 160, 1),
(2, 2, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '13:45:00'), 55.00, 112, 1),
(3, 3, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:30:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '17:45:00'), 60.00, 135, 1);

-- Insert sample coupon templates
INSERT INTO coupon_template (name, type, discount_value, min_amount, max_discount, stock, remaining_stock, per_user_limit, valid_days, vip_level, status) VALUES
('新用户专享券', 1, 10.00, 50.00, 10.00, 10000, 10000, 1, 30, 1, 1),
('银卡会员券', 1, 15.00, 80.00, 15.00, 5000, 5000, 2, 15, 2, 1),
('金卡会员券', 2, 0.88, 100.00, 30.00, 3000, 3000, 3, 7, 3, 1),
('钻石会员专享', 1, 30.00, 150.00, 30.00, 1000, 1000, 5, 7, 4, 1);
