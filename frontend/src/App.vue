<script setup lang="ts">
/**
 * 应用根组件
 * 
 * 功能说明：
 * 1. 显示顶部导航栏
 * 2. 语言切换功能
 * 3. 使用 router-view 渲染页面
 */
import { useI18n } from 'vue-i18n'

const { locale } = useI18n()

const toggleLanguage = () => {
  locale.value = locale.value === 'zh' ? 'en' : 'zh'
  localStorage.setItem('language', locale.value)
}
</script>

<template>
  <div id="app">
    <!-- 顶部导航栏 -->
    <nav class="navbar">
      <div class="nav-brand">{{ $t('recognition.title') }}</div>
      <div class="nav-links">
        <router-link to="/" class="nav-link">{{ $t('nav.home') }}</router-link>
        <router-link to="/records" class="nav-link">{{ $t('nav.records') }}</router-link>
        <router-link to="/fee-rules" class="nav-link">{{ $t('nav.feeRules') }}</router-link>
      </div>
      <div class="nav-right">
        <button class="lang-btn" @click="toggleLanguage">
          {{ locale === 'zh' ? 'EN' : '中文' }}
        </button>
      </div>
    </nav>

    <!-- 页面内容 -->
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
/* 导航栏样式 */
.navbar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 15px 30px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.nav-brand {
  font-size: 24px;
  font-weight: bold;
  margin-right: 50px;
}

.nav-links {
  display: flex;
  gap: 20px;
  flex: 1;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 6px;
  transition: background 0.3s;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.2);
}

.nav-link.router-link-active {
  background: rgba(255, 255, 255, 0.3);
}

.nav-right {
  margin-left: auto;
}

.lang-btn {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.4);
  padding: 6px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.lang-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 主内容区域 */
.main-content {
  min-height: calc(100vh - 70px);
  background: #f5f5f5;
}
</style>
