-- 添加管理员角色字段
USE movie_ticket_system;

-- 1. 在sys_user表添加role字段
ALTER TABLE sys_user ADD COLUMN role VARCHAR(20) DEFAULT 'USER' COMMENT '角色：USER-普通用户，ADMIN-管理员' AFTER status;

-- 2. 为现有用户设置角色
-- admin用户设置为ADMIN
UPDATE sys_user SET role = 'ADMIN' WHERE username = 'admin';

-- 其他用户设置为USER
UPDATE sys_user SET role = 'USER' WHERE role IS NULL;

-- 3. 添加索引
CREATE INDEX idx_role ON sys_user(role);
