<template>
  <div class="maintenance-list">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <div class="title-icon">
            <el-icon><Tools /></el-icon>
          </div>
          <div class="title-text">
            <h1 class="page-title">保养管理</h1>
            <p class="page-subtitle">管理车辆保养记录，自动更新保养提醒</p>
          </div>
        </div>
        <el-button type="primary" size="large" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增保养记录
        </el-button>
      </div>
    </div>

    <!-- 保养提醒卡片 -->
    <div class="reminder-section" v-if="reminderList.length > 0">
      <div class="reminder-header">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <span class="reminder-title">需要保养的车辆（共{{ reminderList.length }}辆）</span>
      </div>
      <div class="reminder-list">
        <div class="reminder-item" v-for="item in reminderList" :key="item.carId">
          <div class="car-badge">{{ item.carNumber }}</div>
          <div class="reminder-info">
            <span class="car-name">{{ item.brand }} {{ item.model }}</span>
            <span class="mileage-info">
              当前: {{ item.currentMileage }} km / 下次: {{ item.nextMaintenanceMileage }} km
            </span>
          </div>
          <div class="reminder-badge danger">
            剩余: <strong>{{ item.remainingMileage }}</strong> km
          </div>
          <el-button type="primary" size="small" @click="quickAddMaintenance(item)">
            记录保养
          </el-button>
        </div>
      </div>
    </div>

    <!-- 查询条件 -->
    <div class="search-container">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="选择车辆">
          <el-select v-model="searchForm.carId" placeholder="全部车辆" style="width: 200px" clearable filterable>
            <el-option label="全部车辆" :value="null" />
            <el-option v-for="car in carList" :key="car.carId" :label="car.carNumber" :value="car.carId" />
          </el-select>
        </el-form-item>
        <el-form-item label="保养类型">
          <el-select v-model="searchForm.maintenanceType" placeholder="全部类型" style="width: 150px" clearable>
            <el-option label="全部类型" value="" />
            <el-option label="常规保养" value="常规保养" />
            <el-option label="机油更换" value="机油更换" />
            <el-option label="轮胎更换" value="轮胎更换" />
            <el-option label="刹车片更换" value="刹车片更换" />
            <el-option label="刹车保养" value="刹车保养" />
            <el-option label="大修" value="大修" />
          </el-select>
        </el-form-item>
        <el-form-item label="保养日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 280px"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 保养记录列表 -->
    <div class="table-container">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="maintenanceId" label="ID" width="60" align="center" />
        <el-table-column label="车辆" width="120">
          <template #default="{ row }">
            <div class="car-number-badge">{{ row.car?.carNumber || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceType" label="保养类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.maintenanceType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceContent" label="保养内容" min-width="180" show-overflow-tooltip />
        <el-table-column prop="serviceProvider" label="服务商" width="140" show-overflow-tooltip />
        <el-table-column prop="cost" label="总费用" width="100" align="right">
          <template #default="{ row }">
            <span class="cost-text">¥{{ row.cost || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceDate" label="保养日期" width="120" align="center" />
        <el-table-column prop="mileage" label="保养里程" width="120" align="right">
          <template #default="{ row }">
            <span class="mileage-text">{{ row.mileage || '-' }} km</span>
          </template>
        </el-table-column>
        <el-table-column prop="nextMaintenanceDate" label="下次保养" width="120" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" class="maintenance-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="选择车辆" prop="carId">
          <el-select v-model="form.carId" placeholder="请选择车辆" style="width: 100%" size="large" filterable>
            <el-option v-for="car in carList" :key="car.carId" :label="car.carNumber" :value="car.carId" />
          </el-select>
        </el-form-item>
        <el-form-item label="保养类型" prop="maintenanceType">
          <el-select v-model="form.maintenanceType" placeholder="请选择保养类型" style="width: 100%" size="large">
            <el-option label="常规保养" value="常规保养" />
            <el-option label="机油更换" value="机油更换" />
            <el-option label="轮胎更换" value="轮胎更换" />
            <el-option label="刹车片更换" value="刹车片更换" />
            <el-option label="刹车保养" value="刹车保养" />
            <el-option label="空调保养" value="空调保养" />
            <el-option label="发动机检修" value="发动机检修" />
            <el-option label="变速箱保养" value="变速箱保养" />
            <el-option label="电池更换" value="电池更换" />
            <el-option label="喷漆修复" value="喷漆修复" />
            <el-option label="内饰清洁" value="内饰清洁" />
            <el-option label="大修" value="大修" />
          </el-select>
        </el-form-item>
        <el-form-item label="保养时公里数" prop="mileage">
          <el-input-number v-model="form.mileage" :min="0" style="width: 100%" size="large" />
        </el-form-item>
        <el-form-item label="保养内容" prop="maintenanceContent">
          <el-input v-model="form.maintenanceContent" type="textarea" :rows="3" placeholder="请输入保养详细内容" size="large" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总费用(元)" prop="cost">
              <el-input-number v-model="form.cost" :min="0" :precision="2" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保养日期" prop="maintenanceDate">
              <el-date-picker v-model="form.maintenanceDate" type="date" placeholder="选择日期" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="配件费(元)" prop="costParts">
              <el-input-number v-model="form.costParts" :min="0" :precision="2" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工时费(元)" prop="costLabor">
              <el-input-number v-model="form.costLabor" :min="0" :precision="2" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="服务商" prop="serviceProvider">
          <el-select v-model="form.serviceProvider" placeholder="请选择或输入服务商" style="width: 100%" size="large" allow-create>
            <el-option label="4S店官方服务中心" value="4S店官方服务中心" />
            <el-option label="途虎养车" value="途虎养车" />
            <el-option label="天猫养车" value="天猫养车" />
            <el-option label="京东京车会" value="京东京车会" />
            <el-option label="附近汽修厂" value="附近汽修厂" />
            <el-option label="品牌专修店" value="品牌专修店" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="联系人姓名" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="联系电话" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="下次保养日期" prop="nextMaintenanceDate">
              <el-date-picker v-model="form.nextMaintenanceDate" type="date" placeholder="选择日期" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次保养公里" prop="nextMaintenanceMileage">
              <el-input-number v-model="form.nextMaintenanceMileage" :min="0" style="width: 100%" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="其他备注信息" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="large" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="large" @click="handleSubmit">保存记录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

const tableData = ref([])
const carList = ref([])
const reminderList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)

// 查询表单
const searchForm = reactive({
  carId: null,
  maintenanceType: '',
  dateRange: []
})

const form = reactive({
  maintenanceId: null,
  carId: null,
  maintenanceType: '',
  maintenanceContent: '',
  cost: 0,
  costParts: 0,
  costLabor: 0,
  maintenanceDate: '',
  mileage: 0,
  serviceProvider: '',
  contactPerson: '',
  contactPhone: '',
  nextMaintenanceDate: '',
  nextMaintenanceMileage: 0,
  status: 1,
  remark: ''
})

const rules = {
  carId: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  maintenanceType: [{ required: true, message: '请输入保养类型', trigger: 'blur' }],
  mileage: [{ required: true, message: '请输入保养时公里数', trigger: 'blur' }]
}

// 加载保养记录（支持查询参数）
const loadMaintenanceData = async (params = {}) => {
  try {
    const res = await request.get('/maintenances', { params })
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载保养记录失败', error)
  }
}

// 查询
const handleSearch = () => {
  const params = {}
  if (searchForm.carId) {
    params.carId = searchForm.carId
  }
  if (searchForm.maintenanceType) {
    params.maintenanceType = searchForm.maintenanceType
  }
  if (searchForm.dateRange && searchForm.dateRange.length === 2) {
    params.startDate = searchForm.dateRange[0]
    params.endDate = searchForm.dateRange[1]
  }
  loadMaintenanceData(params)
}

// 重置
const handleReset = () => {
  searchForm.carId = null
  searchForm.maintenanceType = ''
  searchForm.dateRange = []
  loadMaintenanceData()
}

// 加载车辆列表
const loadCars = async () => {
  try {
    const res = await request.get('/cars')
    carList.value = res.data || []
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

// 快速添加保养记录
const quickAddMaintenance = (item) => {
  isEdit.value = false
  dialogTitle.value = '记录保养'
  Object.assign(form, {
    maintenanceId: null,
    carId: item.carId,
    maintenanceType: '常规保养',
    maintenanceContent: '',
    cost: 0,
    costParts: 0,
    costLabor: 0,
    maintenanceDate: new Date(),
    mileage: item.currentMileage,
    serviceProvider: '',
    contactPerson: '',
    contactPhone: '',
    nextMaintenanceDate: '',
    nextMaintenanceMileage: item.currentMileage + 5000,
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增保养记录'
  Object.assign(form, {
    maintenanceId: null,
    carId: null,
    maintenanceType: '',
    maintenanceContent: '',
    cost: 0,
    costParts: 0,
    costLabor: 0,
    maintenanceDate: new Date(),
    mileage: 0,
    serviceProvider: '',
    contactPerson: '',
    contactPhone: '',
    nextMaintenanceDate: '',
    nextMaintenanceMileage: 0,
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑保养记录'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 日期格式化
const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      // 构建提交数据，确保日期格式正确
      const submitData = {
        ...form,
        maintenanceDate: formatDate(form.maintenanceDate),
        nextMaintenanceDate: formatDate(form.nextMaintenanceDate) || null
      }

      console.log('提交的数据:', submitData)

      if (isEdit.value) {
        await request.put(`/maintenances/${form.maintenanceId}`, submitData)
        ElMessage.success('更新成功')
      } else {
        await request.post('/maintenances', submitData)

        // 同时更新车辆的保养提醒里程
        if (form.carId && form.mileage) {
          try {
            await request.post(`/cars/${form.carId}/complete-maintenance`, {
              mileage: form.mileage,
              remark: form.maintenanceContent
            })
          } catch (e) {
            console.log('更新车辆保养里程失败，不影响保存', e)
          }
        }
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      loadMaintenanceData()
      loadReminders()
    } catch (error) {
      console.error('保存错误详情:', error)
      ElMessage.error('操作失败')
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除这条保养记录？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/maintenances/${row.maintenanceId}`)
      ElMessage.success('删除成功')
      loadMaintenanceData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadMaintenanceData()
  loadCars()
  loadReminders()
})
</script>

<style scoped>
.maintenance-list {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

/* 查询表单 */
.search-container {
  background: white;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-form {
  margin: 0;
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
  background: #f59e0b;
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

.cost-text {
  color: #52c41a;
  font-weight: 600;
}

.mileage-text {
  color: #667eea;
  font-weight: 600;
}

.maintenance-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.maintenance-dialog :deep(.el-dialog__title) {
  color: white;
  font-size: 18px;
  font-weight: 600;
}
</style>
