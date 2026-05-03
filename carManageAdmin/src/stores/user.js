import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// 角色类型定义
const ROLES = {
  SUPER_ADMIN: '超级管理员',
  ADMIN: '管理员',
  DISPATCHER: '调度员',
  CAR_ADMIN: '车辆管理员',
  USER: '普通用户'
}

// 角色对应的权限路由
const ROLE_PERMISSIONS = {
  [ROLES.SUPER_ADMIN]: ['dashboard', 'users', 'cars', 'maintenance', 'dispatch', 'roles', 'profile', 'settings'],
  [ROLES.ADMIN]: ['dashboard', 'users', 'cars', 'maintenance', 'dispatch', 'roles', 'profile', 'settings'],
  [ROLES.DISPATCHER]: ['dashboard', 'dispatch', 'profile'],
  [ROLES.CAR_ADMIN]: ['dashboard', 'cars', 'maintenance', 'profile'],
  [ROLES.USER]: ['dashboard', 'dispatch-apply', 'maintenance-apply', 'profile']
}

// 路由名称映射
const ROUTE_NAMES = {
  dashboard: '首页概览',
  users: '用户管理',
  cars: '车辆管理',
  maintenance: '保养管理',
  dispatch: '调度管理',
  'dispatch-apply': '调度申请',
  'maintenance-apply': '保养记录',
  roles: '角色管理',
  profile: '个人中心',
  settings: '系统设置'
}

// ==================== UserID 鉴权配置 ====================
// 特殊用户ID权限配置（可覆盖角色权限）
const USER_ID_PERMISSIONS = {
  // 示例: 特定用户ID拥有超级权限
  1: {
    specialPermissions: ['all'], // 'all' 表示拥有所有权限
    forbiddenPermissions: [],    // 被禁止的权限
    isSystemAdmin: true           // 是否系统管理员
  },
  // 可以添加更多特殊用户
  2: {
    specialPermissions: ['dashboard', 'users', 'cars'],
    forbiddenPermissions: ['roles'],
    isSystemAdmin: false
  }
}

