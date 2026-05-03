<template>
  <div class="settings-container">
    <div class="page-header fade-in">
      <h2 class="page-title">系统设置</h2>
      <p class="page-desc">配置车辆管理系统的各项参数</p>
    </div>

    <el-row :gutter="24">
      <!-- 左侧菜单 -->
      <el-col :xs="24" :lg="6">
        <div class="settings-menu scale-in">
          <div
            v-for="(item, index) in menuItems"
            :key="index"
            class="menu-item"
            :class="{ active: activeMenu === item.key }"
            @click="activeMenu = item.key"
          >
            <el-icon :size="18"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </div>
        </div>
      </el-col>

      <!-- 右侧内容区 -->
      <el-col :xs="24" :lg="18">
        <!-- 基础设置 -->
        <div v-if="activeMenu === 'basic'" class="settings-card fade-in">
          <div class="card-header">
            <h3>基础设置</h3>
          </div>
          <el-form :model="basicSettings" label-width="120px" class="settings-form">
            <el-form-item label="系统名称">
              <el-input v-model="basicSettings.systemName" placeholder="请输入系统名称" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-upload
                class="logo-uploader"
                action="#"
                :show-file-list="false"
                :auto-upload="false"
              >
                <div class="upload-area">
                  <el-icon class="upload-icon"><Upload /></el-icon>
                  <p>点击上传Logo</p>
                </div>
              </el-upload>
            </el-form-item>
            <el-form-item label="系统描述">
              <el-input
                v-model="basicSettings.systemDesc"
                type="textarea"
                :rows="3"
                placeholder="请输入系统描述"
              />
            </el-form-item>
            <el-form-item label="管理员邮箱">
              <el-input v-model="basicSettings.adminEmail" placeholder="admin@example.com" />
            </el-form-item>
            <el-form-item label="版权信息">
              <el-input v-model="basicSettings.copyright" placeholder="© 2024 车辆管理系统" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings('basic')">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 车辆设置 -->
        <div v-if="activeMenu === 'vehicle'" class="settings-card fade-in">
          <div class="card-header">
            <h3>车辆设置</h3>
          </div>
          <el-form :model="vehicleSettings" label-width="140px" class="settings-form">
            <el-form-item label="保养提醒天数">
              <el-input-number v-model="vehicleSettings.maintenanceReminder" :min="1" :max="30" />
              <span class="form-tip">天（到期前N天提醒）</span>
            </el-form-item>
            <el-form-item label="年检提醒天数">
              <el-input-number v-model="vehicleSettings.inspectionReminder" :min="1" :max="60" />
              <span class="form-tip">天</span>
            </el-form-item>
            <el-form-item label="保险提醒天数">
              <el-input-number v-model="vehicleSettings.insuranceReminder" :min="1" :max="90" />
              <span class="form-tip">天</span>
            </el-form-item>
            <el-form-item label="里程保养阈值">
              <el-input-number v-model="vehicleSettings.mileageThreshold" :min="1000" :step="1000" />
              <span class="form-tip">公里</span>
            </el-form-item>
            <el-form-item label="默认车辆状态">
              <el-select v-model="vehicleSettings.defaultStatus" style="width: 200px">
                <el-option label="可用" :value="1" />
                <el-option label="已占用" :value="2" />
                <el-option label="维修中" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings('vehicle')">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 调度设置 -->
        <div v-if="activeMenu === 'dispatch'" class="settings-card fade-in">
          <div class="card-header">
            <h3>调度设置</h3>
          </div>
          <el-form :model="dispatchSettings" label-width="140px" class="settings-form">
            <el-form-item label="是否需要审批">
              <el-switch v-model="dispatchSettings.needApproval" />
              <span class="form-tip">开启后调度申请需要管理员审批</span>
            </el-form-item>
            <el-form-item label="审批超时时间">
              <el-input-number v-model="dispatchSettings.approvalTimeout" :min="1" :max="72" />
              <span class="form-tip">小时（超时自动拒绝）</span>
            </el-form-item>
            <el-form-item label="最大提前预约">
              <el-input-number v-model="dispatchSettings.maxAdvanceDays" :min="1" :max="30" />
              <span class="form-tip">天</span>
            </el-form-item>
            <el-form-item label="取消预约时限">
              <el-input-number v-model="dispatchSettings.cancelDeadline" :min="1" :max="24" />
              <span class="form-tip">小时（用车前N小时可取消）</span>
            </el-form-item>
            <el-form-item label="自动派单">
              <el-switch v-model="dispatchSettings.autoDispatch" />
              <span class="form-tip">开启后系统自动分配车辆</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings('dispatch')">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 通知设置 -->
        <div v-if="activeMenu === 'notification'" class="settings-card fade-in">
          <div class="card-header">
            <h3>通知设置</h3>
          </div>
          <el-form :model="notificationSettings" label-width="140px" class="settings-form">
            <el-form-item label="邮件通知">
              <el-switch v-model="notificationSettings.emailEnabled" />
              <span class="form-tip">接收邮件提醒</span>
            </el-form-item>
            <el-form-item label="短信通知">
              <el-switch v-model="notificationSettings.smsEnabled" />
              <span class="form-tip">接收短信提醒（需配置短信服务）</span>
            </el-form-item>
            <el-form-item label="站内通知">
              <el-switch v-model="notificationSettings.siteEnabled" />
              <span class="form-tip">系统站内消息提醒</span>
            </el-form-item>
            <el-divider content-position="left">通知类型</el-divider>
            <el-form-item label="调度审批通知">
              <el-switch v-model="notificationSettings.dispatchApproval" />
            </el-form-item>
            <el-form-item label="保养到期提醒">
              <el-switch v-model="notificationSettings.maintenanceAlert" />
            </el-form-item>
            <el-form-item label="车辆状态变更">
              <el-switch v-model="notificationSettings.vehicleStatusChange" />
            </el-form-item>
            <el-form-item label="逾期未还提醒">
              <el-switch v-model="notificationSettings.overdueAlert" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings('notification')">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 安全设置 -->
        <div v-if="activeMenu === 'security'" class="settings-card fade-in">
          <div class="card-header">
            <h3>安全设置</h3>
          </div>
          <el-form :model="securitySettings" label-width="140px" class="settings-form">
            <el-form-item label="会话超时时间">
              <el-input-number v-model="securitySettings.sessionTimeout" :min="15" :max="480" />
              <span class="form-tip">分钟</span>
            </el-form-item>
            <el-form-item label="密码最小长度">
              <el-input-number v-model="securitySettings.minPasswordLength" :min="6" :max="20" />
              <span class="form-tip">位</span>
            </el-form-item>
            <el-form-item label="密码复杂度">
              <el-checkbox-group v-model="securitySettings.passwordComplexity">
                <el-checkbox label="uppercase">大写字母</el-checkbox>
                <el-checkbox label="lowercase">小写字母</el-checkbox>
                <el-checkbox label="number">数字</el-checkbox>
                <el-checkbox label="special">特殊字符</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="登录失败锁定">
              <el-input-number v-model="securitySettings.maxLoginAttempts" :min="3" :max="10" />
              <span class="form-tip">次后锁定账户</span>
            </el-form-item>
            <el-form-item label="双因素认证">
              <el-switch v-model="securitySettings.twoFactorAuth" />
              <el-tag type="warning" effect="plain" size="small" style="margin-left: 10px">推荐开启</el-tag>
            </el-form-item>
            <el-form-item label="IP白名单">
              <el-switch v-model="securitySettings.ipWhitelistEnabled" />
              <span class="form-tip">仅允许指定IP访问系统</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings('security')">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 数据管理 -->
        <div v-if="activeMenu === 'data'" class="settings-card fade-in">
          <div class="card-header">
            <h3>数据管理</h3>
          </div>
          <div class="data-actions">
            <div class="data-action-item">
              <div class="action-info">
                <h4>数据备份</h4>
                <p>备份所有业务数据到服务器</p>
                <span class="last-time">上次备份：2024-01-15 10:30</span>
              </div>
              <el-button type="primary" @click="backupData">立即备份</el-button>
            </div>
            <div class="data-action-item">
              <div class="action-info">
                <h4>数据恢复</h4>
                <p>从历史备份文件恢复数据</p>
                <span class="last-time">保留最近7天备份</span>
              </div>
              <el-button @click="restoreData">选择备份文件</el-button>
            </div>
            <div class="data-action-item danger">
              <div class="action-info">
                <h4>清除测试数据</h4>
                <p>清除所有测试数据，保留系统配置</p>
                <el-tag type="danger" effect="plain" size="small">此操作不可逆</el-tag>
              </div>
              <el-button type="danger" @click="clearTestData">清除数据</el-button>
            </div>
            <div class="data-action-item">
              <div class="action-info">
                <h4>数据导出</h4>
                <p>导出车辆、调度、保养等数据报表</p>
                <span class="last-time">支持 Excel、PDF 格式</span>
              </div>
              <el-button @click="exportData">导出数据</el-button>
            </div>
          </div>
        </div>

        <!-- 系统信息 -->
        <div v-if="activeMenu === 'system'" class="settings-card fade-in">
          <div class="card-header">
            <h3>系统信息</h3>
          </div>
          <div class="system-info-list">
            <div class="info-item" v-for="(item, index) in systemInfo" :key="index">
              <span class="info-label">{{ item.label }}</span>
              <span class="info-value">{{ item.value }}</span>
            </div>
          </div>
          <div class="system-actions">
            <el-button @click="checkUpdate">
              <el-icon><Refresh /></el-icon>
              检查更新
            </el-button>
            <el-button @click="viewLogs">
              <el-icon><Document /></el-icon>
              查看日志
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeMenu = ref('basic')

