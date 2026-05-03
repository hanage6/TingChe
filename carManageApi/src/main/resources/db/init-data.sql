-- ============================================
-- 车辆管理系统 - 初始化数据
-- ============================================

-- 1. 插入角色数据
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_code`, `description`, `status`) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有系统所有权限', 1),
(2, '系统管理员', 'SYSTEM_ADMIN', '负责系统管理和维护', 1),
(3, '车辆管理员', 'CAR_ADMIN', '负责车辆信息管理', 1),
(4, '调度员', 'DISPATCHER', '负责车辆调度管理', 1),
(5, '普通用户', 'NORMAL_USER', '普通用户角色', 1);

-- 2. 插入默认管理员账号 (密码：123456)
-- BCrypt加密后的密码：$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iA6hM5qMVmLZN9XqHdC5KZvPzGxW
INSERT INTO `sys_user` (`user_id`, `username`, `password`, `nickname`, `email`, `phone`, `role_id`, `avatar`, `gender`, `birthday`, `address`, `remark`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iA6hM5qMVmLZN9XqHdC5KZvPzGxW', '超级管理员', 'admin@example.com', '13800138000', 1, '', 1, NULL, '', '系统默认管理员账号', 1);

-- 3. 插入测试车辆数据
INSERT INTO `car_info` (`car_id`, `car_number`, `car_type`, `brand`, `model`, `purchase_date`, `engine_number`, `vin`, `color`, `status`, `mileage`, `fuel_type`, `transmission`, `seats`, `insurance_company`, `insurance_expiry_date`, `annual_inspection_date`, `maintenance_cycle`, `purchase_price`, `license_date`, `vehicle_owner`, `id_card`, `phone`, `address`, `emergency_contact`, `emergency_phone`, `remark`) VALUES
(1, '京 A·88888', '轿车', '奥迪', 'A6L', '2023-01-15', 'EA888-001', 'LFPHFADC9N1000001', '黑色', 1, 15000.5, '汽油', '自动', 5, '中国平安保险', '2024-12-31', '2024-06-30', 5000, 450000.00, '2023-01-20', '张三', '110101199001011234', '13800138001', '北京市朝阳区', '李四', '13900139001', '公司用车'),
(2, '京 A·66666', 'SUV', '宝马', 'X5', '2023-03-20', 'B48-002', 'WBASP4C59N0000002', '白色', 1, 8000.0, '汽油', '自动', 7, '中国人民保险', '2024-12-31', '2024-06-30', 5000, 650000.00, '2023-03-25', '李四', '110101199002022345', '13800138002', '北京市海淀区', '王五', '13900139002', '商务接待用车'),
(3, '京 A·99999', 'MPV', '别克', 'GL8', '2022-11-10', 'LTG-003', 'LSGUL83L9NL000003', '灰色', 2, 25000.3, '汽油', '自动', 7, '太平洋保险', '2024-12-31', '2024-06-30', 5000, 350000.00, '2022-11-15', '王五', '110101199003033456', '13800138003', '北京市东城区', '赵六', '13900139003', '正在维修');

-- 4. 插入测试保养记录
INSERT INTO `car_maintenance` (`maintenance_id`, `car_id`, `maintenance_type`, `maintenance_content`, `cost`, `maintenance_date`, `mileage`, `maintenance_provider`, `next_maintenance_date`, `operator`, `remark`, `create_time`, `update_time`) VALUES
(1, 1, '定期保养', '更换机油、机滤、空滤', 800.00, '2024-01-15', 15000, '4S 店', '2024-07-15', '技师 A', '正常保养', NOW(), NOW()),
(2, 2, '定期保养', '更换机油、机滤', 1200.00, '2024-02-20', 8000, '4S 店', '2024-08-20', '技师 B', '正常保养', NOW(), NOW()),
(3, 1, '维修', '更换刹车片', 1500.00, '2024-03-10', 18000, '修理厂', '2024-09-10', '技师 C', '前刹车片磨损严重', NOW(), NOW());

-- 5. 插入测试调度记录
INSERT INTO `car_dispatch` (`dispatch_id`, `car_id`, `applicant_name`, `applicant_department`, `purpose`, `departure_time`, `return_time`, `destination`, `passengers`, `driver`, `distance`, `cost`, `status`, `approval_by`, `approval_time`, `dispatcher`, `dispatch_time`, `actual_return_time`, `odometer_start`, `odometer_end`, `remark`, `create_time`, `update_time`) VALUES
(1, 1, '张三', '销售部', '客户拜访', '2024-03-25 09:00:00', '2024-03-25 17:00:00', '天津', 3, '司机 A', 150.0, 500.00, 3, '李四', '2024-03-24 15:00:00', '王五', '2024-03-24 16:00:00', '2024-03-25 17:30:00', 15000, 15150, '已完成', NOW(), NOW()),
(2, 2, '李四', '行政部', '会议接待', '2024-03-26 14:00:00', '2024-03-26 18:00:00', '首都机场', 2, '司机 B', 60.0, 200.00, 1, '王五', '2024-03-25 10:00:00', '赵六', '2024-03-25 11:00:00', NULL, 8000, NULL, '已通过待出车', NOW(), NOW());
