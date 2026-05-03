<template>
  <div class="permission-manage">
    <div class="page-header">
      <h2>🔐 权限管理</h2>
      <p>查看和配置各角色的权限范围</p>
    </div>

    <div class="role-cards">
      <div class="role-card" v-for="role in roleList" :key="role.name">
        <div class="role-header" :style="{ background: role.color }">
          <span class="role-icon">{{ role.icon }}</span>
          <h3>{{ role.name }}</h3>
          <el-tag type="success" size="small" v-if="role.name === userStore.userRole">当前角色</el-tag>
        </div>
        <div class="role-desc">{{ role.desc }}</div>
        <div class="permission-list">
          <h4>拥有权限 ({{ role.permissions.length }})</h4>
          <div class="perm-items">
            <el-tag v-for="perm in role.permissions" :key="perm.key" :type="perm.type" size="small">
              {{ perm.icon }} {{ perm.label }}
            </el-tag>
          </div>
        </div>
        <div class="no-permission-list" v-if="role.noPermissions.length > 0">
          <h4>无权限 ({{ role.noPermissions.length }})</h4>
          <div class="perm-items">
            <el-tag v-for="perm in role.noPermissions" :key="perm.key" type="info" size="small" effect="plain">
              {{ perm.label }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const allPermissions = [
  { key: 'dashboard', label: '首页概览', icon: '📊', type: 'success' },
  { key: 'users', label: '用户管理', icon: '👥', type: 'primary' },
  { key: 'cars', label: '车辆管理', icon: '🚗', type: 'warning' },
  { key: 'maintenance', label: '保养管理', icon: '🔧', type: 'danger' },
  { key: 'dispatch', label: '调度管理', icon: '📍', type: '' },
  { key: 'roles', label: '角色管理', icon: '🔑', type: 'primary' },
  { key: 'profile', label: '个人中心', icon: '👤', type: 'info' },
  { key: 'settings', label: '系统设置', icon: '⚙️', type: 'info' }
]

const roleConfig = {
  '超级管理员': {
    icon: '👑',
    desc: '拥有系统所有功能权限，可管理所有模块',
    color: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)',
    permissions: ['dashboard', 'users', 'cars', 'maintenance', 'dispatch', 'roles', 'profile', 'settings']
  },
  '管理员': {
    icon: '🔐',
    desc: '拥有系统所有管理权限，可进行日常管理操作',
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    permissions: ['dashboard', 'users', 'cars', 'maintenance', 'dispatch', 'roles', 'profile', 'settings']
  },
  '调度员': {
    icon: '📍',
    desc: '负责车辆调度和日常用车管理，可查看车辆状态',
    color: 'linear-gradient(135deg, #10b981 0%, #059669 100%)',
    permissions: ['dashboard', 'cars', 'maintenance', 'dispatch', 'profile']
  },
  '车辆管理员': {
    icon: '🚗',
    desc: '负责车辆信息维护和保养记录管理',
    color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    permissions: ['dashboard', 'cars', 'maintenance', 'profile']
  }
}

const roleList = computed(() => {
  return Object.entries(roleConfig).map(([name, config]) => {
    const hasPerms = config.permissions.map(p => allPermissions.find(ap => ap.key === p))
    const noPerms = allPermissions.filter(p => !config.permissions.includes(p.key))
    return {
      name,
      ...config,
      permissions: hasPerms,
      noPermissions: noPerms
    }
  })
})
</script>

<style scoped>
.permission-manage {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.page-header p {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.role-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 24px;
}

.role-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.role-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.1);
}

.role-header {
  padding: 20px 24px;
  color: white;
  display: flex;
  align-items: center;
  gap: 12px;
}

.role-icon {
  font-size: 28px;
}

.role-header h3 {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  flex: 1;
}

.role-desc {
  padding: 16px 24px;
  font-size: 14px;
  color: #64748b;
  border-bottom: 1px solid #f1f5f9;
}

.permission-list,
.no-permission-list {
  padding: 20px 24px;
}

.permission-list h4,
.no-permission-list h4 {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  margin: 0 0 12px 0;
}

.perm-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.no-permission-list {
  background: #f8fafc;
  border-top: 1px solid #f1f5f9;
}

@media (max-width: 768px) {
  .role-cards {
    grid-template-columns: 1fr;
  }
}
</style>
