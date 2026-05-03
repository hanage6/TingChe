-- ============================================
-- 车辆管理系统 - 完整数据库初始化脚本
-- 数据库版本：MySQL 5.7+
-- 字符集：utf8mb4
-- ============================================

-- 如果数据库不存在则创建
CREATE DATABASE IF NOT EXISTS `car_management_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `car_management_db`;

-- ============================================
-- 1. 角色表
-- ============================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色 ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ============================================
-- 2. 用户表
-- ============================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码 (加密)',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role_id` BIGINT DEFAULT NULL COMMENT '角色 ID',
  `avatar` VARCHAR(200) DEFAULT NULL COMMENT '头像 URL',
  `gender` TINYINT DEFAULT 1 COMMENT '性别：0-女，1-男',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 3. 车辆信息表
-- ============================================
DROP TABLE IF EXISTS `car_info`;
CREATE TABLE `car_info` (
  `car_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '车辆 ID',
  `car_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
  `car_type` VARCHAR(50) DEFAULT NULL COMMENT '车辆类型',
  `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
  `model` VARCHAR(50) DEFAULT NULL COMMENT '型号',
  `purchase_date` DATE DEFAULT NULL COMMENT '购买日期',
  `engine_number` VARCHAR(50) DEFAULT NULL COMMENT '发动机号',
  `vin` VARCHAR(50) DEFAULT NULL COMMENT '车架号',
  `color` VARCHAR(20) DEFAULT NULL COMMENT '颜色',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-停用，1-可用，2-维修中，3-已借出',
  `mileage` DECIMAL(10,2) DEFAULT 0 COMMENT '行驶里程 (公里)',
  `fuel_type` VARCHAR(20) DEFAULT NULL COMMENT '燃油类型',
  `transmission` VARCHAR(20) DEFAULT NULL COMMENT '变速箱',
  `seats` INT DEFAULT NULL COMMENT '座位数',
  `insurance_company` VARCHAR(100) DEFAULT NULL COMMENT '保险公司',
  `insurance_expiry_date` DATE DEFAULT NULL COMMENT '保险到期日',
  `annual_inspection_date` DATE DEFAULT NULL COMMENT '年检日期',
  `maintenance_cycle` INT DEFAULT 5000 COMMENT '保养周期 (公里)',
  `purchase_price` DECIMAL(12,2) DEFAULT NULL COMMENT '购买价格',
  `license_date` DATE DEFAULT NULL COMMENT '上牌日期',
  `vehicle_owner` VARCHAR(50) DEFAULT NULL COMMENT '车主',
  `id_card` VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '地址',
  `emergency_contact` VARCHAR(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` VARCHAR(20) DEFAULT NULL COMMENT '紧急电话',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`car_id`),
  UNIQUE KEY `uk_car_number` (`car_number`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆信息表';

-- ============================================
-- 4. 维修保养记录表
-- ============================================
DROP TABLE IF EXISTS `car_maintenance`;
CREATE TABLE `car_maintenance` (
  `maintenance_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '保养 ID',
  `car_id` BIGINT NOT NULL COMMENT '车辆 ID',
  `maintenance_type` VARCHAR(50) DEFAULT NULL COMMENT '保养类型',
  `maintenance_content` TEXT COMMENT '保养内容',
  `cost` DECIMAL(10,2) DEFAULT 0 COMMENT '费用',
  `maintenance_date` DATE DEFAULT NULL COMMENT '保养日期',
  `mileage` DECIMAL(10,2) DEFAULT NULL COMMENT '保养时里程',
  `maintenance_provider` VARCHAR(100) DEFAULT NULL COMMENT '保养服务商',
  `next_maintenance_date` DATE DEFAULT NULL COMMENT '下次保养日期',
  `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`maintenance_id`),
  KEY `idx_car_id` (`car_id`),
  KEY `idx_maintenance_date` (`maintenance_date`),
  CONSTRAINT `fk_maintenance_car` FOREIGN KEY (`car_id`) REFERENCES `car_info` (`car_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='维修保养记录表';

-- ============================================
-- 5. 车辆调度表
-- ============================================
DROP TABLE IF EXISTS `car_dispatch`;
CREATE TABLE `car_dispatch` (
  `dispatch_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '调度 ID',
  `car_id` BIGINT NOT NULL COMMENT '车辆 ID',
  `applicant_name` VARCHAR(50) DEFAULT NULL COMMENT '申请人姓名',
  `applicant_department` VARCHAR(50) DEFAULT NULL COMMENT '申请部门',
  `purpose` VARCHAR(200) DEFAULT NULL COMMENT '用车事由',
  `departure_time` DATETIME DEFAULT NULL COMMENT '出发时间',
  `return_time` DATETIME DEFAULT NULL COMMENT '返回时间',
  `destination` VARCHAR(200) DEFAULT NULL COMMENT '目的地',
  `passengers` INT DEFAULT NULL COMMENT '乘车人数',
  `driver` VARCHAR(50) DEFAULT NULL COMMENT '驾驶员',
  `distance` DECIMAL(10,2) DEFAULT NULL COMMENT '行驶距离 (公里)',
  `cost` DECIMAL(10,2) DEFAULT 0 COMMENT '费用',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-待审批，1-已通过，2-已拒绝，3-已完成',
  `approval_by` VARCHAR(50) DEFAULT NULL COMMENT '审批人',
  `approval_time` DATETIME DEFAULT NULL COMMENT '审批时间',
  `dispatcher` VARCHAR(50) DEFAULT NULL COMMENT '调度员',
  `dispatch_time` DATETIME DEFAULT NULL COMMENT '调度时间',
  `actual_return_time` DATETIME DEFAULT NULL COMMENT '实际返回时间',
  `odometer_start` DECIMAL(10,2) DEFAULT NULL COMMENT '起始里程',
  `odometer_end` DECIMAL(10,2) DEFAULT NULL COMMENT '结束里程',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`dispatch_id`),
  KEY `idx_car_id` (`car_id`),
  KEY `idx_status` (`status`),
  KEY `idx_departure_time` (`departure_time`),
  CONSTRAINT `fk_dispatch_car` FOREIGN KEY (`car_id`) REFERENCES `car_info` (`car_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆调度表';

-- ============================================
-- 6. 系统配置表
-- ============================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `config_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置 ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` VARCHAR(500) DEFAULT NULL COMMENT '配置值',
  `config_type` VARCHAR(50) DEFAULT NULL COMMENT '配置类型',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ============================================
-- 7. 操作日志表
-- ============================================
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `operation_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '操作 ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户 ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
  `operation_module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
  `operation_type` VARCHAR(50) DEFAULT NULL COMMENT '操作类型',
  `operation_method` VARCHAR(200) DEFAULT NULL COMMENT '操作方法',
  `request_params` TEXT COMMENT '请求参数',
  `response_data` TEXT COMMENT '响应数据',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP 地址',
  `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
  `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
  `execution_time` BIGINT DEFAULT NULL COMMENT '执行时间 (ms)',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-失败，1-成功',
  `error_message` VARCHAR(1000) DEFAULT NULL COMMENT '错误信息',
  `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`operation_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation_module` (`operation_module`),
  KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================
-- 8. 公告通知表
-- ============================================
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice` (
  `notice_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告 ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `notice_type` VARCHAR(50) DEFAULT NULL COMMENT '公告类型',
  `priority` TINYINT DEFAULT 1 COMMENT '优先级：1-普通，2-重要，3-紧急',
  `publisher` VARCHAR(50) DEFAULT NULL COMMENT '发布人',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `expiry_time` DATETIME DEFAULT NULL COMMENT '过期时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-发布，2-撤回',
  `view_count` INT DEFAULT 0 COMMENT '查看次数',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`notice_id`),
  KEY `idx_notice_type` (`notice_type`),
  KEY `idx_publish_time` (`publish_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告通知表';

-- ============================================
-- 数据初始化完成
-- ============================================