const menuItems = [
  { key: 'basic', label: '基础设置', icon: 'Setting' },
  { key: 'vehicle', label: '车辆设置', icon: 'Van' },
  { key: 'dispatch', label: '调度设置', icon: 'Position' },
  { key: 'notification', label: '通知设置', icon: 'Bell' },
  { key: 'security', label: '安全设置', icon: 'Lock' },
  { key: 'data', label: '数据管理', icon: 'Folder' },
  { key: 'system', label: '系统信息', icon: 'Monitor' }
]

const basicSettings = reactive({
  systemName: '智能车辆管理系统',
  systemDesc: '专业的企业车辆管理解决方案，提供车辆调度、保养管理、统计分析等功能。',
  adminEmail: 'admin@example.com',
  copyright: '© 2024 智能车辆管理系统 v2.0'
})

const vehicleSettings = reactive({
  maintenanceReminder: 7,
  inspectionReminder: 15,
  insuranceReminder: 30,
  mileageThreshold: 5000,
  defaultStatus: 1
})

const dispatchSettings = reactive({
  needApproval: true,
  approvalTimeout: 24,
  maxAdvanceDays: 7,
  cancelDeadline: 2,
  autoDispatch: false
})

const notificationSettings = reactive({
  emailEnabled: true,
  smsEnabled: false,
  siteEnabled: true,
  dispatchApproval: true,
  maintenanceAlert: true,
  vehicleStatusChange: true,
  overdueAlert: true
})

