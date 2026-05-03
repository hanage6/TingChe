import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/dispatch-apply'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { permission: 'dashboard', title: '首页概览' }
      },
      {
        path: '/users',
        name: 'UserManage',
        component: () => import('@/views/user/UserList.vue'),
        meta: { permission: 'users', title: '用户管理' }
      },
      {
        path: '/cars',
        name: 'CarManage',
        component: () => import('@/views/car/CarList.vue'),
        meta: { permission: 'cars', title: '车辆管理' }
      },
      {
        path: '/maintenance',
        name: 'MaintenanceManage',
        component: () => import('@/views/maintenance/MaintenanceList.vue'),
        meta: { permission: 'maintenance', title: '保养管理' }
      },
      {
        path: '/dispatch',
        name: 'DispatchManage',
        component: () => import('@/views/dispatch/DispatchList.vue'),
        meta: { permission: 'dispatch', title: '调度管理' }
      },
      {
        path: '/dispatch-apply',
        name: 'DispatchApply',
        component: () => import('@/views/dispatch/DispatchApply.vue'),
        meta: { permission: 'dispatch-apply', title: '调度申请' }
      },
      {
        path: '/maintenance-apply',
        name: 'MaintenanceApply',
        component: () => import('@/views/maintenance/MaintenanceApply.vue'),
        meta: { permission: 'maintenance-apply', title: '保养记录' }
      },
      {
        path: '/roles',
        name: 'RoleManage',
        component: () => import('@/views/role/RoleList.vue'),
        meta: { permission: 'roles', title: '角色管理' }
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { permission: 'profile', title: '个人中心' }
      },
      {
        path: '/settings',
        name: 'Settings',
        component: () => import('@/views/profile/Settings.vue'),
        meta: { permission: 'settings', title: '系统设置' }
      },
      // 403无权限页面
      {
        path: '/403',
        name: 'Forbidden',
        component: () => import('@/views/error/403.vue'),
        meta: { title: '无权限访问' }
      }
    ]
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 权限控制
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 车辆管理系统` : '车辆管理系统'

  const token = localStorage.getItem('token')
  const userStore = useUserStore()

  // 登录页面直接放行
  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  // 错误页面直接放行
  if (to.name === 'NotFound' || to.name === 'Forbidden') {
    next()
    return
  }

  // 检查是否登录
  if (!token) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }

  // ==================== UserID 鉴权检查 ====================
  const userIdValidation = userStore.validateUserId()
  if (!userIdValidation.valid) {
    ElMessage.error(userIdValidation.message)
    userStore.logout()
    next('/login')
    return
  }

  // 检查用户ID是否被禁止访问该页面
  if (to.meta.permission) {
    if (userStore.isPermissionForbiddenByUserId(to.meta.permission)) {
      ElMessage.error('您的账号被禁止访问该页面，请联系管理员')
      next('/403')
      return
    }
  }

  // 检查路由权限（如果路由定义了permission）
  if (to.meta.permission) {
    if (!userStore.hasPermission(to.meta.permission)) {
      ElMessage.error('您没有访问该页面的权限')
      next('/403')
      return
    }
  }

  next()
})

export default router
