<template>
  <div class="main-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '72px' : '260px'" class="sidebar">
        <div class="sidebar-inner">
          <div class="logo-section">
            <div class="logo-icon">
              <img src="@/assets/logo.png" alt="车辆管理系统" class="sidebar-logo-img" style="width: 40px; height: 40px;"/>
            </div>
            <span class="logo-text" v-if="!isCollapse">车辆管理系统</span>
          </div>

          <el-menu
            :default-active="$route.path"
            router
            :collapse="isCollapse"
            :collapse-transition="false"
            class="sidebar-menu"
          >
            <el-menu-item index="/dashboard">
              <el-icon><HomeFilled /></el-icon>
              <template #title>首页概览</template>
            </el-menu-item>
            <el-menu-item index="/users" v-if="userStore.hasPermission('users')">
              <el-icon><User /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>
            <el-menu-item index="/cars" v-if="userStore.hasPermission('cars')">
              <el-icon><Van /></el-icon>
              <template #title>车辆管理</template>
            </el-menu-item>
            <el-menu-item index="/maintenance" v-if="userStore.hasPermission('maintenance')">
              <el-icon><Tools /></el-icon>
              <template #title>保养管理</template>
            </el-menu-item>
            <el-menu-item index="/dispatch" v-if="userStore.hasPermission('dispatch')">
              <el-icon><Position /></el-icon>
              <template #title>调度管理</template>
            </el-menu-item>
            <el-menu-item index="/roles" v-if="userStore.hasPermission('roles')">
              <el-icon><Key /></el-icon>
              <template #title>角色管理</template>
            </el-menu-item>
            <el-menu-item index="/profile" v-if="userStore.hasPermission('profile')">
              <el-icon><User /></el-icon>
              <template #title>个人中心</template>
            </el-menu-item>
            <el-menu-item index="/settings" v-if="userStore.hasPermission('settings')">
              <el-icon><Setting /></el-icon>
              <template #title>系统设置</template>
            </el-menu-item>
          </el-menu>

          <div class="sidebar-footer">
            <div class="collapse-btn" @click="toggleCollapse">
              <el-icon :size="18">
                <component :is="isCollapse ? 'Expand' : 'Fold'" />
              </el-icon>
            </div>
          </div>
        </div>
      </el-aside>

      <!-- 主内容区 -->
      <el-container class="main-container">
        <!-- 顶部导航 -->
        <el-header class="header">
          <div class="header-left">
            <div class="breadcrumb">
              <span class="breadcrumb-icon">🏠</span>
              <span class="breadcrumb-text">{{ currentPageTitle }}</span>
            </div>
          </div>
          <div class="header-right">
            <div class="header-actions">
              <el-button class="icon-btn" circle @click="refreshPage">
                <el-icon :size="18"><Refresh /></el-icon>
              </el-button>
              <el-button class="icon-btn" circle>
                <el-icon :size="18"><Bell /></el-icon>
              </el-button>
            </div>

            <el-dropdown @command="handleCommand" class="user-dropdown">
              <div class="user-info">
                <div class="user-avatar">
                  <span>{{ userStore.userInfo.username?.charAt(0).toUpperCase() }}</span>
                </div>
                <div class="user-details" v-if="!isCollapse">
                  <span class="user-name">{{ userStore.userInfo.username }}</span>
                  <span class="user-role">{{ userStore.userInfo.roleName || '管理员' }}</span>
                </div>
                <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu class="dropdown-menu">
                  <div class="dropdown-header">
                    <div class="dropdown-avatar">
                      <span>{{ userStore.userInfo.username?.charAt(0).toUpperCase() }}</span>
                    </div>
                    <div class="dropdown-user-info">
                      <p class="dropdown-username">{{ userStore.userInfo.username }}</p>
                      <p class="dropdown-userrole">{{ userStore.userInfo.roleName || '管理员' }}</p>
                    </div>
                  </div>
                  <el-dropdown-item divided command="profile" class="dropdown-item">
                    <el-icon><User /></el-icon>
                    <span>个人中心</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="settings" class="dropdown-item">
                    <el-icon><Setting /></el-icon>
                    <span>系统设置</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout" class="dropdown-item logout-item">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 内容区域 -->
        <el-main class="main-content">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>

    <!-- 全局 AI 助手 -->
    <AiChatBot />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox, ElMessage } from 'element-plus'
