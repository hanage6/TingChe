<template>
  <div class="car-list">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <div class="title-icon">
            <el-icon><Van /></el-icon>
          </div>
          <div class="title-text">
            <h1 class="page-title">车辆管理</h1>
            <p class="page-subtitle">管理车辆信息、公里数和保养提醒</p>
          </div>
        </div>
        <el-button type="primary" size="large" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增车辆
        </el-button>
      </div>
    </div>

    <!-- 保养提醒卡片 -->
    <div class="reminder-section" v-if="reminderList.length > 0">
      <div class="reminder-header">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <span class="reminder-title">保养提醒（{{ reminderList.length }}辆车需要保养）</span>
      </div>
      <div class="reminder-list">
        <div class="reminder-item" v-for="item in reminderList" :key="item.carId">
          <div class="car-badge">{{ item.carNumber }}</div>
          <div class="reminder-info">
            <span class="car-name">{{ item.brand }} {{ item.model }}</span>
            <span class="mileage-info">
              当前 {{ item.currentMileage }} km / 下次 {{ item.nextMaintenanceMileage }} km
            </span>
          </div>
          <div class="reminder-badge danger">
            还剩 <strong>{{ item.remainingMileage }}</strong> km
          </div>
          <el-button type="primary" size="small" @click="handleCompleteMaintenance(item)">
            完成保养
          </el-button>
        </div>
      </div>
    </div>

    <!-- 车辆列表 -->
    <div class="table-container">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="carId" label="ID" width="60" align="center" />
        <el-table-column prop="carNumber" label="车牌号" width="120">
          <template #default="{ row }">
            <div class="car-number-badge">{{ row.carNumber }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="model" label="型号" width="120" />
        <el-table-column prop="carType" label="类型" width="100" />
        <el-table-column prop="mileage" label="当前公里数" width="120" align="right">
          <template #default="{ row }">
            <span class="mileage-text">{{ row.mileage || 0 }} km</span>
          </template>
        </el-table-column>
        <el-table-column label="下次保养" width="130" align="center">
          <template #default="{ row }">
            <span v-if="row.nextMaintenanceMileage" class="maintenance-badge" :class="getMaintenanceStatusClass(row)">
              {{ getMaintenanceStatusText(row) }}
            </span>
            <span v-else class="no-maintenance">未设置</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleUpdateMileage(row)">
              更新公里数
            </el-button>
            <el-button type="success" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" class="car-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="车牌号" prop="carNumber">
          <el-input v-model="form.carNumber" placeholder="请输入车牌号" size="large" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="form.brand" placeholder="请输入品牌" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="form.model" placeholder="请输入型号" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车辆类型" prop="carType">
              <el-input v-model="form.carType" placeholder="如：轿车、SUV" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前公里数" prop="mileage">
              <el-input-number v-model="form.mileage" :min="0" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="保养间隔(km)" prop="maintenanceInterval">
              <el-input-number v-model="form.maintenanceInterval" :min="1000" :step="1000" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%" size="large">
                <el-option label="可用" :value="1" />
                <el-option label="维修中" :value="2" />
                <el-option label="已借出" :value="3" />
                <el-option label="停用" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="购买日期" prop="purchaseDate">
          <el-date-picker v-model="form.purchaseDate" type="date" placeholder="选择日期" style="width: 100%" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="large" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="large" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 更新公里数对话框 -->
    <el-dialog v-model="mileageDialogVisible" title="更新公里数" width="500px" class="mileage-dialog">
      <el-form :model="mileageForm" label-width="110px">
        <el-form-item label="当前车牌号">
          <span class="car-info-text">{{ currentCar?.carNumber }}</span>
        </el-form-item>
        <el-form-item label="当前公里数">
          <span class="car-info-text">{{ currentCar?.mileage || 0 }} km</span>
        </el-form-item>
        <el-form-item label="最新公里数">
          <el-input-number v-model="mileageForm.mileage" :min="0" style="width: 100%" size="large" />
        </el-form-item>
        <el-form-item label="备注说明">
          <el-input v-model="mileageForm.remark" type="textarea" :rows="2" placeholder="请输入更新原因（如：加油、出车归来等）" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="large" @click="mileageDialogVisible = false">取消</el-button>
        <el-button type="primary" size="large" @click="submitMileage">确认更新</el-button>
      </template>
    </el-dialog>

    <!-- 完成保养对话框 -->
    <el-dialog v-model="maintenanceDialogVisible" title="完成保养" width="500px" class="maintenance-dialog">
      <el-form :model="maintenanceForm" label-width="110px">
        <el-form-item label="车牌号">
          <span class="car-info-text">{{ currentCar?.carNumber }}</span>
        </el-form-item>
        <el-form-item label="保养时公里数">
          <el-input-number v-model="maintenanceForm.mileage" :min="0" style="width: 100%" size="large" />
        </el-form-item>
        <el-form-item label="保养备注">
          <el-input v-model="maintenanceForm.remark" type="textarea" :rows="3" placeholder="请输入保养内容说明" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="large" @click="maintenanceDialogVisible = false">取消</el-button>
        <el-button type="primary" size="large" @click="submitMaintenance">确认完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const tableData = ref([])
const reminderList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)
const currentCar = ref(null)

// 公里数更新对话框
const mileageDialogVisible = ref(false)
const mileageForm = reactive({ mileage: 0, remark: '' })

