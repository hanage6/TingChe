<template>
  <div class="dispatch-apply">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <div class="title-icon">
            <el-icon><DocumentAdd /></el-icon>
          </div>
          <div class="title-text">
            <h1 class="page-title">调度申请</h1>
            <p class="page-subtitle">提交车辆用车申请，等待调度员审批</p>
          </div>
        </div>
        <el-button type="primary" size="large" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          新建申请
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <div class="stat-card pending">
          <div class="stat-icon">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-num">{{ pendingCount }}</span>
            <span class="stat-label">待审批</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card approved">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-num">{{ approvedCount }}</span>
            <span class="stat-label">已批准</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card rejected">
          <div class="stat-icon">
            <el-icon><CircleClose /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-num">{{ rejectedCount }}</span>
            <span class="stat-label">已拒绝</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card total">
          <div class="stat-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-num">{{ totalCount }}</span>
            <span class="stat-label">总申请数</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 申请列表 -->
    <div class="table-container">
      <div class="table-header">
        <h3>我的申请记录</h3>
        <el-button text @click="loadMyApplies">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        :empty-text="'暂无申请记录'"
      >
        <el-table-column prop="applyId" label="申请编号" width="100" align="center">
          <template #default="{ row }">
            <span class="id-badge">#{{ row.applyId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="carName" label="申请车辆" width="140">
          <template #default="{ row }">
            <div class="car-info">
              <el-icon><Van /></el-icon>
              <span>{{ row.carName || row.carNumber || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="用车时间" width="280">
          <template #default="{ row }">
            <div class="time-range">
              <div class="time-item">
                <el-icon class="time-icon"><Start /></el-icon>
                <span>{{ formatTime(row.startTime) }}</span>
              </div>
              <div class="time-item">
                <el-icon class="time-icon"><Finish /></el-icon>
                <span>{{ formatTime(row.endTime) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="目的地" width="150">
          <template #default="{ row }">
            <div class="location-tag">
              <el-icon><Location /></el-icon>
              <span>{{ row.location || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="用车缘由" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="large" effect="dark" class="status-tag">
              <el-icon v-if="row.status === 'PENDING'"><Timer /></el-icon>
              <el-icon v-else-if="row.status === 'APPROVED'"><CircleCheck /></el-icon>
              <el-icon v-else><CircleClose /></el-icon>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批信息" width="200">
          <template #default="{ row }">
            <div v-if="row.approverName" class="approve-info">
              <span class="approver">{{ row.approverName }}</span>
              <span class="approve-remark">{{ row.approveRemark || '-' }}</span>
            </div>
            <span v-else class="no-approve">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160">
          <template #default="{ row }">
            <span class="create-time">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 申请对话框 -->
    <el-dialog v-model="dialogVisible" title="提交调度申请" width="650px" class="apply-dialog">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="申请车辆" prop="carNumber">
              <el-select v-model="form.carNumber" placeholder="请选择车辆" style="width: 100%" size="large">
                <el-option v-for="car in carList" :key="car.carId" :label="car.carNumber" :value="car.carNumber" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目的地" prop="location">
              <el-input v-model="form.location" placeholder="请输入用车地点" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出车时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择出车时间" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计返回" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择返回时间" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="用车缘由" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请详细描述用车缘由" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="large" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
          <el-icon><Check /></el-icon>
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const tableData = ref([])
const carList = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  carNumber: '',
  startTime: '',
  endTime: '',
  location: '',
  reason: ''
})

const rules = {
  carNumber: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  location: [{ required: true, message: '请输入目的地', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择出车时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择返回时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入用车缘由', trigger: 'blur' }]
}

// 统计数据
const pendingCount = computed(() => tableData.value.filter(t => t.status === 'PENDING').length)
const approvedCount = computed(() => tableData.value.filter(t => t.status === 'APPROVED').length)
const rejectedCount = computed(() => tableData.value.filter(t => t.status === 'REJECTED').length)
const totalCount = computed(() => tableData.value.length)

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

const getStatusType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待审批', APPROVED: '已批准', REJECTED: '已拒绝' }
  return map[status] || status
}

const loadMyApplies = async () => {
  try {
    const userId = userStore.userInfo?.userId
    const res = await request.get(`/dispatch-apply/my/${userId}`)
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载申请列表失败', error)
  }
}

const loadCars = async () => {
  try {
    const res = await request.get('/cars')
    carList.value = res.data || []
  } catch (error) {
    console.error('加载车辆列表失败', error)
  }
}

const handleAdd = () => {
  form.value = { carNumber: '', startTime: '', endTime: '', location: '', reason: '' }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      await request.post('/dispatch-apply', {
        carName: form.value.carNumber,
        startTime: form.value.startTime,
        endTime: form.value.endTime,
        location: form.value.location,
        reason: form.value.reason,
        applyUserId: userStore.userInfo?.userId,
        applyUsername: userStore.userInfo?.username
      })
      ElMessage.success('申请提交成功，等待调度员审批')
      dialogVisible.value = false
      loadMyApplies()
    } catch (error) {
      ElMessage.error('提交失败，请重试')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  loadMyApplies()
  loadCars()
})
</script>

<style scoped>
.dispatch-apply {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  color: white;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.title-icon {
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.title-text .page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 4px 0;
}

.title-text .page-subtitle {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

.add-btn {
  background: white;
  color: #667eea;
  border: none;
  font-weight: 600;
  padding: 0 24px;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.stat-card.pending .stat-icon { background: #fef3c7; color: #f59e0b; }
.stat-card.approved .stat-icon { background: #d1fae5; color: #10b981; }
.stat-card.rejected .stat-icon { background: #fee2e2; color: #ef4444; }
.stat-card.total .stat-icon { background: #dbeafe; color: #3b82f6; }

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
  margin-top: 4px;
}

.table-container {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.id-badge {
  background: #f1f5f9;
  padding: 4px 10px;
  border-radius: 4px;
  font-family: monospace;
  color: #475569;
  font-weight: 600;
}

.car-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #475569;
}

.time-range {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.time-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #475569;
}

.time-icon {
  color: #667eea;
}

.location-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #475569;
}

.status-tag {
  border-radius: 20px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px !important;
}

.approve-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.approver {
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
}

.approve-remark {
  font-size: 12px;
  color: #64748b;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.no-approve {
  color: #cbd5e1;
}

.create-time {
  font-size: 13px;
  color: #64748b;
}

.apply-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.apply-dialog :deep(.el-dialog__title) {
  color: white;
  font-size: 18px;
  font-weight: 600;
}
</style>
