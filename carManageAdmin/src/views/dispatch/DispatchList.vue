<template>
  <div class="dispatch-manage">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <div class="title-icon">
            <el-icon><DocumentChecked /></el-icon>
          </div>
          <div class="title-text">
            <h1 class="page-title">调度管理</h1>
            <p class="page-subtitle">审批车辆调度申请，管理用车安排</p>
          </div>
        </div>
        <div class="header-actions">
          <el-button size="large" @click="loadAllApplies">
            <el-icon><Refresh /></el-icon>
            刷新列表
          </el-button>
        </div>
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
        <h3>调度申请列表</h3>
        <el-radio-group v-model="statusFilter" size="large" @change="filterData">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="PENDING">待审批</el-radio-button>
          <el-radio-button value="APPROVED">已批准</el-radio-button>
          <el-radio-button value="REJECTED">已拒绝</el-radio-button>
        </el-radio-group>
      </div>

      <el-table
        :data="filteredData"
        style="width: 100%"
        stripe
        :empty-text="'暂无申请记录'"
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="applyId" label="申请编号" width="100" align="center">
          <template #default="{ row }">
            <span class="id-badge">#{{ row.applyId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="applyUsername" label="申请人" width="120">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ row.applyUsername?.charAt(0).toUpperCase() }}
              </el-avatar>
              <span class="username">{{ row.applyUsername }}</span>
            </div>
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
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <div v-if="row.status === 'PENDING'" class="action-buttons">
              <el-button type="success" size="large" @click="handleApprove(row)" class="approve-btn">
                <el-icon><Check /></el-icon>
                批准
              </el-button>
              <el-button type="danger" size="large" @click="handleReject(row)" class="reject-btn">
                <el-icon><Close /></el-icon>
                拒绝
              </el-button>
            </div>
            <div v-else class="completed-badge">
              <span class="completed-text">
                <el-icon><SuccessFilled /></el-icon>
                已处理
              </span>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 审批对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" class="approve-dialog">
      <div class="approve-dialog-body">
        <div class="left-panel">
          <div class="apply-summary" v-if="currentRow">
            <p><strong>申请人：</strong>{{ currentRow.applyUsername }}</p>
            <p><strong>申请车辆：</strong>{{ currentRow.carName }}</p>
            <p><strong>用车缘由：</strong>{{ currentRow.reason }}</p>
          </div>
          <el-form :model="form" label-width="80px">
            <el-form-item label="审批意见">
              <el-input
                v-model="form.remark"
                type="textarea"
                :rows="4"
                :placeholder="actionType === 'approve' ? '请输入批准意见（选填）' : '请输入拒绝理由'"
                size="large"
              />
            </el-form-item>
          </el-form>
        </div>
        <div class="right-panel">
          <AiAdviceCard :advice="aiAdvice" :loading="aiLoading" />
        </div>
      </div>
      <template #footer>
        <el-button size="large" @click="dialogVisible = false">取消</el-button>
        <el-button :type="actionType === 'approve' ? 'success' : 'danger'" size="large" @click="submitApprove" :loading="submitting">
          <el-icon v-if="actionType === 'approve'"><Check /></el-icon>
          <el-icon v-else><Close /></el-icon>
          {{ actionType === 'approve' ? '批准申请' : '拒绝申请' }}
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
import { getDispatchAdvice } from '@/api'
import AiAdviceCard from '@/components/AiAdviceCard.vue'

const userStore = useUserStore()
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const actionType = ref('approve')
const currentRow = ref(null)
const submitting = ref(false)
const statusFilter = ref('')

const form = ref({
  remark: '',
  approverName: ''
})

const aiAdvice = ref(null)
const aiLoading = ref(false)

// 统计数据
const pendingCount = computed(() => tableData.value.filter(t => t.status === 'PENDING').length)
const approvedCount = computed(() => tableData.value.filter(t => t.status === 'APPROVED').length)
const rejectedCount = computed(() => tableData.value.filter(t => t.status === 'REJECTED').length)
const totalCount = computed(() => tableData.value.length)

// 筛选后的数据
const filteredData = computed(() => {
  if (!statusFilter.value) return tableData.value
  return tableData.value.filter(t => t.status === statusFilter.value)
})

const tableRowClassName = ({ row }) => {
  return row.status === 'PENDING' ? 'pending-row' : ''
}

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

const filterData = () => {
  // 筛选逻辑由 computed 处理
}

const loadAllApplies = async () => {
  try {
    const res = await request.get('/dispatch-apply')
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载申请列表失败', error)
  }
}

const loadAiAdvice = async (applyId) => {
  aiLoading.value = true
  aiAdvice.value = null
  try {
    const res = await getDispatchAdvice(applyId)
    aiAdvice.value = res.data
  } catch (error) {
    console.error('获取AI建议失败', error)
    aiAdvice.value = {
      summary: '暂无法获取AI分析',
      advice: '请根据申请人提供的信息和车辆状态自行判断。',
      riskLevel: 'LOW',
      suggestedAction: '建议结合实际情况审批'
    }
  } finally {
    aiLoading.value = false
  }
}

const handleApprove = (row) => {
  actionType.value = 'approve'
  dialogTitle.value = '批准调度申请'
  currentRow.value = row
  form.value = { remark: '', approverName: userStore.userInfo?.username }
  aiAdvice.value = null
  dialogVisible.value = true
  loadAiAdvice(row.applyId)
}

const handleReject = (row) => {
  actionType.value = 'reject'
  dialogTitle.value = '拒绝调度申请'
  currentRow.value = row
  form.value = { remark: '', approverName: userStore.userInfo?.username }
  aiAdvice.value = null
  dialogVisible.value = true
  loadAiAdvice(row.applyId)
}

const submitApprove = async () => {
  submitting.value = true
  try {
    if (actionType.value === 'approve') {
      await request.post(`/dispatch-apply/approve/${currentRow.value.applyId}`, form.value)
      ElMessage.success('申请已批准')
    } else {
      await request.post(`/dispatch-apply/reject/${currentRow.value.applyId}`, form.value)
      ElMessage.success('申请已拒绝')
    }
    dialogVisible.value = false
    loadAllApplies()
  } catch (error) {
    ElMessage.error('操作失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadAllApplies()
})
</script>

<style scoped>
.dispatch-manage {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  color: white;
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.3);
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

.header-actions :deep(.el-button) {
  background: white;
  color: #10b981;
  border: none;
  font-weight: 600;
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

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

.username {
  color: #1e293b;
  font-weight: 500;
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
  color: #10b981;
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

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.approve-btn, .reject-btn {
  border-radius: 8px;
  padding: 8px 16px;
  font-weight: 600;
}

.completed-badge {
  display: flex;
  justify-content: center;
}

.completed-text {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #64748b;
  font-size: 13px;
}

.pending-row {
  background: #fffbeb !important;
}

.apply-summary {
  background: #f8fafc;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.apply-summary p {
  margin: 8px 0;
  color: #475569;
}

.approve-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.approve-dialog :deep(.el-dialog__title) {
  color: white;
  font-size: 18px;
  font-weight: 600;
}

.approve-dialog-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.right-panel {
  width: 100%;
}
</style>