// 完成保养对话框
const maintenanceDialogVisible = ref(false)
const maintenanceForm = reactive({ mileage: 0, remark: '' })

const form = reactive({
  carId: null,
  carNumber: '',
  carType: '',
  brand: '',
  model: '',
  mileage: 0,
  maintenanceInterval: 5000,
  status: 1,
  purchaseDate: ''
})

const rules = {
  carNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }]
}

// 加载车辆列表
const loadCarData = async () => {
  try {
    const res = await request.get('/cars')
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载车辆列表失败', error)
  }
}

// 加载保养提醒
const loadReminders = async () => {
  try {
    const res = await request.get('/cars/maintenance/reminders')
    reminderList.value = res.data || []
  } catch (error) {
    console.error('加载保养提醒失败', error)
  }
}

// 保养状态样式
const getMaintenanceStatusClass = (row) => {
  if (!row.mileage || !row.nextMaintenanceMileage) return 'normal'
  const remaining = row.nextMaintenanceMileage - row.mileage
  if (remaining <= 0) return 'danger'
  if (remaining <= 1000) return 'warning'
  return 'success'
}

// 保养状态文字
const getMaintenanceStatusText = (row) => {
  if (!row.mileage || !row.nextMaintenanceMileage) return '未设置'
  const remaining = row.nextMaintenanceMileage - row.mileage
  if (remaining <= 0) return `已超${Math.abs(remaining)}km`
  return `剩${remaining}km`
}

const getStatusType = (status) => {
  const types = ['danger', 'success', 'warning', 'info']
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = ['停用', '可用', '维修中', '已借出']
  return texts[status] || '未知'
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增车辆'
  Object.assign(form, {
    carId: null,
    carNumber: '',
    carType: '',
    brand: '',
    model: '',
    mileage: 0,
    maintenanceInterval: 5000,
    status: 1,
    purchaseDate: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑车辆'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await request.put(`/cars/${form.carId}`, form)
        ElMessage.success('更新成功')
      } else {
        await request.post('/cars', form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      loadCarData()
      loadReminders()
    } catch (error) {
      ElMessage.error('操作失败')
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除车辆 ${row.carNumber}？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/cars/${row.carId}`)
      ElMessage.success('删除成功')
      loadCarData()
      loadReminders()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleUpdateMileage = (row) => {
  currentCar.value = row
  mileageForm.mileage = row.mileage || 0
  mileageForm.remark = ''
  mileageDialogVisible.value = true
}

const submitMileage = async () => {
  try {
    await request.post(`/cars/${currentCar.value.carId}/update-mileage`, mileageForm)
    ElMessage.success('公里数更新成功')
    mileageDialogVisible.value = false
    loadCarData()
    loadReminders()
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const handleCompleteMaintenance = (item) => {
  currentCar.value = item
  maintenanceForm.mileage = item.currentMileage
  maintenanceForm.remark = ''
  maintenanceDialogVisible.value = true
}

const submitMaintenance = async () => {
  try {
    await request.post(`/cars/${currentCar.value.carId}/complete-maintenance`, maintenanceForm)
    ElMessage.success('保养完成，已自动更新下次保养时间')
    maintenanceDialogVisible.value = false
    loadCarData()
    loadReminders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadCarData()
  loadReminders()
})
</script>

<style scoped>
.car-list {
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

/* 保养提醒 */
.reminder-section {
  background: linear-gradient(135deg, #fff7e6 0%, #fff1f0 100%);
  border: 1px solid #ffd591;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
}

.reminder-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.warning-icon {
  font-size: 24px;
  color: #faad14;
}

.reminder-title {
  font-size: 16px;
  font-weight: 600;
  color: #d46b08;
}

.reminder-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.reminder-item {
  background: white;
  border-radius: 8px;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.car-badge {
  background: #667eea;
  color: white;
  padding: 4px 12px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 13px;
}

.reminder-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.car-name {
  font-weight: 600;
  color: #1e293b;
}

.mileage-info {
  font-size: 12px;
  color: #64748b;
}

.reminder-badge.danger {
  background: #fff1f0;
  color: #cf1322;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
}

.table-container {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.car-number-badge {
  background: #f1f5f9;
  padding: 4px 10px;
  border-radius: 4px;
  font-family: monospace;
  font-weight: 600;
  color: #475569;
}

.mileage-text {
  color: #667eea;
  font-weight: 600;
  font-size: 14px;
}

.maintenance-badge {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.maintenance-badge.danger {
  background: #fff1f0;
  color: #cf1322;
}

.maintenance-badge.warning {
  background: #fff7e6;
  color: #d46b08;
}

.maintenance-badge.success {
  background: #f6ffed;
  color: #52c41a;
}

.no-maintenance {
  color: #94a3b8;
  font-size: 12px;
}

.car-info-text {
  font-size: 14px;
  color: #475569;
  font-weight: 600;
}

.car-dialog :deep(.el-dialog__header),
.mileage-dialog :deep(.el-dialog__header),
.maintenance-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.car-dialog :deep(.el-dialog__title),
.mileage-dialog :deep(.el-dialog__title),
.maintenance-dialog :deep(.el-dialog__title) {
  color: white;
  font-size: 18px;
  font-weight: 600;
}
</style>
