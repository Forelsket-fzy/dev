-- Security 相關五張表（依據 org.fangzy.pojo 與 UserMapper 關聯查詢）
-- 資料庫：MySQL（與 application.yml 中 datasource 一致）
-- 表名、欄位採用 snake_case，對應 mybatis-plus map-underscore-to-camel-case

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 使用者表 user
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
DROP TABLE IF EXISTS `role_permission`;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `role`;
DROP TABLE IF EXISTS `permission`;

CREATE TABLE `user` (
    `id`                   INT          NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `username`             VARCHAR(64)  NOT NULL COMMENT '登入帳號',
    `password`             VARCHAR(255) NOT NULL COMMENT '密碼（BCrypt 等）',
    `real_name`            VARCHAR(100)          DEFAULT NULL COMMENT '姓名',
    `email`                VARCHAR(255)          DEFAULT NULL COMMENT '電子郵件',
    `enabled`              TINYINT      NOT NULL DEFAULT 1 COMMENT '是否啟用：1 啟用 0 停用',
    `account_non_expired`  TINYINT      NOT NULL DEFAULT 1 COMMENT '帳號是否未過期',
    `account_non_locked`   TINYINT      NOT NULL DEFAULT 1 COMMENT '帳號是否未鎖定',
    `credentials_non_expired` TINYINT   NOT NULL DEFAULT 1 COMMENT '憑證是否未過期',
    `create_time`          DATETIME              DEFAULT NULL COMMENT '建立時間',
    `update_time`          DATETIME              DEFAULT NULL COMMENT '更新時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    KEY `idx_user_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用者表';

-- ----------------------------
-- 2. 角色表 role
-- ----------------------------
CREATE TABLE `role` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `role_name`   VARCHAR(100) NOT NULL COMMENT '角色名稱',
    `role_code`   VARCHAR(100) NOT NULL COMMENT '角色代碼（作為 GrantedAuthority）',
    `create_time` DATETIME              DEFAULT NULL COMMENT '建立時間',
    `update_time` DATETIME              DEFAULT NULL COMMENT '更新時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ----------------------------
-- 3. 權限表 permission
-- ----------------------------
CREATE TABLE `permission` (
    `id`              INT          NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `permission_name` VARCHAR(100) NOT NULL COMMENT '權限名稱',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '權限代碼（作為 GrantedAuthority）',
    `create_time`     DATETIME              DEFAULT NULL COMMENT '建立時間',
    `update_time`     DATETIME              DEFAULT NULL COMMENT '更新時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='權限表';

-- ----------------------------
-- 4. 使用者-角色關聯表 user_role（UserMapper.findRolesByUserId）
-- ----------------------------
CREATE TABLE `user_role` (
    `user_id` INT NOT NULL COMMENT '使用者 id',
    `role_id` INT NOT NULL COMMENT '角色 id',
    PRIMARY KEY (`user_id`, `role_id`),
    KEY `idx_user_role_role_id` (`role_id`),
    CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用者與角色多對多';

-- ----------------------------
-- 5. 角色-權限關聯表 role_permission（UserMapper.findPermissionCodesByUserId）
-- ----------------------------
CREATE TABLE `role_permission` (
    `role_id`       INT NOT NULL COMMENT '角色 id',
    `permission_id` INT NOT NULL COMMENT '權限 id',
    PRIMARY KEY (`role_id`, `permission_id`),
    KEY `idx_role_permission_permission_id` (`permission_id`),
    CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_rp_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色與權限多對多';

SET FOREIGN_KEY_CHECKS = 1;
