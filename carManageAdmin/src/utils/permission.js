import { useUserStore } from '@/stores/user'

/**
 * 权限判断工具类
 */

/**
 * 判断是否有指定权限
 * @param {string} permission 权限标识
 * @returns {boolean}
 */
export function hasPermission(permission) {
  const userStore = useUserStore()
  return userStore.hasPermission(permission)
}

/**
 * 判断是否有任意一个权限
 * @param {Array} permissions 权限列表
 * @returns {boolean}
 */
export function hasAnyPermission(permissions) {
  const userStore = useUserStore()
  return permissions.some(p => userStore.hasPermission(p))
}

/**
 * 判断是否有所有权限
 * @param {Array} permissions 权限列表
 * @returns {boolean}
 */
export function hasAllPermissions(permissions) {
  const userStore = useUserStore()
  return permissions.every(p => userStore.hasPermission(p))
}

/**
 * 判断是否是管理员（包含超级管理员）
 * @returns {boolean}
 */
export function isAdmin() {
  const userStore = useUserStore()
  return userStore.isAdmin
}

/**
 * 判断是否是超级管理员
 * @returns {boolean}
 */
export function isSuperAdmin() {
  const userStore = useUserStore()
  return userStore.isSuperAdmin
}

/**
 * 判断是否是调度员
 * @returns {boolean}
 */
export function isDispatcher() {
  const userStore = useUserStore()
  return userStore.isDispatcher
}

/**
 * 判断是否是车辆管理员
 * @returns {boolean}
 */
export function isCarAdmin() {
  const userStore = useUserStore()
  return userStore.isCarAdmin
}

/**
 * 权限指令 - 在Vue模板中使用
 * 使用方式：v-permission="'users'"
 */
export const permissionDirective = {
  mounted(el, binding) {
    const permission = binding.value
    if (!hasPermission(permission)) {
      el.parentNode?.removeChild(el)
    }
  }
}

export default {
  hasPermission,
  hasAnyPermission,
  hasAllPermissions,
  isAdmin,
  isSuperAdmin,
  isDispatcher,
  isCarAdmin
}
