<template>
  <div class="error-page">
    <div class="error-content">
      <div class="error-code">403</div>
      <div class="error-icon">🔒</div>
      <h1 class="error-title">无权限访问</h1>
      <p class="error-desc">抱歉，您没有权限访问该页面</p>
      <div class="error-info">
        <p><strong>当前角色：</strong>{{ userStore.userRole }}</p>
        <p><strong>拥有权限：</strong></p>
        <div class="permission-tags">
          <el-tag type="info" size="small" v-for="perm in permissionLabels" :key="perm.key">
            {{ perm.label }}
          </el-tag>
        </div>
      </div>
      <div class="error-actions">
        <el-button type="primary" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回上一页
        </el-button>
        <el-button @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          前往首页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const permissionMap = {
  dashboard: '首页概览',
  users: '用户管理',
  cars: '车辆管理',
  maintenance: '保养管理',
  dispatch: '调度管理',
  roles: '角色管理',
  profile: '个人中心',
  settings: '系统设置'
}

const permissionLabels = computed(() => {
  return userStore.userPermissions.map(p => ({
    key: p,
    label: permissionMap[p] || p
  }))
})

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/dashboard')
}
</script>

<style scoped>
.error-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  padding: 40px 20px;
}

.error-content {
  background: white;
  border-radius: 24px;
  padding: 60px 80px;
  text-align: center;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  max-width: 600px;
}

.error-code {
  font-size: 120px;
  font-weight: 900;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
  margin-bottom: 10px;
}

.error-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.error-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 12px 0;
}

.error-desc {
  font-size: 15px;
  color: #64748b;
  margin: 0 0 30px 0;
}

.error-info {
  background: #f8fafc;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 30px;
  text-align: left;
}

.error-info p {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #475569;
}

.permission-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.error-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .error-content {
    padding: 40px 30px;
  }

  .error-code {
    font-size: 80px;
  }

  .error-icon {
    font-size: 48px;
  }

  .error-title {
    font-size: 22px;
  }
}
</style>
