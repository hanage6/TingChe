<template>
  <div class="user-list">
    <!-- 页面标题和操作栏 -->
    <div class="page-header fade-in">
      <div class="header-left">
        <h2 class="page-title">用户管理</h2>
        <p class="page-desc">管理系统用户账户和权限</p>
      </div>
      <div class="header-right">
        <el-button class="btn-primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          <span>新增用户</span>
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <div class="mini-stat scale-in" style="animation-delay: 0.1s">
          <div class="stat-icon-wrap" style="background: rgba(102, 126, 234, 0.1); color: #667eea;">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ totalUsers }}</span>
            <span class="stat-name">总用户数</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="mini-stat scale-in" style="animation-delay: 0.2s">
          <div class="stat-icon-wrap" style="background: rgba(16, 185, 129, 0.1); color: #10b981;">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ activeUsers }}</span>
            <span class="stat-name">活跃用户</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="mini-stat scale-in" style="animation-delay: 0.3s">
          <div class="stat-icon-wrap" style="background: rgba(245, 158, 11, 0.1); color: #f59e0b;">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ adminUsers }}</span>
            <span class="stat-name">管理员</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="mini-stat scale-in" style="animation-delay: 0.4s">
          <div class="stat-icon-wrap" style="background: rgba(239, 68, 68, 0.1); color: #ef4444;">
            <el-icon><CircleClose /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ disabledUsers }}</span>
            <span class="stat-name">已禁用</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 表格卡片 -->
    <div class="table-card fade-in">
      <el-table
        :data="tableData"
        style="width: 100%"
        :row-class-name="tableRowClassName"
        stripe
      >
        <el-table-column prop="userId" label="ID" width="70" align="center" />
        <el-table-column label="用户信息" min-width="180">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="user-avatar-mini">
                <span>{{ row.username?.charAt(0).toUpperCase() }}</span>
              </div>
              <div class="user-details">
                <span class="user-name">{{ row.username }}</span>
                <span class="user-email">{{ row.email }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="role.roleName" label="角色" width="120" v-if="tableData.length > 0">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" class="role-tag">
              {{ row.role?.roleName || '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <div class="status-badge" :class="row.status === 1 ? 'active' : 'inactive'">
              <span class="status-dot"></span>
              {{ row.status === 1 ? '启用' : '禁用' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)" class="edit-btn">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)" class="delete-btn">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      class="modern-dialog"
      draggable
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="80px"
        class="modern-form"
        v-loading="loading"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="密码" prop="password" v-if="!form.userId">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="16">
            <el-form-item label="角色" prop="roleId">
              <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%">
                <el-option
                  v-for="role in roleList"
                  :key="role.roleId"
                  :label="role.roleName"
                  :value="role.roleId"
                  :disabled="role.status !== 1"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <div class="status-switch-wrap">
                <el-switch
                  v-model="form.status"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="启用"
                  inactive-text="禁用"
                />
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" class="btn-cancel">取消</el-button>
          <el-button class="btn-confirm" @click="handleSubmit" :loading="submitting">
            确认提交
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, createUser, updateUser, deleteUser, getRoleList } from '@/api'
import { useAuthGuard } from '@/utils/auth'

const tableData = ref([])
const roleList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)
const loading = ref(false)
const submitting = ref(false)

const form = reactive({
  userId: null,
  username: '',
  nickname: '',
  password: '',
  email: '',
  phone: '',
  roleId: '',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 统计数据
const totalUsers = computed(() => tableData.value.length)
const activeUsers = computed(() => tableData.value.filter(u => u.status === 1).length)
const disabledUsers = computed(() => tableData.value.filter(u => u.status === 0).length)
const adminUsers = computed(() => tableData.value.filter(u => u.role?.roleId <= 2).length)

const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 0 ? 'even-row' : 'odd-row'
}

const loadData = async () => {
  loading.value = true
  try {
    const [userRes, roleRes] = await Promise.all([getUserList(), getRoleList()])
    tableData.value = userRes.data || []
    roleList.value = roleRes.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增用户'
  Object.assign(form, {
    userId: null,
    username: '',
    nickname: '',
    password: '',
    email: '',
    phone: '',
    roleId: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  const auth = useAuthGuard()

  // UserID 鉴权检查
  if (!auth.canEditUser(row.userId)) {
    ElMessage.error('您没有权限编辑该用户，请联系超级管理员')
    return
  }

  // 敏感操作二次确认（编辑自己以外的用户时）
  if (!auth.isSelfOperation(row.userId)) {
    const confirmed = await auth.confirmSensitiveOperation(
      `您正在编辑用户 "${row.username}" 的信息，确认继续？`
    )
    if (!confirmed) return
    auth.logSensitiveOperation('编辑用户', { targetUserId: row.userId, targetUsername: row.username })
  }

  isEdit.value = true
  dialogTitle.value = '编辑用户'
  Object.assign(form, {
    userId: row.userId,
    username: row.username,
    nickname: row.nickname,
    email: row.email,
    phone: row.phone,
    roleId: row.role?.roleId,
    status: row.status
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  const auth = useAuthGuard()

  // UserID 鉴权检查
  if (!auth.canDeleteUser(row.userId)) {
    if (auth.isSelfOperation(row.userId)) {
      ElMessage.error('不能删除自己的账户')
    } else {
      ElMessage.error('您没有权限删除用户，请联系超级管理员')
    }
    return
  }

  // 敏感操作二次确认
  const confirmed = await auth.confirmSensitiveOperation(
    `确定要删除用户 "${row.username}" 吗？此操作不可恢复！`
  )
  if (!confirmed) return

  // 记录操作日志
  auth.logSensitiveOperation('删除用户', { targetUserId: row.userId, targetUsername: row.username })

  ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    confirmButtonClass: 'confirm-btn-danger'
  }).then(async () => {
    try {
      await deleteUser(row.userId)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 构造提交数据，把 roleId 转换为 role 对象格式
        const submitData = {
          ...form,
          role: form.roleId ? { roleId: form.roleId } : null
        }

        if (isEdit.value) {
          await updateUser(form.userId, submitData)
          ElMessage.success('用户信息更新成功')
        } else {
          await createUser(submitData)
          ElMessage.success('用户创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left h2 {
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

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}

/* 统计卡片行 */
.stats-row {
  margin-bottom: 4px;
}

.mini-stat {
  background: white;
  border-radius: 14px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.mini-stat:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.stat-icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-num {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1;
}

.stat-name {
  font-size: 12px;
  color: #64748b;
}

/* 表格卡片 */
.table-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.table-card :deep(.el-table) {
  border-radius: 16px;
}

.table-card :deep(.el-table__header th) {
  background: #f8fafc;
  font-weight: 600;
  color: #475569;
  padding: 14px 0;
  border-bottom: 2px solid #e2e8f0;
}

.table-card :deep(.el-table__body tr:hover > td) {
  background: rgba(102, 126, 234, 0.04);
}

.table-card :deep(.el-table td) {
  padding: 14px 0;
}

/* 用户单元格样式 */
.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar-mini {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-weight: 600;
  color: #1e293b;
  font-size: 14px;
}

.user-email {
  font-size: 12px;
  color: #64748b;
}

/* 角色标签 */
.role-tag {
  border-radius: 6px;
  font-weight: 500;
}

/* 状态徽章 */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.active {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-badge.inactive {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

/* 操作按钮 */
.edit-btn {
  color: #667eea;
}

.edit-btn:hover {
  color: #764ba2;
}

.delete-btn {
  color: #ef4444;
}

.delete-btn:hover {
  color: #dc2626;
}

/* 对话框样式 */
.modern-dialog :deep(.el-dialog) {
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.modern-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 16px;
  border-bottom: 1px solid #f1f5f9;
}

.modern-dialog :deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
}

.modern-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.modern-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}

.modern-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #667eea inset;
}

.modern-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #667eea inset;
}

.modern-form :deep(.el-select .el-input__wrapper) {
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}

.status-switch-wrap {
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.btn-cancel {
  padding: 10px 24px;
  border-radius: 10px;
  background: #f1f5f9;
  border: none;
  color: #64748b;
  font-weight: 500;
}

.btn-cancel:hover {
  background: #e2e8f0;
  color: #475569;
}

.btn-confirm {
  padding: 10px 28px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-confirm:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}
</style>
