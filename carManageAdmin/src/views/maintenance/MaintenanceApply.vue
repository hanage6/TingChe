<template>
  <div class="maintenance-apply">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <div class="title-icon">
            <el-icon><Tools /></el-icon>
          </div>
          <div class="title-text">
            <h1 class="page-title">保养记录</h1>
            <p class="page-subtitle">填写和查看车辆保养记录</p>
          </div>
        </div>
        <el-button type="primary" size="large" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          新增记录
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <div class="stat-card total">
          <div class="stat-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-num">{{ totalCount }}</span>
            <span class="stat-label">保养记录</span>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card cost">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-num">¥{{ totalCost }}</span>
            <span class="stat-label">总费用</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 记录列表 -->
    <div class="table-container">
      <div class="table-header">
        <h3>我的保养记录</h3>
        <el-button text @click="loadMyRecords">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        :empty-text="'暂无保养记录'"
      >
        <el-table-column prop="applyId" label="记录编号" width="100" align="center">
          <template #default="{ row }">
            <span class="id-badge">#{{ row.applyId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="carName" label="车辆" width="140">
          <template #default="{ row }">
            <div class="car-info">
              <el-icon><Van /></el-icon>
              <span>{{ row.carName || row.carNumber || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceType" label="保养类型" width="140">
          <template #default="{ row }">
            <el-tag type="info" size="large" effect="dark">{{ row.maintenanceType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceDate" label="保养日期" width="160">
          <template #default="{ row }">
            <div class="date-info">
              <el-icon><Calendar /></el-icon>
              <span>{{ formatDate(row.maintenanceDate) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="mileage" label="公里数" width="120">
          <template #default="{ row }">
            <span class="mileage-text">{{ row.mileage || '-' }} km</span>
          </template>
        </el-table-column>
        <el-table-column prop="cost" label="费用" width="120">
          <template #default="{ row }">
            <span class="cost-text">¥{{ row.cost || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="garage" label="修理厂" width="150">
          <template #default="{ row }">
            <div class="garage-tag">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ row.garage || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
      </el-table>
    </div>

    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" title="填写保养记录" width="650px" class="apply-dialog">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车辆" prop="carNumber">
              <el-select v-model="form.carNumber" placeholder="请选择车辆" style="width: 100%" size="large">
                <el-option v-for="car in carList" :key="car.carId" :label="car.carNumber" :value="car.carNumber" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保养类型" prop="maintenanceType">
              <el-select v-model="form.maintenanceType" placeholder="请选择" style="width: 100%" size="large">
                <el-option label="常规保养" value="常规保养" />
                <el-option label="机油更换" value="机油更换" />
                <el-option label="轮胎更换" value="轮胎更换" />
                <el-option label="刹车保养" value="刹车保养" />
                <el-option label="大修" value="大修" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="保养日期" prop="maintenanceDate">
              <el-date-picker v-model="form.maintenanceDate" type="date" placeholder="选择日期" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="修理厂" prop="garage">
              <el-input v-model="form.garage" placeholder="请输入修理厂名称" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="公里数" prop="mileage">
              <el-input-number v-model="form.mileage" :min="0" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="费用(元)" prop="cost">
              <el-input-number v-model="form.cost" :min="0" :precision="2" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入保养详细描述" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="large" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
          <el-icon><Check /></el-icon>
          保存记录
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
  maintenanceType: '',
  maintenanceDate: '',
  mileage: 0,
  cost: 0,
  garage: '',
  description: ''
})

const rules = {
  carNumber: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  maintenanceType: [{ required: true, message: '请选择保养类型', trigger: 'change' }],
  maintenanceDate: [{ required: true, message: '请选择保养日期', trigger: 'change' }]
}

// 统计数据
const totalCount = computed(() => tableData.value.length)
const totalCost = computed(() => tableData.value.reduce((sum, t) => sum + (Number(t.cost) || 0), 0).toFixed(2))

const formatDate = (date) => {
  if (!date) return '-'
  return date.replace('T', ' ').substring(0, 10)
}

const loadMyRecords = async () => {
  try {
    const userId = userStore.userInfo?.userId
    const res = await request.get(`/maintenance-apply/my/${userId}`)
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载保养记录失败', error)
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
  form.value = {
    carNumber: '',
    maintenanceType: '',
    maintenanceDate: '',
    mileage: 0,
    cost: 0,
    garage: '',
    description: ''
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      await request.post('/maintenance-apply', {
        carName: form.value.carNumber,
        maintenanceType: form.value.maintenanceType,
        maintenanceDate: form.value.maintenanceDate,
        mileage: form.value.mileage,
        cost: form.value.cost,
        garage: form.value.garage,
        description: form.value.description,
        applyUserId: userStore.userInfo?.userId,
        applyUsername: userStore.userInfo?.username
      })
      ElMessage.success('保养记录保存成功')
      dialogVisible.value = false
      loadMyRecords()
    } catch (error) {
      ElMessage.error('保存失败，请重试')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  loadMyRecords()
  loadCars()
})
</script>

<style scoped>
.maintenance-apply {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  color: white;
  box-shadow: 0 8px 24px rgba(245, 158, 11, 0.3);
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
  color: #f59e0b;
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

.stat-card.total .stat-icon { background: #dbeafe; color: #3b82f6; }
.stat-card.cost .stat-icon { background: #d1fae5; color: #10b981; }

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

.date-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #475569;
}

.mileage-text {
  color: #667eea;
  font-weight: 600;
}

.cost-text {
  color: #10b981;
  font-weight: 600;
  font-size: 15px;
}

.garage-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #475569;
}

.apply-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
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
