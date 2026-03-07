import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        api: 'modern',
        silenceDeprecations: ['legacy-js-api'],
        additionalData: `@use "@/styles/variables.scss" as *;`
      }
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return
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
