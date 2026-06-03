<script setup lang="ts">
/**
 * 车牌识别页面
 * 
 * 功能说明：
 * 1. 上传车牌图片
 * 2. 调用后端 API 识别车牌
 * 3. 显示识别结果
 * 4. 支持车辆进场/出场操作
 */

import { ref } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

// ========== 响应式数据 ==========

/** 选中的文件对象 */
const selectedFile = ref<File | null>(null)

/** 图片预览 URL */
const previewUrl = ref('')

/** 加载状态 */
const loading = ref(false)

/** 识别结果 */
const result = ref<Record<string, any> | null>(null)

/** 错误信息 */
const error = ref('')

/** 操作模式：entry-进场，exit-出场 */
const mode = ref<'entry' | 'exit'>('entry')

/** 手动输入的车牌号（出场时可手动输入） */
const manualPlate = ref('')

/** 文件输入框引用 */
const fileInput = ref<HTMLInputElement | null>(null)

// ========== 方法 ==========

/**
 * 处理文件选择事件
 * 当用户选择图片文件后，生成预览 URL
 */
const handleFileSelect = (event: Event) => {
  const input = event.target as HTMLInputElement
  if (input.files && input.files[0]) {
    selectedFile.value = input.files[0]
    // 创建图片预览 URL
    previewUrl.value = URL.createObjectURL(input.files[0])
    // 清空之前的结果
    result.value = null
    error.value = ''
  }
}

/**
 * 提交进场请求
 * 上传图片到后端进行车牌识别和进场登记
 */
const handleEntry = async () => {
  if (!selectedFile.value) {
    error.value = t('recognition.selectImage')
    return
  }

  loading.value = true
  error.value = ''
  result.value = null

  try {
    // 创建 FormData 对象，用于文件上传
    const formData = new FormData()
    formData.append('image', selectedFile.value)

    // 调用后端进场接口
    const response = await fetch('/api/parking/entry', {
      method: 'POST',
      body: formData
    })

    const data = await response.json()
    result.value = data

    if (!data.success) {
      error.value = data.message
    }
  } catch (e) {
    error.value = t('recognition.requestFailed')
    console.error('进场请求失败:', e)
  } finally {
    loading.value = false
  }
}

/**
 * 提交出场请求
 * 上传图片或手动输入车牌号进行出场处理
 */
const handleExit = async () => {
  if (!selectedFile.value && !manualPlate.value) {
    error.value = t('recognition.selectImageOrInput')
    return
  }

  loading.value = true
  error.value = ''
  result.value = null

  try {
    // 创建 FormData 对象
    const formData = new FormData()

    // 如果有图片，添加到 FormData
    if (selectedFile.value) {
      formData.append('image', selectedFile.value)
    }

    // 如果手动输入了车牌号，添加到 FormData
    if (manualPlate.value) {
      formData.append('plateNumber', manualPlate.value)
    }

    // 调用后端出场接口
    const response = await fetch('/api/parking/exit', {
      method: 'POST',
      body: formData
    })

    const data = await response.json()
    result.value = data

    if (!data.success) {
      error.value = data.message
    }
  } catch (e) {
    error.value = t('recognition.requestFailed')
    console.error('出场请求失败:', e)
  } finally {
    loading.value = false
  }
}

/**
 * 重置表单
 * 清空所有输入和结果
 */
const resetForm = () => {
  selectedFile.value = null
  previewUrl.value = ''
  result.value = null
  error.value = ''
  manualPlate.value = ''
  
  // 重置文件输入框
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}
</script>

