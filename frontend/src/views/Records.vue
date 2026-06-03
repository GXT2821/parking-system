<script setup lang="ts">
/**
 * 停车记录页面
 * 
 * 功能说明：
 * 1. 显示所有停车记录
 * 2. 支持按车牌号搜索
 * 3. 显示当前在场车辆
 * 4. 显示统计数据（今日收入、在场车辆数等）
 */

import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'

const { t, locale } = useI18n()

// ========== 接口定义 ==========

/** 停车记录接口 */
interface ParkingRecord {
  id: number
  plateNumber: string
  entryTime: string
  exitTime: string | null
  durationMinutes: number | null
  fee: number | null
  status: string
}

/** 统计数据接口 */
interface Statistics {
  parkedCount: number
  todayIncome: number
  totalIncome: number
  totalRecords: number
}

// ========== 响应式数据 ==========

/** 所有停车记录 */
const records = ref<ParkingRecord[]>([])

/** 统计数据 */
const stats = ref<Statistics>({
  parkedCount: 0,
  todayIncome: 0,
  totalIncome: 0,
  totalRecords: 0
})

/** 搜索关键词（车牌号） */
const searchKeyword = ref('')

/** 当前显示的标签页：all-全部，parked-在场 */
const activeTab = ref<'all' | 'parked'>('all')

/** 加载状态 */
const loading = ref(false)

// ========== 生命周期 ==========

/** 组件挂载时加载数据 */
onMounted(() => {
  loadRecords()
  loadStats()
})

// ========== 方法 ==========

/**
 * 加载停车记录
 */
const loadRecords = async () => {
  loading.value = true
  try {
    const url = activeTab.value === 'parked' ? '/api/parking/parked' : '/api/parking/records'
    const response = await fetch(url)
    records.value = await response.json()
  } catch (e) {
    console.error('加载记录失败:', e)
  } finally {
    loading.value = false
  }
}

/**
 * 加载统计数据
 */
const loadStats = async () => {
  try {
    const response = await fetch('/api/parking/stats')
    stats.value = await response.json()
  } catch (e) {
    console.error('加载统计数据失败:', e)
  }
}

/**
 * 搜索车牌号
 */
const searchRecords = async () => {
  if (!searchKeyword.value.trim()) {
    loadRecords()
    return
  }

  loading.value = true
  try {
    const response = await fetch(`/api/parking/search?plateNumber=${encodeURIComponent(searchKeyword.value)}`)
    records.value = await response.json()
  } catch (e) {
    console.error('搜索失败:', e)
  } finally {
    loading.value = false
  }
}

/**
 * 切换标签页
 */
const switchTab = (tab: 'all' | 'parked') => {
  activeTab.value = tab
  searchKeyword.value = ''
  loadRecords()
}

/**
 * 格式化时间显示
 */
const formatTime = (timeStr: string | null) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleString(locale.value === 'zh' ? 'zh-CN' : 'en-US')
}

/**
 * 格式化时长显示
 */
