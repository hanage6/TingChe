<template>
  <div class="role-list">
    <!-- 页面标题 -->
    <div class="page-header fade-in">
      <div class="header-left">
        <h2 class="page-title">角色管理</h2>
        <p class="page-desc">管理系统角色和权限配置</p>
      </div>
      <div class="header-right">
        <el-button class="btn-primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          <span>新增角色</span>
        </el-button>
      </div>
    </div>

    <!-- 角色卡片列表 -->
    <el-row :gutter="24" class="role-cards-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="role in roleList" :key="role.roleId">
        <div class="role-card scale-in" :class="{ disabled: role.status !== 1 }">
          <div class="role-header">
            <div class="role-icon" :style="{ background: getRoleColor(role.roleCode) }">
              <el-icon><component :is="getRoleIcon(role.roleCode)" /></el-icon>
            </div>
            <el-switch
              v-model="role.status"
              :active-value="1"
              :inactive-value="0"
              @change="toggleStatus(role)"
              size="small"
            />
          </div>
          <div class="role-info">
            <h3 class="role-name">{{ role.roleName }}</h3>
            <p class="role-code">{{ role.roleCode }}</p>
            <p class="role-desc">{{ role.description }}</p>
          </div>
          <div class="role-footer">
            <div class="user-count">
              <el-icon><User /></el-icon>
              <span>{{ getUserCountByRole(role.roleId) }} 位用户</span>
            </div>
            <div class="role-actions">
              <el-button type="primary" link size="small" @click="handleEdit(role)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(role)" v-if="role.roleCode !== 'SUPER_ADMIN'">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="520px"
      class="modern-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" class="modern-form">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色编码" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" class="btn-cancel">取消</el-button>
          <el-button class="btn-confirm" @click="handleSubmit">确认提交</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, createRole, updateRole, deleteRole } from '@/api'
import { getUserList } from '@/api'

const roleList = ref([])
const userList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  roleId: null,
  roleName: '',
  roleCode: '',
  description: '',
  status: 1
})

const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const roleColors = {
  SUPER_ADMIN: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  ADMIN: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  CAR_ADMIN: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  DISPATCHER: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
  USER: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
}

const roleIcons = {
  SUPER_ADMIN: 'Crown',
  ADMIN: 'Key',
  CAR_ADMIN: 'Van',
  DISPATCHER: 'Position',
  USER: 'User'
}

const getRoleColor = (code) => roleColors[code] || roleColors.USER
const getRoleIcon = (code) => roleIcons[code] || 'User'

const getUserCountByRole = (roleId) => {
  return userList.value.filter(u => u.role?.roleId === roleId).length
}

const loadData = async () => {
  try {
    const [roleRes, userRes] = await Promise.all([getRoleList(), getUserList()])
    roleList.value = roleRes.data || []
    userList.value = userRes.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    roleId: null,
    roleName: '',
    roleCode: '',
    description: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (role) => {
  isEdit.value = true
  Object.assign(form, {
    roleId: role.roleId,
    roleName: role.roleName,
    roleCode: role.roleCode,
    description: role.description,
    status: role.status
  })
  dialogVisible.value = true
}

const toggleStatus = async (role) => {
  try {
    await updateRole(role.roleId, role)
    ElMessage.success(role.status === 1 ? '角色已启用' : '角色已禁用')
  } catch (error) {
    role.status = role.status === 1 ? 0 : 1
  }
}

const handleDelete = (role) => {
  const userCount = getUserCountByRole(role.roleId)
  const message = userCount > 0
    ? `该角色下有 ${userCount} 位用户，确定要删除吗？`
    : `确定要删除角色 "${role.roleName}" 吗？`

  ElMessageBox.confirm(message, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRole(role.roleId)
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
      try {
        if (isEdit.value) {
          await updateRole(form.roleId, form)
          ElMessage.success('角色更新成功')
        } else {
          await createRole(form)
          ElMessage.success('角色创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.role-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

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

.role-cards-row {
  margin-top: 8px;
}

.role-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.role-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  border-color: rgba(102, 126, 234, 0.2);
}

.role-card.disabled {
  opacity: 0.6;
}

.role-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.role-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.role-info {
  margin-bottom: 20px;
}

.role-name {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 6px 0;
}

.role-code {
  font-size: 13px;
  color: #667eea;
  font-weight: 600;
  margin: 0 0 8px 0;
  background: rgba(102, 126, 234, 0.1);
  display: inline-block;
  padding: 4px 10px;
  border-radius: 6px;
}

.role-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0;
  line-height: 1.5;
}

.role-footer {
  border-top: 1px solid #f1f5f9;
  padding-top: 16px;
}

.user-count {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
  margin-bottom: 12px;
}

.role-actions {
  display: flex;
  gap: 8px;
}

.role-actions .el-button {
  flex: 1;
  justify-content: center;
}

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
