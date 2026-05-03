-- ============================================
-- 调度申请和保养记录表
-- ============================================

USE cart1234;

-- 1. 调度申请表
DROP TABLE IF EXISTS `sys_dispatch_apply`;
CREATE TABLE `sys_dispatch_apply` (
  `apply_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `apply_user_id` BIGINT NOT NULL COMMENT '申请人ID',
  `apply_username` VARCHAR(50) DEFAULT NULL COMMENT '申请人姓名',
  `car_id` BIGINT DEFAULT NULL COMMENT '车辆ID',
  `car_name` VARCHAR(100) DEFAULT NULL COMMENT '车辆名称',
  `start_time` DATETIME DEFAULT NULL COMMENT '出车时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '预计返回时间',
  `location` VARCHAR(200) DEFAULT NULL COMMENT '用车地点',
  `reason` VARCHAR(500) DEFAULT NULL COMMENT '用车缘由',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待审批, APPROVED-已批准, REJECTED-已拒绝',
  `approver_id` BIGINT DEFAULT NULL COMMENT '审批人ID',
  `approver_name` VARCHAR(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_time` DATETIME DEFAULT NULL COMMENT '审批时间',
  `approve_remark` VARCHAR(500) DEFAULT NULL COMMENT '审批语',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`apply_id`),
  KEY `idx_apply_user` (`apply_user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='调度申请表';

-- 2. 保养记录表
DROP TABLE IF EXISTS `sys_maintenance_apply`;
CREATE TABLE `sys_maintenance_apply` (
  `apply_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `apply_user_id` BIGINT NOT NULL COMMENT '提交人ID',
  `apply_username` VARCHAR(50) DEFAULT NULL COMMENT '提交人姓名',
  `car_id` BIGINT DEFAULT NULL COMMENT '车辆ID',
  `car_name` VARCHAR(100) DEFAULT NULL COMMENT '车辆名称',
  `maintenance_type` VARCHAR(50) DEFAULT NULL COMMENT '保养类型',
  `maintenance_date` DATETIME DEFAULT NULL COMMENT '保养日期',
  `mileage` INT DEFAULT NULL COMMENT '公里数',
  `cost` DECIMAL(10,2) DEFAULT NULL COMMENT '费用',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `garage` VARCHAR(100) DEFAULT NULL COMMENT '修理厂',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`apply_id`),
  KEY `idx_apply_user` (`apply_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='保养记录表';