<template>
  <div class="container">
    <!-- 页面标题 -->
    <h1>{{ $t('recognition.title') }}</h1>

    <!-- 模式切换 -->
    <div class="mode-switch">
      <button 
        :class="['mode-btn', { active: mode === 'entry' }]"
        @click="mode = 'entry'; resetForm()"
      >
        {{ $t('recognition.entry') }}
      </button>
      <button 
        :class="['mode-btn', { active: mode === 'exit' }]"
        @click="mode = 'exit'; resetForm()"
      >
        {{ $t('recognition.exit') }}
      </button>
    </div>

    <!-- 上传区域 -->
    <div class="upload-section">
      <h3>{{ mode === 'entry' ? $t('recognition.uploadEntry') : $t('recognition.uploadExit') }}</h3>
      
      <!-- 文件选择框 -->
      <input 
        type="file" 
        accept="image/*" 
        @change="handleFileSelect"
        ref="fileInput"
        class="file-input"
      />

      <!-- 图片预览 -->
      <div v-if="previewUrl" class="preview">
        <img :src="previewUrl" alt="车牌预览" />
      </div>
    </div>

    <!-- 出场模式：手动输入车牌号 -->
    <div v-if="mode === 'exit'" class="manual-input">
      <h3>{{ $t('recognition.manualInput') }}</h3>
      <input 
        v-model="manualPlate" 
        type="text" 
        :placeholder="$t('recognition.placeholder')"
        class="plate-input"
      />
    </div>

    <!-- 操作按钮 -->
    <div class="actions">
      <button 
        v-if="mode === 'entry'"
        @click="handleEntry" 
        :disabled="loading || !selectedFile"
        class="submit-btn"
      >
        {{ loading ? $t('recognition.recognizing') : $t('recognition.confirmEntry') }}
      </button>
      <button 
        v-else
        @click="handleExit" 
        :disabled="loading || (!selectedFile && !manualPlate)"
        class="submit-btn exit"
      >
        {{ loading ? $t('recognition.processing') : $t('recognition.confirmExit') }}
      </button>
      <button @click="resetForm" class="reset-btn">{{ $t('recognition.reset') }}</button>
    </div>

    <!-- 错误提示 -->
    <div v-if="error" class="error-message">
      {{ error }}
    </div>

    <!-- 识别结果 -->
    <div v-if="result" class="result-card">
      <h3>{{ result.success ? $t('recognition.success') : $t('recognition.failed') }}</h3>
      
      <!-- 进场结果 -->
      <div v-if="mode === 'entry' && result.success" class="result-content">
        <div class="result-item">
          <span class="label">{{ $t('recognition.plateNumber') }}：</span>
          <span class="value highlight">{{ result.plateNumber }}</span>
        </div>
        <div class="result-item">
          <span class="label">{{ $t('recognition.entryTime') }}：</span>
          <span class="value">{{ result.entryTime }}</span>
        </div>
        <div class="result-item">
          <span class="label">{{ $t('recognition.recordId') }}：</span>
          <span class="value">{{ result.recordId }}</span>
        </div>
      </div>

      <!-- 出场结果 -->
      <div v-if="mode === 'exit' && result.success" class="result-content">
        <div class="result-item">
          <span class="label">{{ $t('recognition.plateNumber') }}：</span>
          <span class="value highlight">{{ result.plateNumber }}</span>
        </div>
        <div class="result-item">
          <span class="label">{{ $t('recognition.entryTime') }}：</span>
          <span class="value">{{ result.entryTime }}</span>
        </div>
        <div class="result-item">
          <span class="label">{{ $t('recognition.exitTime') }}：</span>
          <span class="value">{{ result.exitTime }}</span>
        </div>
        <div class="result-item">
          <span class="label">{{ $t('recognition.duration') }}：</span>
          <span class="value">{{ result.duration }}</span>
        </div>
        <div class="result-item fee">
          <span class="label">{{ $t('recognition.fee') }}：</span>
          <span class="value highlight">¥{{ result.fee?.toFixed(2) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 容器样式 */
.container {
  padding: 20px;
  max-width: 600px;
  margin: 0 auto;
}

/* 标题样式 */
h1 {
  color: #2c3e50;
  text-align: center;
  margin-bottom: 30px;
}

/* 模式切换按钮 */
.mode-switch {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.mode-btn {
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

.mode-btn.active {
  background: #3498db;
  color: white;
}

.mode-btn:hover {
  opacity: 0.9;
}

/* 上传区域 */
.upload-section {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.upload-section h3 {
  margin-top: 0;
  color: #333;
}

.file-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
}

/* 图片预览 */
.preview {
  margin-top: 15px;
  text-align: center;
}

.preview img {
  max-width: 100%;
  max-height: 200px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 手动输入区域 */
.manual-input {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.manual-input h3 {
  margin-top: 0;
  color: #333;
}

.plate-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  box-sizing: border-box;
}

.plate-input:focus {
  outline: none;
  border-color: #3498db;
}

/* 操作按钮 */
.actions {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.submit-btn {
  flex: 2;
  padding: 14px;
  background: #27ae60;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.submit-btn.exit {
  background: #e74c3c;
}

.submit-btn:hover {
  opacity: 0.9;
}

.submit-btn:disabled {
  background: #95a5a6;
  cursor: not-allowed;
}

.reset-btn {
  flex: 1;
  padding: 14px;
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

/* 错误提示 */
.error-message {
  background: #fadbd8;
  color: #e74c3c;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 20px;
}

/* 结果卡片 */
.result-card {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 20px;
}

.result-card h3 {
  margin-top: 0;
  color: #2c3e50;
  border-bottom: 2px solid #3498db;
  padding-bottom: 10px;
}

.result-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.result-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}

.result-item:last-child {
  border-bottom: none;
}

.result-item .label {
  color: #666;
  font-weight: bold;
}

.result-item .value {
  color: #333;
}

.result-item .value.highlight {
  color: #3498db;
  font-size: 18px;
  font-weight: bold;
}

.result-item.fee {
  margin-top: 10px;
  padding-top: 15px;
  border-top: 2px solid #3498db;
}

.result-item.fee .value.highlight {
  color: #e74c3c;
  font-size: 24px;
}
</style>
