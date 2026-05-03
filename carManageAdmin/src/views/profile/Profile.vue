<template>
  <div class="profile-container">
    <div class="page-header fade-in">
      <h2 class="page-title">个人中心</h2>
      <p class="page-desc">管理您的个人信息和账户设置</p>
    </div>

    <el-row :gutter="24">
      <!-- 左侧：个人信息卡片 -->
      <el-col :xs="24" :lg="8">
        <div class="profile-card scale-in">
          <div class="profile-avatar-section">
            <div class="avatar-large">
              <span>{{ userStore.userInfo.username?.charAt(0).toUpperCase() }}</span>
            </div>
            <h3 class="user-name">{{ userStore.userInfo.username }}</h3>
            <el-tag type="primary" effect="light" size="large">
              {{ userRole?.roleName || '管理员' }}
            </el-tag>
            <p class="user-role-desc">{{ userRole?.description }}</p>
          </div>

          <div class="profile-stats">
            <div class="stat-item">
              <span class="stat-num">{{ loginDays }}</span>
              <span class="stat-label">登录天数</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ operations }}</span>
              <span class="stat-label">操作次数</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ lastLogin }}</span>
              <span class="stat-label">最后登录</span>
            </div>
          </div>

          <div class="profile-actions">
            <el-button type="primary" class="btn-block" @click="showPasswordDialog = true">
              <el-icon><Lock /></el-icon>
              修改密码
            </el-button>
            <el-button class="btn-block" @click="showAvatarDialog = true">
              <el-icon><Camera /></el-icon>
              更换头像
            </el-button>
          </div>
        </div>
      </el-col>

      <!-- 右侧：个人信息表单 -->
      <el-col :xs="24" :lg="16">
        <div class="info-card fade-in">
          <div class="card-header">
            <h3>基本信息</h3>
            <el-button type="primary" link @click="editing = !editing">
              {{ editing ? '取消编辑' : '编辑信息' }}
            </el-button>
          </div>

          <el-form :model="profileForm" label-width="100px" class="profile-form">
            <el-row :gutter="24">
              <el-col :xs="24" :sm="12">
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" :disabled="!editing" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="真实姓名">
                  <el-input v-model="profileForm.realName" :disabled="!editing" placeholder="请输入真实姓名" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="24">
              <el-col :xs="24" :sm="12">
                <el-form-item label="手机号">
                  <el-input v-model="profileForm.phone" :disabled="!editing" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="邮箱">
                  <el-input v-model="profileForm.email" :disabled="!editing" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="24">
              <el-col :xs="24" :sm="12">
                <el-form-item label="所属部门">
                  <el-select v-model="profileForm.department" :disabled="!editing" placeholder="请选择部门" style="width: 100%">
                    <el-option label="总经办" value="总经办" />
                    <el-option label="销售部" value="销售部" />
                    <el-option label="市场部" value="市场部" />
                    <el-option label="技术部" value="技术部" />
                    <el-option label="行政部" value="行政部" />
                    <el-option label="财务部" value="财务部" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="职位">
                  <el-input v-model="profileForm.position" :disabled="!editing" placeholder="请输入职位" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="个人简介">
              <el-input
                v-model="profileForm.bio"
                type="textarea"
                :rows="4"
                :disabled="!editing"
                placeholder="简单介绍一下自己..."
              />
            </el-form-item>

            <el-form-item v-if="editing">
              <el-button type="primary" @click="saveProfile" :loading="saving">
                保存修改
              </el-button>
              <el-button @click="editing = false">取消</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 快捷统计卡片 -->
        <el-row :gutter="24" style="margin-top: 24px">
          <el-col :xs="12" :sm="6" v-for="(item, index) in quickStats" :key="index">
            <div class="quick-stat-card scale-in" :style="{ animationDelay: `${index * 0.1}s` }">
              <div class="stat-icon-wrap" :style="{ background: item.color }">
                <el-icon :size="20"><component :is="item.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ item.value }}</span>
                <span class="stat-label">{{ item.label }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-col>
    </el-row>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="450px" class="modern-dialog">
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="当前密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 更换头像弹窗 -->
    <el-dialog v-model="showAvatarDialog" title="更换头像" width="450px" class="modern-dialog">
      <div class="avatar-selector">
        <p class="tip">选择您喜欢的头像样式</p>
        <div class="avatar-options">
          <div
            class="avatar-option"
            v-for="i in 6"
            :key="i"
            :class="{ active: selectedAvatar === i }"
            @click="selectedAvatar = i"
          >
            <span>{{ ['A', 'B', 'C', 'D', 'E', 'F'][i-1] }}</span>
          </div>
        </div>
        <div class="upload-section">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :auto-upload="false"
          >
            <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <p class="upload-tip">或上传自定义头像</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAvatar">保存头像</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUserList, getRoleList } from '@/api'

const userStore = useUserStore()
const editing = ref(false)
const saving = ref(false)
const showPasswordDialog = ref(false)
const showAvatarDialog = ref(false)
const selectedAvatar = ref(1)

const roleList = ref([])

const userRole = computed(() => {
  return roleList.value.find(r => r.roleCode === 'ADMIN') || roleList.value[0]
})

// 模拟数据
const loginDays = ref(45)
const operations = ref(128)
const lastLogin = ref('今天')

const quickStats = computed(() => [
  { label: '申请调度', value: 24, icon: 'Position', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { label: '审批通过', value: 18, icon: 'CircleCheck', color: 'linear-gradient(135deg, #10b981 0%, #059669 100%)' },
  { label: '车辆使用', value: 42, icon: 'Van', color: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)' },
  { label: '保养登记', value: 12, icon: 'Tools', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' }
])

const profileForm = reactive({
  username: userStore.userInfo.username || 'admin',
  realName: '系统管理员',
  phone: '138****8888',
  email: 'admin@example.com',
  department: '总经办',
  position: '系统管理员',
  bio: '负责车辆管理系统的日常维护和管理工作，确保系统稳定运行。'
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const saveProfile = async () => {
  saving.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('个人信息保存成功！')
    editing.value = false
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('密码修改成功！')
    showPasswordDialog.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    ElMessage.error('修改失败，请重试')
  }
}

const saveAvatar = async () => {
  ElMessage.success('头像更换成功！')
  showAvatarDialog.value = false
}

onMounted(async () => {
  try {
    const res = await getRoleList()
    roleList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
})
</script>

<style scoped>
.profile-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px 0;
}

.page-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

/* 个人信息卡片 */
.profile-card {
  background: white;
  border-radius: 20px;
  padding: 32px 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  text-align: center;
}

.profile-avatar-section {
  padding-bottom: 24px;
  border-bottom: 1px solid #f1f5f9;
  margin-bottom: 24px;
}

.avatar-large {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 40px;
  font-weight: 700;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
}

.user-name {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 12px 0;
}

.user-role-desc {
  font-size: 13px;
  color: #64748b;
  margin: 8px 0 0 0;
}

.profile-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
  border-bottom: 1px solid #f1f5f9;
  margin-bottom: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-item .stat-num {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
}

.stat-item .stat-label {
  font-size: 12px;
  color: #64748b;
}

.profile-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.btn-block {
  width: 100%;
  justify-content: center;
  gap: 6px;
}

/* 信息卡片 */
.info-card {
  background: white;
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.card-header h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.profile-form {
  padding: 0 8px;
}

/* 快捷统计卡片 */
.quick-stat-card {
  background: white;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  gap: 12px;
  transition: all 0.3s ease;
}

.quick-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrap {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-info .stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
}

.stat-info .stat-label {
  font-size: 12px;
  color: #64748b;
}

/* 头像选择器 */
.avatar-selector {
  text-align: center;
}

.tip {
  color: #64748b;
  margin-bottom: 20px;
}

.avatar-options {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}

.avatar-option {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 3px solid transparent;
}

.avatar-option:hover {
  transform: scale(1.1);
}

.avatar-option.active {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.upload-section {
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
  margin-bottom: 8px;
}

.avatar-uploader :deep(.el-upload) {
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.upload-tip {
  font-size: 12px;
  color: #94a3b8;
  margin: 0;
}

.modern-dialog :deep(.el-dialog) {
  border-radius: 16px;
}
</style>
