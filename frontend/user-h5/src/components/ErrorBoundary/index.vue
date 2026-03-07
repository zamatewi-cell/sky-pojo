<template>
  <div v-if="hasError" class="error-boundary">
    <div class="error-content">
      <el-icon size="64" color="#f56c6c"><CircleCloseFilled /></el-icon>
      <h3>页面出现错误</h3>
      <p class="error-message">{{ errorMessage }}</p>
      <div class="error-actions">
        <el-button type="primary" @click="reload">
          <el-icon><Refresh /></el-icon>
          重新加载
        </el-button>
        <el-button @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
      </div>
    </div>
  </div>
  <slot v-else />
</template>

<script setup lang="ts">
import { onErrorCaptured, ref } from 'vue'
import { useRouter } from 'vue-router'
import { CircleCloseFilled, HomeFilled, Refresh } from '@element-plus/icons-vue'

const router = useRouter()
const hasError = ref(false)
const errorMessage = ref('')

onErrorCaptured((error: Error) => {
  hasError.value = true
  errorMessage.value = error.message || '未知错误'
  console.error('Error captured by boundary:', error)
  return false
})

const reload = () => {
  window.location.reload()
}

const goHome = () => {
  router.push('/')
}
</script>

<style scoped lang="scss">
.error-boundary {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  padding: 20px;

  .error-content {
    text-align: center;
    background: white;
    padding: 40px;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    max-width: 400px;
    width: 100%;

    h3 {
      margin: 16px 0 8px;
      font-size: 18px;
      color: #333;
    }

    .error-message {
      color: #999;
      font-size: 14px;
      margin-bottom: 24px;
      word-break: break-all;
    }

    .error-actions {
      display: flex;
      gap: 12px;
      justify-content: center;
    }
  }
}
</style>
