-- Security 五張表測試／初始資料
-- 請在已執行 security_tables.sql 之後再執行本檔
-- 預設密碼均為：123456（BCrypt，與 BCryptPasswordEncoder 相容）

SET NAMES utf8mb4;

-- 先清空資料（保留表結構）；若不想清空可刪除以下 TRUNCATE 區塊
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `role_permission`;
TRUNCATE TABLE `user_role`;
TRUNCATE TABLE `user`;
TRUNCATE TABLE `role`;
TRUNCATE TABLE `permission`;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 角色
-- ----------------------------
INSERT INTO `role` (`id`, `role_name`, `role_code`, `create_time`, `update_time`) VALUES
(1, '系統管理員', 'ROLE_ADMIN',   NOW(), NOW()),
(2, '教師',       'ROLE_TEACHER', NOW(), NOW()),
(3, '家長',       'ROLE_PARENT',  NOW(), NOW());

-- ----------------------------
-- 權限
-- ----------------------------
INSERT INTO `permission` (`id`, `permission_name`, `permission_code`, `create_time`, `update_time`) VALUES
(1, '使用者管理',     'user:manage',      NOW(), NOW()),
(2, '幼生資料檢視', 'child:view',       NOW(), NOW()),
(3, '幼生資料維護', 'child:edit',       NOW(), NOW()),
(4, '出勤檢視',     'attendance:view',  NOW(), NOW());

-- ----------------------------
-- 使用者（password 為 123456 的 BCrypt）
-- ----------------------------
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `email`, `enabled`, `account_non_expired`, `account_non_locked`, `credentials_non_expired`, `create_time`, `update_time`) VALUES
(1, 'admin',
 '$2b$12$Dds4v6lEmyvfr6j2/NyqCu8l6ot7ISwhamGSaTw/ede/.SnheGLvm',
 '管理員', 'admin@example.com', 1, 1, 1, 1, NOW(), NOW()),
(2, 'teacher1',
 '$2b$12$Dds4v6lEmyvfr6j2/NyqCu8l6ot7ISwhamGSaTw/ede/.SnheGLvm',
 '王老師', 'teacher1@example.com', 1, 1, 1, 1, NOW(), NOW()),
(3, 'parent1',
 '$2b$12$Dds4v6lEmyvfr6j2/NyqCu8l6ot7ISwhamGSaTw/ede/.SnheGLvm',
 '張家長', 'parent1@example.com', 1, 1, 1, 1, NOW(), NOW());

-- 還原自增（與上面手動 id 一致，避免之後插入衝突）
ALTER TABLE `user` AUTO_INCREMENT = 4;
ALTER TABLE `role` AUTO_INCREMENT = 4;
ALTER TABLE `permission` AUTO_INCREMENT = 5;

-- ----------------------------
-- 使用者 — 角色
-- ----------------------------
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3);

-- ----------------------------
-- 角色 — 權限（ADMIN 擁有全部；教師：檢視/編輯幼生、出勤；家長：僅檢視幼生）
-- ----------------------------
INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES
-- ROLE_ADMIN
(1, 1), (1, 2), (1, 3), (1, 4),
-- ROLE_TEACHER
(2, 2), (2, 3), (2, 4),
-- ROLE_PARENT
(3, 2);
