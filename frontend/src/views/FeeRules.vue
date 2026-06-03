<script setup lang="ts">
/**
 * 收费规则页面
 * 
 * 功能说明：
 * 1. 显示当前收费规则
 * 2. 支持修改收费规则
 * 3. 显示收费说明
 */

import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'

const { t, locale } = useI18n()

// ========== 接口定义 ==========

/** 收费规则接口 */
interface FeeRule {
  id: number
  startHour: number
  endHour: number
  feePerHour: number
  description: string
}

// ========== 响应式数据 ==========

/** 收费规则列表 */
const rules = ref<FeeRule[]>([])

/** 加载状态 */
const loading = ref(false)

/** 编辑中的规则 */
const editingRule = ref<FeeRule | null>(null)

/** 保存状态 */
const saving = ref(false)

/** 提示信息 */
const message = ref('')

/** 提示类型：success-成功，error-错误 */
const messageType = ref<'success' | 'error'>('success')

// ========== 生命周期 ==========

/** 组件挂载时加载数据 */
onMounted(() => {
  loadRules()
})

// ========== 方法 ==========

/**
 * 加载收费规则
 */
const loadRules = async () => {
  loading.value = true
  try {
    const response = await fetch('/api/fee/rules')
    rules.value = await response.json()
  } catch (e) {
    console.error('加载收费规则失败:', e)
    showMessage(t('feeRules.loadFailed'), 'error')
  } finally {
    loading.value = false
  }
}

/**
 * 开始编辑规则
 */
const startEdit = (rule: FeeRule) => {
  editingRule.value = { ...rule }
}

/**
 * 取消编辑
 */
const cancelEdit = () => {
  editingRule.value = null
}

/**
 * 保存规则
 */
const saveRule = async () => {
  if (!editingRule.value) return

  // 验证输入
  if (editingRule.value.feePerHour <= 0) {
    showMessage(locale.value === 'zh' ? '费率必须大于0' : 'Fee must be greater than 0', 'error')
    return
  }

  saving.value = true
  try {
    const response = await fetch('/api/fee/rules', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(editingRule.value)
    })

    if (response.ok) {
      showMessage(t('feeRules.saveSuccess'), 'success')
      await loadRules()
      editingRule.value = null
    } else {
      showMessage(t('feeRules.saveFailed'), 'error')
    }
  } catch (e) {
    console.error('保存规则失败:', e)
    showMessage(t('feeRules.saveFailed'), 'error')
  } finally {
    saving.value = false
  }
}

/**
 * 显示提示信息
 */
const showMessage = (msg: string, type: 'success' | 'error') => {
  message.value = msg
  messageType.value = type
  setTimeout(() => {
    message.value = ''
  }, 3000)
}

/**
 * 格式化小时显示
 */
const formatHour = (hour: number) => {
  return hour.toString().padStart(2, '0') + ':00'
}
</script>

<template>
  <div class="container">
    <!-- 页面标题 -->
    <h1>{{ $t('feeRules.title') }}</h1>

    <!-- 提示信息 -->
    <div v-if="message" :class="['message', messageType]">
      {{ message }}
    </div>

    <!-- 规则说明 -->
    <div class="info-card">
      <h3>{{ locale === 'zh' ? '收费说明' : 'Fee Description' }}</h3>
      <ul>
        <li>{{ locale === 'zh' ? '系统采用分时段计费方式，不同时段费率不同' : 'Time-based billing with different rates for different periods' }}</li>
        <li>{{ locale === 'zh' ? '不足1小时按1小时计算' : 'Less than 1 hour is charged as 1 hour' }}</li>
        <li>{{ locale === 'zh' ? '跨时段停车按各时段分别计算' : 'Cross-period parking is calculated separately' }}</li>
        <li>{{ locale === 'zh' ? '费用精确到分（小数点后两位）' : 'Fee is accurate to cents (2 decimal places)' }}</li>
      </ul>
    </div>

    <!-- 加载提示 -->
    <div v-if="loading" class="loading">{{ $t('feeRules.loading') }}</div>

    <!-- 规则列表 -->
    <div v-else class="rules-list">
      <div v-for="rule in rules" :key="rule.id" class="rule-card">
        <!-- 显示模式 -->
        <div v-if="!editingRule || editingRule.id !== rule.id" class="rule-display">
          <div class="rule-info">
            <div class="rule-time">
              <span class="time-badge">{{ formatHour(rule.startHour) }}</span>
              <span class="time-separator">{{ locale === 'zh' ? '至' : 'to' }}</span>
              <span class="time-badge">{{ formatHour(rule.endHour) }}</span>
            </div>
            <div class="rule-desc">{{ rule.description }}</div>
          </div>
          <div class="rule-fee">
            <span class="fee-amount">¥{{ rule.feePerHour.toFixed(2) }}</span>
            <span class="fee-unit">{{ locale === 'zh' ? '/小时' : '/hour' }}</span>
          </div>
          <button @click="startEdit(rule)" class="edit-btn">{{ locale === 'zh' ? '修改' : 'Edit' }}</button>
        </div>

        <!-- 编辑模式 -->
        <div v-else class="rule-edit">
          <div class="edit-row">
            <label>{{ locale === 'zh' ? '开始时间：' : 'Start Time:' }}</label>
            <select v-model.number="editingRule.startHour">
              <option v-for="h in 24" :key="h-1" :value="h-1">
                {{ (h-1).toString().padStart(2, '0') }}:00
              </option>
            </select>
          </div>
          <div class="edit-row">
            <label>{{ locale === 'zh' ? '结束时间：' : 'End Time:' }}</label>
            <select v-model.number="editingRule.endHour">
              <option v-for="h in 24" :key="h-1" :value="h-1">
                {{ (h-1).toString().padStart(2, '0') }}:00
              </option>
            </select>
          </div>
          <div class="edit-row">
            <label>{{ locale === 'zh' ? '费率（元/小时）：' : 'Fee (per hour):' }}</label>
            <input 
              v-model.number="editingRule.feePerHour" 
              type="number" 
              step="0.5"
              min="0.5"
            />
          </div>
          <div class="edit-row">
            <label>{{ locale === 'zh' ? '描述：' : 'Description:' }}</label>
            <input v-model="editingRule.description" type="text" />
          </div>
          <div class="edit-actions">
            <button @click="saveRule" :disabled="saving" class="save-btn">
              {{ saving ? $t('feeRules.saving') : $t('feeRules.save') }}
            </button>
            <button @click="cancelEdit" class="cancel-btn">{{ $t('common.cancel') }}</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 费率示例 -->
    <div class="example-card">
      <h3>{{ locale === 'zh' ? '收费示例' : 'Fee Examples' }}</h3>
      <div class="example-item">
        <div class="example-scenario">{{ locale === 'zh' ? '停车 3 小时（全部在白天时段）' : '3 hours parking (all daytime)' }}</div>
        <div class="example-calc">
          {{ locale === 'zh' ? '3小时 × 5元/小时 = ' : '3 hours × 5/hour = ' }}<strong>¥15</strong>
        </div>
      </div>
      <div class="example-item">
        <div class="example-scenario">{{ locale === 'zh' ? '停车 5 小时（3小时白天 + 2小时夜间）' : '5 hours (3h day + 2h night)' }}</div>
        <div class="example-calc">
          {{ locale === 'zh' ? '3小时 × 5元/小时 + 2小时 × 3元/小时 = ' : '3h × 5/hour + 2h × 3/hour = ' }}<strong>¥21</strong>
        </div>
      </div>
      <div class="example-item">
        <div class="example-scenario">{{ locale === 'zh' ? '停车 45 分钟' : '45 minutes parking' }}</div>
        <div class="example-calc">
          {{ locale === 'zh' ? '不足1小时按1小时算 = ' : 'Less than 1 hour = 1 hour = ' }}<strong>¥5</strong>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 容器样式 */
