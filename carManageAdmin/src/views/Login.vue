<template>
  <div class="login-container">
    <div class="login-wrapper fade-in">
      <!-- 左侧视觉区 -->
      <div class="login-visual">
        <div class="visual-content">
          <div class="logo-large">
            <img src="@/assets/logo.png" alt="车辆管理系统" class="logo-image" style="width: 220px; height: 220px;" />
          </div>
          <p class="visual-desc" style="color: #64748b; font-size: 16px; margin-top: 30px;">智能、高效、便捷的车辆管理解决方案</p>
        </div>
      </div>

      <!-- 右侧登录卡片 -->
      <div class="login-card">
        <div class="card-header">
          <h2>欢迎登录</h2>
          <p>请输入账户信息</p>
        </div>

        <el-form :model="loginForm" :rules="rules" ref="formRef" class="login-form">
          <!-- 用户名 -->
          <div class="input-group">
            <label class="input-label">用户名</label>
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
              @keyup.enter="handleLogin"
            />
          </div>

          <!-- 密码 -->
          <div class="input-group">
            <label class="input-label">密码</label>
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              @keyup.enter="handleLogin"
            />
          </div>

          <!-- 登录按钮 -->
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            class="login-btn"
          >
            <span v-if="!loading">登 录</span>
          </el-button>
        </el-form>

        <div class="card-footer">
          <p>© 2026 车辆管理系统 · 智能出行</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(loginForm)
        userStore.setToken(res.data.token)
        userStore.setUserInfo({
          username: res.data.username,
          roleName: res.data.roleName,
          userId: res.data.userId
        })
        ElMessage.success('登录成功，欢迎回来！')
        router.push('/')
      } catch (error) {
        console.error(error)
        ElMessage.error('登录失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('@/assets/beijing.png') center/cover no-repeat;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(102, 126, 234, 0);
  backdrop-filter: blur(0);
  z-index: 1;
}

.login-wrapper {
  display: flex;
  width: 900px;
  max-width: 90vw;
  height: 550px;
  background: white;
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  position: relative;
  z-index: 10;
}

/* 左侧视觉区 */
.login-visual {
  flex: 1;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.visual-content {
  text-align: center;
}

.logo-large {
  width: 240px;
  height: 240px;
  background: transparent;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 30px auto 0;
}

.logo-image {
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.visual-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

/* 右侧登录卡片 */
.login-card {
  width: 420px;
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
}

.card-header {
  margin-bottom: 30px;
}

.card-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.card-header p {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

/* 表单 */
.login-form {
  flex: 1;
}

.input-group {
  margin-bottom: 20px;
}

.input-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  margin-top: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.card-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #f3f4f6;
}

.card-footer p {
  font-size: 12px;
  color: #9ca3af;
  margin: 0;
}

/* 动画 */
.fade-in {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
