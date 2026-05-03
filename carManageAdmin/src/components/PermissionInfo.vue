<template>
  <div class="permission-info-card">
    <div class="permission-header">
      <div class="permission-icon">🔐</div>
      <div class="permission-title">
        <h4>当前权限角色</h4>
        <p class="role-name">{{ userStore.userRole }}</p>
      </div>
    </div>
    <div class="permission-list">
      <div class="permission-item" v-for="perm in permissionList" :key="perm.key">
        <span class="perm-icon">{{ perm.icon }}</span>
        <span class="perm-name">{{ perm.name }}</span>
        <el-tag :type="perm.has ? 'success' : 'info'" size="small">
          {{ perm.has ? '有权限' : '无权限' }}
        </el-tag>
      </div>
    </div>
    <div class="permission-tip" v-if="userStore.isAdmin">
      <el-icon><InfoFilled /></el-icon>
      <span>您拥有系统所有权限，可管理所有功能模块</span>
    </div>
    <div class="permission-tip" v-else-if="userStore.isDispatcher">
      <el-icon><InfoFilled /></el-icon>
      <span>调度员可进行车辆调度、查看车辆信息和保养记录</span>
    </div>
    <div class="permission-tip" v-else-if="userStore.isCarAdmin">
      <el-icon><InfoFilled /></el-icon>
      <span>车辆管理员可管理车辆信息和保养记录</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const permissionList = computed(() => [
  { key: 'dashboard', name: '首页概览', icon: '📊', has: userStore.hasPermission('dashboard') },
  { key: 'users', name: '用户管理', icon: '👥', has: userStore.hasPermission('users') },
  { key: 'cars', name: '车辆管理', icon: '🚗', has: userStore.hasPermission('cars') },
  { key: 'maintenance', name: '保养管理', icon: '🔧', has: userStore.hasPermission('maintenance') },
  { key: 'dispatch', name: '调度管理', icon: '📍', has: userStore.hasPermission('dispatch') },
  { key: 'roles', name: '角色管理', icon: '🔑', has: userStore.hasPermission('roles') },
  { key: 'settings', name: '系统设置', icon: '⚙️', has: userStore.hasPermission('settings') }
])
</script>

<style scoped>
.permission-info-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 24px;
  color: white;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
}

.permission-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.permission-icon {
  font-size: 32px;
}

.permission-title h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
}

.role-name {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
  background: rgba(255, 255, 255, 0.2);
  display: inline-block;
  padding: 2px 12px;
  border-radius: 20px;
}

.permission-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;
}

.permission-item {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.1);
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 13px;
}

.perm-icon {
  font-size: 16px;
}

.perm-name {
  flex: 1;
}

.permission-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .permission-list {
    grid-template-columns: 1fr;
  }
}
</style>