.container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

/* 标题样式 */
h1 {
  color: #2c3e50;
  text-align: center;
  margin-bottom: 30px;
}

/* 提示信息 */
.message {
  padding: 12px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  text-align: center;
}

.message.success {
  background: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.message.error {
  background: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

/* 信息卡片 */
.info-card {
  background: #e3f2fd;
  border-left: 4px solid #2196f3;
  padding: 20px;
  border-radius: 0 8px 8px 0;
  margin-bottom: 30px;
}

.info-card h3 {
  margin-top: 0;
  color: #1565c0;
}

.info-card ul {
  margin: 0;
  padding-left: 20px;
}

.info-card li {
  margin-bottom: 8px;
  color: #333;
}

/* 加载提示 */
.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

/* 规则列表 */
.rules-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
}

.rule-card {
  background: white;
  border: 1px solid #e9ecef;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 规则显示模式 */
.rule-display {
  display: flex;
  align-items: center;
  gap: 20px;
}

.rule-info {
  flex: 1;
}

.rule-time {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.time-badge {
  background: #3498db;
  color: white;
  padding: 6px 12px;
  border-radius: 20px;
  font-weight: bold;
}

.time-separator {
  color: #666;
}

.rule-desc {
  color: #666;
  font-size: 14px;
}

.rule-fee {
  text-align: center;
}

.fee-amount {
  font-size: 28px;
  font-weight: bold;
  color: #e74c3c;
}

.fee-unit {
  font-size: 14px;
  color: #666;
}

.edit-btn {
  padding: 10px 20px;
  background: #f39c12;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
}

.edit-btn:hover {
  background: #e67e22;
}

/* 规则编辑模式 */
.rule-edit {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.edit-row {
  display: flex;
  align-items: center;
  gap: 15px;
}

.edit-row label {
  width: 120px;
  color: #333;
  font-weight: bold;
}

.edit-row select,
.edit-row input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 16px;
}

.edit-row select:focus,
.edit-row input:focus {
  outline: none;
  border-color: #3498db;
}

.edit-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 10px;
}

.save-btn {
  padding: 12px 30px;
  background: #27ae60;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}

.save-btn:hover {
  background: #229954;
}

.save-btn:disabled {
  background: #95a5a6;
  cursor: not-allowed;
}

.cancel-btn {
  padding: 12px 30px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}

.cancel-btn:hover {
  background: #7f8c8d;
}

/* 示例卡片 */
.example-card {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 12px;
  padding: 20px;
}

.example-card h3 {
  margin-top: 0;
  color: #2c3e50;
  border-bottom: 2px solid #3498db;
  padding-bottom: 10px;
}

.example-item {
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.example-item:last-child {
  border-bottom: none;
}

.example-scenario {
  color: #666;
  margin-bottom: 8px;
}

.example-calc {
  color: #333;
}

.example-calc strong {
  color: #e74c3c;
  font-size: 18px;
}
</style>
