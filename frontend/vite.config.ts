/**
 * vite.config.ts 是 Vite 构建工具的配置文件
 *
 * 作用：
 * 1. 配置开发服务器（端口、代理等）
 * 2. 配置构建选项（输出目录、压缩等）
 * 3. 注册插件（Vue、React 等框架支持）
 * 4. 配置路径别名、CSS 预处理器等
 */

// 从 vite 包中导入 defineConfig，提供 TypeScript 类型提示
import { defineConfig } from 'vite'

// 导入 Vue 3 插件，让 Vite 支持编译 .vue 单文件组件
import vue from '@vitejs/plugin-vue'

// 导出配置对象
export default defineConfig({
  // 注册插件列表
  plugins: [
    vue()  // 启用 Vue 3 单文件组件支持
  ],

  // 构建配置
  build: {
    // 输出目录：将构建产物输出到后端的静态资源目录
    // 这样 Spring Boot 可以直接提供前端页面
    outDir: '../backend/src/main/resources/static',

    // 构建前清空输出目录，删除旧的构建文件
    emptyOutDir: true
  },

  // 开发服务器配置（仅开发时生效）
  server: {
    // 开发服务器端口号
    port: 13002,

    // API 代理配置（解决跨域问题）
    // 开发时前端在 3000 端口，后端在 8080 端口，存在跨域
    // 通过代理将 /api 请求转发到后端，避免跨域
    proxy: {
      // 匹配以 /api 开头的请求
      '/api': {
        // 转发目标地址（后端服务）
        target: 'http://localhost:8080',
        // 修改请求头中的 Origin 字段，解决跨域
        changeOrigin: true
      }
    }
  }
})
