import request from '@/utils/request'

// 角色权限配置
const ROLE_PERMISSIONS = {
  '超级管理员': {
    permissions: ['dashboard', 'users', 'cars', 'maintenance', 'dispatch', 'roles', 'profile', 'settings', 'api', 'ai'],
    description: '拥有系统所有权限'
  },
  '管理员': {
    permissions: ['dashboard', 'users', 'cars', 'maintenance', 'dispatch', 'roles', 'profile', 'settings', 'ai'],
    description: '拥有系统所有管理权限'
  },
  '调度员': {
    permissions: ['dashboard', 'cars', 'maintenance', 'dispatch', 'profile', 'ai'],
    description: '可管理车辆调度和查看车辆信息'
  },
  '车辆管理员': {
    permissions: ['dashboard', 'cars', 'maintenance', 'profile', 'ai'],
    description: '可管理车辆信息和保养记录'
  }
}

// 登录
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 获取用户列表
export function getUserList() {
  return request({
    url: '/users',
    method: 'get'
  })
}

// 创建用户
export function createUser(data) {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

// 获取车辆列表
export function getCarList() {
  return request({
    url: '/cars',
    method: 'get'
  })
}

// 创建车辆
export function createCar(data) {
  return request({
    url: '/cars',
    method: 'post',
    data
  })
}

// 更新车辆
export function updateCar(id, data) {
  return request({
    url: `/cars/${id}`,
    method: 'put',
    data
  })
}

// 删除车辆
export function deleteCar(id) {
  return request({
    url: `/cars/${id}`,
    method: 'delete'
  })
}

// 获取保养记录列表
export function getMaintenanceList() {
  return request({
    url: '/maintenances',
    method: 'get'
  })
}

// 创建保养记录
export function createMaintenance(data) {
  return request({
    url: '/maintenances',
    method: 'post',
    data
  })
}

// 更新保养记录
export function updateMaintenance(id, data) {
  return request({
    url: `/maintenances/${id}`,
    method: 'put',
    data
  })
}

// 删除保养记录
export function deleteMaintenance(id) {
  return request({
    url: `/maintenances/${id}`,
    method: 'delete'
  })
}

// 获取调度记录列表
export function getDispatchList() {
  return request({
    url: '/dispatches',
    method: 'get'
  })
}

// 创建调度记录
export function createDispatch(data) {
  return request({
    url: '/dispatches',
    method: 'post',
    data
  })
}

// 更新调度记录
export function updateDispatch(id, data) {
  return request({
    url: `/dispatches/${id}`,
    method: 'put',
    data
  })
}

// 删除调度记录
export function deleteDispatch(id) {
  return request({
    url: `/dispatches/${id}`,
    method: 'delete'
  })
}

// 获取角色列表
export function getRoleList() {
  return request({
    url: '/roles',
    method: 'get'
  })
}

// 创建角色
export function createRole(data) {
  return request({
    url: '/roles',
    method: 'post',
    data
  })
}

// 更新角色
export function updateRole(id, data) {
  return request({
    url: `/roles/${id}`,
    method: 'put',
    data
  })
}

// 删除角色
export function deleteRole(id) {
  return request({
    url: `/roles/${id}`,
    method: 'delete'
  })
}

// ============================================
// AI 智能助手相关 API
// ============================================

/**
 * 获取调度审批AI建议
 */
export function getDispatchAdvice(applyId) {
  return request({
    url: `/ai/dispatch-advice/${applyId}`,
    method: 'get'
  })
}

/**
 * 获取首页仪表盘AI洞察
 */
export function getDashboardInsight() {
  return request({
    url: '/ai/dashboard-insight',
    method: 'get'
  })
}

/**
 * AI聊天对话
 */
export function aiChat(message, context = '') {
  return request({
    url: '/ai/chat',
    method: 'post',
    data: { message, context }
  })
}

// ============================================
// UserID 鉴权相关 API
// ============================================

/**
 * 检查用户是否有指定权限
 */
export function checkPermission(userId, permission, rolePermissions = []) {
  return request({
    url: '/auth/userid/check-permission',
    method: 'post',
    data: { userId, permission, rolePermissions }
  })
}

/**
 * 获取用户完整鉴权信息
 */
export function getUserAuthInfo(userId) {
  return request({
    url: `/auth/userid/info/${userId}`,
    method: 'get'
  })
}

/**
 * 批量检查多个权限
 */
export function checkPermissions(userId, permissions, rolePermissions = []) {
  return request({
    url: '/auth/userid/check-permissions',
    method: 'post',
    data: { userId, permissions, rolePermissions }
  })
}

/**
 * 获取用户最终权限列表
 */
export function getUserPermissions(userId, rolePermissions = []) {
  return request({
    url: `/auth/userid/permissions/${userId}`,
    method: 'get',
    params: { rolePermissions }
  })
}