const formatDuration = (minutes: number | null) => {
  if (!minutes) return '-'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (locale.value === 'zh') {
    return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`
  }
  return hours > 0 ? `${hours}h ${mins}m` : `${mins}m`
}

/**
 * 获取状态文本
 */
const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'PARKED': t('records.parking'),
    'PAID': locale.value === 'zh' ? '已缴费' : 'Paid',
    'EXITED': t('records.completed')
  }
  return statusMap[status] || status
}

/**
 * 获取状态样式类名
 */
const getStatusClass = (status: string) => {
  return status.toLowerCase()
}
</script>

<template>
  <div class="container">
    <!-- 页面标题 -->
    <h1>{{ $t('records.title') }}</h1>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-number">{{ stats.parkedCount }}</div>
        <div class="stat-label">{{ locale === 'zh' ? '在场车辆' : 'Parked' }}</div>
      </div>
      <div class="stat-card income">
        <div class="stat-number">¥{{ stats.todayIncome.toFixed(2) }}</div>
        <div class="stat-label">{{ locale === 'zh' ? '今日收入' : 'Today Income' }}</div>
      </div>
      <div class="stat-card total">
        <div class="stat-number">¥{{ stats.totalIncome.toFixed(2) }}</div>
        <div class="stat-label">{{ locale === 'zh' ? '总收入' : 'Total Income' }}</div>
      </div>
      <div class="stat-card records">
        <div class="stat-number">{{ stats.totalRecords }}</div>
        <div class="stat-label">{{ locale === 'zh' ? '总记录' : 'Total Records' }}</div>
      </div>
    </div>

    <!-- 标签页切换 -->
    <div class="tabs">
      <button 
        :class="['tab-btn', { active: activeTab === 'all' }]"
        @click="switchTab('all')"
      >
        {{ locale === 'zh' ? '全部记录' : 'All Records' }}
      </button>
      <button 
        :class="['tab-btn', { active: activeTab === 'parked' }]"
        @click="switchTab('parked')"
      >
        {{ locale === 'zh' ? '在场车辆' : 'Parked Vehicles' }}
      </button>
    </div>

    <!-- 搜索框 -->
    <div class="search-box">
      <input 
        v-model="searchKeyword"
        type="text"
        :placeholder="locale === 'zh' ? '输入车牌号搜索...' : 'Search by plate number...'"
        @keyup.enter="searchRecords"
      />
      <button @click="searchRecords" class="search-btn">{{ locale === 'zh' ? '搜索' : 'Search' }}</button>
      <button @click="searchKeyword = ''; loadRecords()" class="reset-btn">{{ $t('recognition.reset') }}</button>
    </div>

    <!-- 加载提示 -->
    <div v-if="loading" class="loading">{{ $t('records.loading') }}</div>

    <!-- 记录列表 -->
    <div v-else-if="records.length > 0" class="records-list">
      <div v-for="record in records" :key="record.id" class="record-card">
        <div class="record-header">
          <span class="plate-number">{{ record.plateNumber }}</span>
          <span :class="['status', getStatusClass(record.status)]">
            {{ getStatusText(record.status) }}
          </span>
        </div>
        <div class="record-body">
          <div class="record-item">
            <span class="label">{{ $t('records.entryTime') }}：</span>
            <span class="value">{{ formatTime(record.entryTime) }}</span>
          </div>
          <div v-if="record.exitTime" class="record-item">
            <span class="label">{{ $t('records.exitTime') }}：</span>
            <span class="value">{{ formatTime(record.exitTime) }}</span>
          </div>
          <div v-if="record.durationMinutes" class="record-item">
            <span class="label">{{ $t('records.duration') }}：</span>
            <span class="value">{{ formatDuration(record.durationMinutes) }}</span>
          </div>
          <div v-if="record.fee" class="record-item fee">
            <span class="label">{{ $t('records.fee') }}：</span>
            <span class="value">¥{{ record.fee.toFixed(2) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty">
      {{ $t('records.noRecords') }}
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

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  margin-bottom: 30px;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 12px;
  text-align: center;
}

.stat-card.income {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card.total {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-card.records {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

/* 标签页 */
.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.tab-btn {
  flex: 1;
  padding: 12px;
  border: 2px solid #3498db;
  background: white;
  color: #3498db;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.tab-btn.active {
  background: #3498db;
  color: white;
}

.tab-btn:hover {
  opacity: 0.9;
}

/* 搜索框 */
.search-box {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-box input {
  flex: 1;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 16px;
}

.search-box input:focus {
  outline: none;
  border-color: #3498db;
}

.search-btn {
  padding: 12px 24px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}

.search-btn:hover {
  background: #2980b9;
}

.reset-btn {
  padding: 12px 24px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}

.reset-btn:hover {
  background: #7f8c8d;
}

/* 加载提示 */
.loading {
  text-align: center;
  padding: 40px;
  color: #666;
  font-size: 16px;
}

/* 记录列表 */
.records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-card {
  background: white;
  border: 1px solid #e9ecef;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.plate-number {
  font-size: 20px;
  font-weight: bold;
  color: #2c3e50;
}

.status {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
}

.status.parked {
  background: #fff3cd;
  color: #856404;
}

.status.paid {
  background: #d1ecf1;
  color: #0c5460;
}

.status.exited {
  background: #d4edda;
  color: #155724;
}

.record-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.record-item {
  display: flex;
  justify-content: space-between;
}

.record-item .label {
  color: #666;
}

.record-item .value {
  color: #333;
}

.record-item.fee .value {
  color: #e74c3c;
  font-weight: bold;
  font-size: 18px;
}

/* 空状态 */
.empty {
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 16px;
}

/* 响应式布局 */
@media (max-width: 600px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
