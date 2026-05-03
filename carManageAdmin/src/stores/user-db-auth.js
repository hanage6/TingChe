/**
 * 数据库版本 UserID 鉴权 Store
 * 与后端Java API对接，使用真实数据库进行权限管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { checkPermission, getUserAuthInfo, getUserPermissions } from '@/api'

export const useDbAuthStore = defineStore('dbAuth', () => {
  // ====== 状态 ======
  const isSystemAdmin = ref(false)
  const isBlacklisted = ref(false)
  const blacklistReason = ref('')
  const specialPermissions = ref([])
  const forbiddenPermissions = ref([])
  const finalPermissions = ref([])
  const authInfoLoaded = ref(false)

  // ====== 计算属性 ======
  /** 是否有特殊权限配置 */
  const hasSpecialPermission = computed(() => specialPermissions.value.length > 0)

  /** 权限检查（带缓存） */
  const hasPermission = computed(() => (permission) => {
    // 系统管理员直接通过
    if (isSystemAdmin.value) return true
    // 检查是否被禁止
    if (forbiddenPermissions.value.includes(permission)) return false
    // 检查权限列表
    return finalPermissions.value.includes(permission)
  })

  // ====== 方法 ======

  /**
   * 加载用户鉴权信息
   * 登录成功后调用
   */
  const loadAuthInfo = async (userId, rolePermissions = []) => {
    try {
      const res = await getUserAuthInfo(userId)
      const data = res.data

      isSystemAdmin.value = data.isSystemAdmin || false
      isBlacklisted.value = data.isBlacklisted || false
      blacklistReason.value = data.blacklistReason || ''
      specialPermissions.value = data.specialPermissions || []
      forbiddenPermissions.value = data.forbiddenPermissions || []

      // 获取最终权限列表
      const permRes = await getUserPermissions(userId, rolePermissions)
      finalPermissions.value = permRes.data || []

      authInfoLoaded.value = true
      console.log('[DB Auth] 鉴权信息加载完成', {
        isSystemAdmin: isSystemAdmin.value,
        finalPermissions: finalPermissions.value
      })

      return { success: true, isBlacklisted: isBlacklisted.value }
    } catch (error) {
      console.error('[DB Auth] 加载鉴权信息失败:', error)
      return { success: false, error }
    }
  }

  /**
   * 检查单个权限
   */
  const checkSinglePermission = async (userId, permission, rolePermissions = []) => {
    try {
      const res = await checkPermission(userId, permission, rolePermissions)
      return res.data
    } catch (error) {
      console.error('[DB Auth] 权限检查失败:', error)
      return false
    }
  }

  /**
   * 检查是否可以编辑用户
   * 系统管理员可以编辑任何人，普通用户只能编辑自己
   */
  const canEditUser = (targetUserId, currentUserId) => {
    // 系统管理员可以编辑任何人
    if (isSystemAdmin.value) return true
    // 普通用户只能编辑自己
    return String(targetUserId) === String(currentUserId)
  }

  /**
   * 检查是否可以删除用户
   * 只有系统管理员可以删除用户，且不能删除自己
   */
  const canDeleteUser = (targetUserId, currentUserId) => {
    // 只有系统管理员可以删除
    if (!isSystemAdmin.value) return false
    // 不能删除自己
    return String(targetUserId) !== String(currentUserId)
  }

  /**
   * 清除鉴权信息（退出登录时调用）
   */
  const clearAuth = () => {
    isSystemAdmin.value = false
    isBlacklisted.value = false
    blacklistReason.value = ''
    specialPermissions.value = []
    forbiddenPermissions.value = []
    finalPermissions.value = []
    authInfoLoaded.value = false
  }

  return {
    // 状态
    isSystemAdmin,
    isBlacklisted,
    blacklistReason,
    specialPermissions,
    forbiddenPermissions,
    finalPermissions,
    authInfoLoaded,
    // 计算属性
    hasSpecialPermission,
    hasPermission,
    // 方法
    loadAuthInfo,
    checkSinglePermission,
    canEditUser,
    canDeleteUser,
    clearAuth
  }
})
