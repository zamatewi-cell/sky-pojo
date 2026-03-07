import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    port: 5175
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return
          if (id.includes('node_modules/echarts') || id.includes('node_modules\\echarts\\')) {
            return 'echarts'
          }
          if (id.includes('node_modules/@element-plus/icons-vue') || id.includes('node_modules\\@element-plus\\icons-vue\\')) {
            return 'element-plus-icons'
          }
          if (id.includes('node_modules/element-plus') || id.includes('node_modules\\element-plus\\')) {
            return 'element-plus'
          }
          if (
            id.includes('node_modules/vue-router') ||
            id.includes('node_modules\\vue-router\\') ||
            id.includes('node_modules/pinia') ||
            id.includes('node_modules\\pinia\\') ||
            id.includes('node_modules/vue/') ||
            id.includes('node_modules\\vue\\')
          ) {
            return 'vue-stack'
          }
          return 'vendor'
        }
      }
    }
  }
})
