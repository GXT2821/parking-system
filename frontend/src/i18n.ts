import { createI18n } from 'vue-i18n'
import zh from './locales/zh.json'
import en from './locales/en.json'

// 从本地存储获取语言设置，默认中文
const savedLang = localStorage.getItem('language') || 'zh'

const i18n = createI18n({
  legacy: false, // 使用 Composition API 模式
  locale: savedLang,
  fallbackLocale: 'zh',
  messages: {
    zh,
    en
  }
})

export default i18n