import AiChatBot from '@/components/AiChatBot.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)

const pageTitles = {
  '/dashboard': '首页概览',
  '/users': '用户管理',
  '/cars': '车辆管理',
  '/maintenance': '保养管理',
  '/dispatch': '调度管理'
}

const currentPageTitle = computed(() => pageTitles[route.path] || '首页概览')

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const refreshPage = () => {
  router.go(0)
  ElMessage.success('页面已刷新')
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'message-box'
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已安全退出')
    })
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'settings') {
    router.push('/settings')
  }
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  background: #f8fafc;
}

.el-container {
  height: 100%;
}

/* 侧边栏 */
.sidebar {
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  color: white;
  overflow: hidden;
  border-right: none;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.1);
}

.sidebar-inner {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.logo-section {
  display: flex;
  align-items: center;
  padding: 24px 20px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  margin-bottom: 16px;
}

.logo-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: transparent;
}

.sidebar-logo-img {
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: white;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

/* 菜单样式 */
.sidebar-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  padding: 0 12px;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 100%;
}

.sidebar-menu .el-menu-item {
  height: 52px;
  line-height: 52px;
  margin: 4px 0;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
  overflow: hidden;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(102, 126, 234, 0.2);
  color: white;
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.sidebar-menu .el-menu-item .el-icon {
  font-size: 18px;
}

/* 侧边栏底部 */
.sidebar-footer {
  padding: 16px 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.collapse-btn {
  width: 100%;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: white;
}

/* 主容器 */
.main-container {
  background: #f8fafc;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 0 32px;
  height: 72px !important;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  border-bottom: 1px solid #f1f5f9;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 10px;
}

.breadcrumb-icon {
  font-size: 20px;
}

.breadcrumb-text {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-actions {
  display: flex;
  gap: 8px;
  padding-right: 16px;
  border-right: 1px solid #e2e8f0;
}

.icon-btn {
  width: 40px;
  height: 40px;
  background: #f8fafc;
  border: none;
  color: #64748b;
  transition: all 0.3s ease;
}

.icon-btn:hover {
  background: #667eea;
  color: white;
  transform: scale(1.05);
}

/* 用户信息 */
.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.user-info:hover {
  background: #f8fafc;
}

.user-avatar {
  width: 42px;
  height: 42px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 16px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.user-role {
  font-size: 12px;
  color: #64748b;
}

.dropdown-arrow {
  color: #94a3b8;
  font-size: 12px;
  transition: transform 0.3s ease;
}

.user-info:hover .dropdown-arrow {
  transform: translateY(2px);
}

/* 下拉菜单 */
.dropdown-menu {
  padding: 0;
  border-radius: 12px;
  border: none;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
  min-width: 220px;
  overflow: hidden;
}

.dropdown-header {
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.dropdown-avatar {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  color: white;
}

.dropdown-username {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 4px 0;
}

.dropdown-userrole {
  font-size: 12px;
  opacity: 0.9;
  margin: 0;
}

.dropdown-item {
  padding: 12px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #374151;
  transition: all 0.2s ease;
}

.dropdown-item:hover {
  background: #f8fafc;
  color: #667eea;
}

.logout-item {
  color: #ef4444;
}

.logout-item:hover {
  background: #fef2f2;
  color: #ef4444;
}

/* 主内容区 */
.main-content {
  background: #f8fafc;
  padding: 24px 32px;
  overflow-y: auto;
  flex: 1;
}

/* 页面过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 响应式 */
@media (max-width: 768px) {
  .header {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }

  .user-details {
    display: none;
  }

  .breadcrumb-text {
    display: none;
  }
}
</style>
