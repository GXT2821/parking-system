/// <reference types="vite/client" />

/**
 * 声明 .vue 文件的类型，让 TypeScript 能够识别和导入 Vue 单文件组件
 * '*.vue' 通配符匹配所有以 .vue 结尾的导入路径
 * DefineComponent<{}, {}, any> 表示一个 Vue 组件类型
 */
declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}