const securitySettings = reactive({
  sessionTimeout: 120,
  minPasswordLength: 8,
  passwordComplexity: ['uppercase', 'lowercase', 'number'],
  maxLoginAttempts: 5,
  twoFactorAuth: false,
  ipWhitelistEnabled: false
})

const systemInfo = [
  { label: '系统版本', value: 'v2.0.0' },
  { label: '构建版本', value: '20240115' },
  { label: '运行环境', value: 'Vue 3 + Spring Boot 3.2' },
  { label: '数据库', value: 'MySQL 8.0' },
  { label: '服务器状态', value: '正常运行' },
  { label: '已运行时长', value: '45 天 12 小时' },
  { label: '总用户数', value: '128 人' },
  { label: '总车辆数', value: '41 台' },
  { label: '今日调度数', value: '15 次' },
  { label: '系统日志大小', value: '256 MB' }
]

const saveSettings = (type) => {
  ElMessage.success(`${type}设置保存成功！`)
}

const backupData = async () => {
  ElMessage.success('数据备份任务已启动，请稍候...')
  await new Promise(resolve => setTimeout(resolve, 2000))
  ElMessage.success('数据备份完成！')
}

const restoreData = () => {
  ElMessage.info('请选择要恢复的备份文件')
}

const clearTestData = () => {
  ElMessageBox.confirm(
    '确定要清除所有测试数据吗？此操作不可逆！',
    '警告',
    {
      confirmButtonText: '确定清除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(() => {
    ElMessage.success('测试数据已清除')
  })
}

const exportData = () => {
  ElMessage.success('数据导出任务已启动')
}

const checkUpdate = () => {
  ElMessage.success('当前已是最新版本')
}

const viewLogs = () => {
  ElMessage.info('日志查看功能开发中')
}
</script>

<style scoped>
.settings-container {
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

/* 左侧菜单 */
.settings-menu {
  background: white;
  border-radius: 16px;
  padding: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #475569;
  font-weight: 500;
}

.menu-item:hover {
  background: #f8fafc;
  color: #667eea;
}

.menu-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

/* 设置卡片 */
.settings-card {
  background: white;
  border-radius: 16px;
  padding: 28px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.card-header {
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

.settings-form {
  max-width: 600px;
}

.form-tip {
  color: #64748b;
  font-size: 13px;
  margin-left: 12px;
}

/* Logo上传 */
.logo-uploader :deep(.el-upload) {
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  width: 200px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.logo-uploader :deep(.el-upload:hover) {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.upload-area {
  text-align: center;
}

.upload-icon {
  font-size: 32px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-area p {
  font-size: 13px;
  color: #64748b;
  margin: 0;
}

/* 数据管理 */
.data-actions {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.data-action-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.data-action-item:hover {
  background: #f1f5f9;
}

.data-action-item.danger {
  border: 1px solid #fecaca;
  background: #fef2f2;
}

.action-info h4 {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 6px 0;
}

.action-info p {
  font-size: 13px;
  color: #64748b;
  margin: 0 0 4px 0;
}

.last-time {
  font-size: 12px;
  color: #94a3b8;
}

/* 系统信息 */
.system-info-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 14px 16px;
  background: #f8fafc;
  border-radius: 10px;
}

.info-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.info-value {
  font-size: 14px;
  color: #1e293b;
  font-weight: 600;
}

.system-actions {
  display: flex;
  gap: 12px;
}
</style>
