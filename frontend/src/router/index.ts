/**
 * 路由配置文件
 * 定义应用的页面路由规则
 * 
 * 页面列表：
 * - /            首页（车牌识别）
 * - /records     停车记录
 * - /fee-rules   收费规则
 */

import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  {
    path: '/',
    name: 'Recognition',
    // 使用懒加载方式导入组件，提高首屏加载速度
    component: () => import('../views/Recognition.vue'),
    meta: { title: '车牌识别' }
  },
  {
    path: '/records',
    name: 'Records',
    component: () => import('../views/Records.vue'),
    meta: { title: '停车记录' }
  },
  {
    path: '/fee-rules',
    name: 'FeeRules',
    component: () => import('../views/FeeRules.vue'),
    meta: { title: '收费规则' }
  }
]

// 创建路由实例
const router = createRouter({
  // 使用 HTML5 History 模式，URL 不会带有 # 号
  history: createWebHistory(),
  routes
})

// 路由守卫：动态设置页面标题
router.beforeEach((to, from, next) => {
  // 设置浏览器标签页标题
  document.title = `${to.meta.title || '车牌识别系统'} - 停车场管理`
  next()
})

export default router
