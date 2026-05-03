<template>
  <div class="ai-advice-card" v-if="advice">
    <div class="ai-header">
      <div class="ai-icon">
        <el-icon :size="20"><MagicStick /></el-icon>
      </div>
      <div class="ai-title">
        <span>AI 智能审批建议</span>
        <el-tag
          :type="riskType"
          size="small"
          effect="dark"
          class="risk-tag"
        >
          {{ riskLabel }}
        </el-tag>
      </div>
    </div>

    <div class="ai-content">
      <div class="advice-section">
        <div class="section-label">分析摘要</div>
        <div class="section-text">{{ advice.summary }}</div>
      </div>

      <div class="advice-section">
        <div class="section-label">详细建议</div>
        <div class="section-text">{{ advice.advice }}</div>
      </div>

      <div class="warning-tags" v-if="hasWarnings">
        <el-tag v-if="advice.hasMaintenanceWarning" type="danger" effect="light" size="small">
          <el-icon><Warning /></el-icon>
          保养预警
        </el-tag>
        <el-tag v-if="advice.hasFrequencyWarning" type="warning" effect="light" size="small">
          <el-icon><Warning /></el-icon>
          用车频繁
        </el-tag>
        <el-tag v-if="advice.hasConflictWarning" type="info" effect="light" size="small">
          <el-icon><Warning /></el-icon>
          时间冲突
        </el-tag>
      </div>

      <div class="suggested-action" v-if="advice.suggestedAction">
        <el-icon><Pointer /></el-icon>
        <span>{{ advice.suggestedAction }}</span>
      </div>
    </div>
  </div>

  <div class="ai-advice-card loading" v-else-if="loading">
    <div class="ai-header">
      <div class="ai-icon spinning">
        <el-icon :size="20"><Loading /></el-icon>
      </div>
      <div class="ai-title">
        <span>AI 正在分析中...</span>
      </div>
    </div>
    <div class="loading-dots">
      <span></span><span></span><span></span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  advice: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const riskType = computed(() => {
  const level = props.advice?.riskLevel
  if (level === 'HIGH') return 'danger'
  if (level === 'MEDIUM') return 'warning'
  return 'success'
})

const riskLabel = computed(() => {
  const level = props.advice?.riskLevel
  if (level === 'HIGH') return '高风险'
  if (level === 'MEDIUM') return '中风险'
  return '低风险'
})

const hasWarnings = computed(() => {
  return props.advice?.hasMaintenanceWarning ||
         props.advice?.hasFrequencyWarning ||
         props.advice?.hasConflictWarning
})
</script>

<style scoped>
.ai-advice-card {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border: 1px solid #bae6fd;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.ai-advice-card.loading {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-color: #e2e8f0;
}

.ai-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.ai-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.ai-icon.spinning {
  animation: spin 1.5s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.ai-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

.risk-tag {
  font-size: 11px;
  border-radius: 4px;
}

.ai-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.advice-section {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 8px;
  padding: 10px 12px;
}

.section-label {
  font-size: 11px;
  color: #64748b;
  font-weight: 600;
  margin-bottom: 4px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.section-text {
  font-size: 13px;
  color: #334155;
  line-height: 1.6;
}

.warning-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.warning-tags .el-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border-radius: 6px;
}

.suggested-action {
  display: flex;
  align-items: center;
  gap: 6px;
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  padding: 10px 12px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: #1e40af;
}

.loading-dots {
  display: flex;
  gap: 6px;
  justify-content: center;
  padding: 20px 0;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #94a3b8;
  animation: bounce 1.4s ease-in-out infinite both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
</style>
