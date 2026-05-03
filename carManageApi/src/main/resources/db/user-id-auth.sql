-- ============================================
-- UserID 鉴权系统扩展表
-- 功能：基于用户ID的特殊权限配置、黑名单管理
-- ============================================

USE `car_management_db`;

-- ============================================
-- 1. 用户特殊权限配置表
-- 用于覆盖角色权限，给特定用户设置独立权限
-- ============================================
DROP TABLE IF EXISTS `sys_user_special_permission`;
CREATE TABLE `sys_user_special_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` BIGINT NOT NULL UNIQUE COMMENT '用户 ID',
  `special_permissions` JSON COMMENT '特殊权限列表，["all"]表示所有权限，["dashboard","users"]表示指定权限',
  `forbidden_permissions` JSON COMMENT '被禁止的权限列表，优先级最高，即使角色有权限也会被禁止',
  `is_system_admin` TINYINT DEFAULT 0 COMMENT '是否系统管理员：1-是 0-否（系统管理员无视所有权限限制）',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注说明',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_special_perm_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户特殊权限配置表';

-- ============================================
-- 2. 用户黑名单表
-- 用于禁止特定用户登录系统
-- ============================================
DROP TABLE IF EXISTS `sys_user_blacklist`;
CREATE TABLE `sys_user_blacklist` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` BIGINT NOT NULL UNIQUE COMMENT '用户 ID',
  `reason` VARCHAR(500) DEFAULT NULL COMMENT '禁用原因',
  `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  `operate_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `expiry_time` DATETIME DEFAULT NULL COMMENT '过期时间（NULL表示永久）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-已解除 1-生效中',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_blacklist_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户黑名单表';

-- ============================================
-- 3. 插入测试数据
-- ============================================

-- 用户ID=1 设置为系统管理员（拥有所有权限）
INSERT INTO `sys_user_special_permission` (`user_id`, `special_permissions`, `forbidden_permissions`, `is_system_admin`, `remark`, `status`) VALUES
(1, '["all"]', '[]', 1, '默认系统管理员账号，拥有最高权限', 1);

-- 用户ID=2（如果存在）的特殊配置示例
-- INSERT INTO `sys_user_special_permission` (`user_id`, `special_permissions`, `forbidden_permissions`, `is_system_admin`, `remark`, `status`) VALUES
-- (2, '["dashboard","users","cars"]', '["roles","settings"]', 0, '只能访问首页、用户、车辆，禁止访问角色管理和系统设置', 1);

-- 黑名单测试用户（如果存在ID为999的用户）
-- INSERT INTO `sys_user_blacklist` (`user_id`, `reason`, `operator`, `status`) VALUES
-- (999, '测试黑名单功能', '系统管理员', 1);

-- ============================================
-- 4. 验证数据
-- ============================================
-- 查询用户特殊权限配置
-- SELECT u.username, sp.* FROM sys_user u
-- LEFT JOIN sys_user_special_permission sp ON u.user_id = sp.user_id
-- WHERE u.user_id = 1;

-- 查询黑名单用户
-- SELECT u.username, bl.* FROM sys_user u
-- JOIN sys_user_blacklist bl ON u.user_id = bl.user_id
-- WHERE bl.status = 1;
