-- 修复用户注册时间为空的问题
UPDATE sys_user SET create_time = '2026-03-10 10:00:00' WHERE id = 2 AND create_time IS NULL;
UPDATE sys_user SET create_time = '2026-03-10 11:30:00' WHERE id = 3 AND create_time IS NULL;
UPDATE sys_user SET create_time = '2026-03-10 14:20:00' WHERE id = 4 AND create_time IS NULL;
UPDATE sys_user SET create_time = '2026-03-10 15:45:00' WHERE id = 5 AND create_time IS NULL;
UPDATE sys_user SET create_time = '2026-03-10 16:30:00' WHERE id = 6 AND create_time IS NULL;
UPDATE sys_user SET create_time = '2026-03-10 17:00:00' WHERE id = 7 AND create_time IS NULL;
