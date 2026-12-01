import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  // 让 Vite 能编译 Vue 单文件组件（.vue）。
  plugins: [vue()],
  server: {
    // 本机前端开发地址：http://localhost:5173。
    port: 5173,
    proxy: {
      // 将前端的 /api 请求转发给 Spring Boot，浏览器无需直接配置跨域。
      '/api': 'http://localhost:8080',
    },
  },
})
