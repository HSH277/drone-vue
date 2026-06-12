import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      // 将 /api 请求代理到后端 8080 端口，避免浏览器 CORS 限制
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
