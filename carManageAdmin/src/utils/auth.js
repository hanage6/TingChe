import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

/**
 * UserID 鉴权工具类
 * 提供基于用户ID的权限验证、操作授权等功能
 */
export class AuthGuard {
  constructor() {
    this.userStore = null
  }

  // 初始化（在组件中使用时需要先调用）
  init() {
    if (!this.userStore) {
      this.userStore = useUserStore()
    }
    return this
  }

  /**
   * 验证用户身份是否有效
   * @returns {boolean} 是否通过验证
   */
  validateIdentity() {
    this.init()
    const validation = this.userStore.validateUserId()
    if (!validation.valid) {
      ElMessage.error(validation.message)
      return false
    }
    return true
  }

  /**
   * 验证操作权限（用于敏感操作前）
   * @param {string} operation 操作名称
   * @param {string} requiredPermission 需要的权限
   * @returns {Promise<boolean>} 是否通过验证
   */
  async authorizeOperation(operation, requiredPermission) {
    this.init()

    if (!this.validateIdentity()) {
      return false
    }

    // 检查是否有该权限
    if (!this.userStore.hasPermission(requiredPermission)) {
      ElMessage.error(`您没有权限执行"${operation}"操作`)
      return false
    }

    return true
  }

  /**
   * 敏感操作二次确认
   * @param {string} message 确认消息
   * @returns {Promise<boolean>} 用户是否确认
   */
  async confirmSensitiveOperation(message = '该操作需要二次确认，是否继续？') {
    try {
      await ElMessageBox.confirm(message, '安全验证', {
        confirmButtonText: '确认执行',
        cancelButtonText: '取消',
        type: 'warning'
      })
      return true
    } catch {
      return false
    }
  }

  /**
   * 验证是否是本人操作
   * @param {number|string} targetUserId 目标用户ID
   * @returns {boolean} 是否是本人
   */
  isSelfOperation(targetUserId) {
    this.init()
    return String(this.userStore.userId) === String(targetUserId)
  }

  /**
   * 检查是否允许编辑用户（只能编辑自己或权限范围内）
   * @param {number|string} targetUserId 目标用户ID
   * @returns {boolean} 是否允许编辑
   */
  canEditUser(targetUserId) {
    this.init()

    // 超级管理员可以编辑任何人
    if (this.userStore.isSuperAdmin) {
      return true
    }

    // 普通管理员只能编辑自己
    if (this.userStore.isAdmin) {
      return this.isSelfOperation(targetUserId)
    }

    // 其他角色不能编辑用户
    return false
  }

  /**
   * 检查是否允许删除用户
   * @param {number|string} targetUserId 目标用户ID
   * @returns {boolean} 是否允许删除
   */
  canDeleteUser(targetUserId) {
    this.init()

    // 只有超级管理员可以删除用户
    if (this.userStore.isSuperAdmin) {
      // 不能删除自己
      return !this.isSelfOperation(targetUserId)
    }

    return false
  }

  /**
   * 获取当前用户的可操作范围
   * @returns {object} 权限范围
   */
  getOperationScope() {
    this.init()

    return {
      userId: this.userStore.userId,
      isSystemAdmin: this.userStore.isSystemAdminByUserId,
      isSuperAdmin: this.userStore.isSuperAdmin,
      isAdmin: this.userStore.isAdmin,
      permissions: this.userStore.userPermissions,
      canManageAllUsers: this.userStore.isSuperAdmin || this.userStore.isSystemAdminByUserId,
      canManageOwnData: true
    }
  }

  /**
   * 记录敏感操作日志
   * @param {string} operation 操作名称
   * @param {object} details 操作详情
   */
  logSensitiveOperation(operation, details = {}) {
    this.init()
    const logData = {
      userId: this.userStore.userId,
      username: this.userStore.userInfo?.username,
      operation,
      timestamp: new Date().toISOString(),
      ...details
    }
    console.log('[敏感操作审计]', JSON.stringify(logData, null, 2))
    // 实际项目中可以发送到后端接口
  }
}

// 导出单例实例
export const authGuard = new AuthGuard()

// 便捷方法
export const useAuthGuard = () => {
  return authGuard.init()
}

// 全局鉴权检查函数
export const checkAuth = (permission) => {
  const userStore = useUserStore()
  return userStore.hasPermission(permission)
}

// 检查用户ID有效性
export const checkUserIdValid = () => {
  const userStore = useUserStore()
  return userStore.validateUserId().valid
}