// 被禁止访问的用户ID黑名单
const BLACKLISTED_USER_IDS = [
  // 例如: 999, 1000
]

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  // ==================== UserID 鉴权相关方法 ====================

  // 获取当前用户ID
  const userId = computed(() => {
    try {
      return userInfo.value?.userId || userInfo.value?.id || null
    } catch (e) {
      return null
    }
  })

  // 检查用户ID是否有效
  const isValidUserId = computed(() => {
    return userId.value !== null && userId.value !== undefined && userId.value !== ''
  })

  // 检查用户ID是否在黑名单中
  const isBlacklisted = computed(() => {
    return BLACKLISTED_USER_IDS.includes(Number(userId.value))
  })

  // 获取特殊用户ID的权限配置
  const getUserSpecialConfig = computed(() => {
    if (!userId.value) return null
    return USER_ID_PERMISSIONS[Number(userId.value)] || null
  })

  // 检查是否是系统管理员（基于用户ID）
  const isSystemAdminByUserId = computed(() => {
    return getUserSpecialConfig.value?.isSystemAdmin || false
  })

  // 基于用户ID检查是否有特殊权限
  const hasSpecialPermissionByUserId = (permission) => {
    const config = getUserSpecialConfig.value
    if (!config) return false

    // 如果有all权限，直接返回true
    if (config.specialPermissions.includes('all')) return true

    // 检查特殊权限列表
    return config.specialPermissions.includes(permission)
  }

  // 基于用户ID检查是否被禁止某个权限
  const isPermissionForbiddenByUserId = (permission) => {
    const config = getUserSpecialConfig.value
    if (!config) return false
    return config.forbiddenPermissions.includes(permission)
  }

  // 综合权限检查（用户ID特殊权限优先，其次是角色权限）
  const hasPermissionByUserId = (permission) => {
    // 1. 首先检查用户ID是否有效
    if (!isValidUserId.value) return false

    // 2. 检查是否在黑名单
    if (isBlacklisted.value) return false

    // 3. 检查是否被禁止该权限
    if (isPermissionForbiddenByUserId(permission)) return false

    // 4. 检查是否有特殊权限
    if (hasSpecialPermissionByUserId(permission)) return true

    // 5. 如果是系统管理员，默认拥有所有权限
    if (isSystemAdminByUserId.value) return true

    // 6. 否则返回true，继续使用角色权限判断
    return true
  }

  // 验证当前用户ID是否合法
  const validateUserId = () => {
    if (!isValidUserId.value) {
      return { valid: false, message: '用户ID无效，请重新登录' }
    }
    if (isBlacklisted.value) {
      return { valid: false, message: '该账号已被禁用，请联系管理员' }
    }
    return { valid: true, message: '用户ID验证通过' }
  }

  // ==================== 原有角色权限系统 ====================

  // 获取用户角色
  const userRole = computed(() => {
    try {
      return userInfo.value?.roleName || userInfo.value?.role || ROLES.ADMIN
    } catch (e) {
      return ROLES.ADMIN
    }
  })

  // 判断是否有某个角色
  const hasRole = (roleName) => {
    try {
      return userRole.value === roleName
    } catch (e) {
      return false
    }
  }

  // 判断是否是超级管理员
  const isSuperAdmin = computed(() => {
    // 优先基于用户ID判断
    if (isSystemAdminByUserId.value) return true
    return hasRole(ROLES.SUPER_ADMIN)
  })

  // 判断是否是管理员（包含超级管理员）
  const isAdmin = computed(() => {
    if (isSystemAdminByUserId.value) return true
    return hasRole(ROLES.ADMIN) || hasRole(ROLES.SUPER_ADMIN)
  })

  // 判断是否是调度员
  const isDispatcher = computed(() => {
    return hasRole(ROLES.DISPATCHER)
  })

  // 判断是否是车辆管理员
  const isCarAdmin = computed(() => {
    return hasRole(ROLES.CAR_ADMIN)
  })

  // 获取用户权限列表
  const userPermissions = computed(() => {
    try {
      // 如果是系统管理员，返回所有权限
      if (isSystemAdminByUserId.value) {
        return Object.keys(ROUTE_NAMES)
      }

      // 检查是否有特殊权限配置
      const specialConfig = getUserSpecialConfig.value
      if (specialConfig?.specialPermissions?.length > 0) {
        if (specialConfig.specialPermissions.includes('all')) {
          return Object.keys(ROUTE_NAMES)
        }
        return specialConfig.specialPermissions
      }

      return ROLE_PERMISSIONS[userRole.value] || ROLE_PERMISSIONS[ROLES.ADMIN]
    } catch (e) {
      return ROLE_PERMISSIONS[ROLES.ADMIN]
    }
  })

  // 判断是否有某个路由权限（综合用户ID和角色判断）
  const hasPermission = (route) => {
    try {
      // 1. 首先进行用户ID鉴权
      const userIdCheck = hasPermissionByUserId(route)
      if (userIdCheck === false) return false
      if (userIdCheck === true && isSystemAdminByUserId.value) return true

      // 2. 然后检查角色权限
      return userPermissions.value.includes(route)
    } catch (e) {
      // 出错时默认允许访问（避免白屏）
      return true
    }
  }

  // 根据权限过滤后的菜单列表
  const menuItems = computed(() => {
    const allMenus = [
      { index: '/users', name: '用户管理', permission: 'users' },
      { index: '/cars', name: '车辆管理', permission: 'cars' },
      { index: '/maintenance', name: '保养管理', permission: 'maintenance' },
      { index: '/dispatch', name: '调度管理', permission: 'dispatch' },
      { index: '/dispatch-apply', name: '调度申请', permission: 'dispatch-apply' },
      { index: '/maintenance-apply', name: '保养记录', permission: 'maintenance-apply' },
      { index: '/roles', name: '角色管理', permission: 'roles' },
      { index: '/profile', name: '个人中心', permission: 'profile' },
      { index: '/settings', name: '系统设置', permission: 'settings' }
    ]
    return allMenus.filter(menu => hasPermission(menu.permission))
  })

  return {
    token,
    userInfo,
    userRole,
    userPermissions,
    isSuperAdmin,
    isAdmin,
    isDispatcher,
    isCarAdmin,
    setToken,
    setUserInfo,
    logout,
    hasRole,
    hasPermission,
    menuItems,
    ROLES,
    ROUTE_NAMES,
    // UserID 鉴权相关导出
    userId,
    isValidUserId,
    isBlacklisted,
    getUserSpecialConfig,
    isSystemAdminByUserId,
    hasSpecialPermissionByUserId,
    isPermissionForbiddenByUserId,
    hasPermissionByUserId,
    validateUserId
  }
})
