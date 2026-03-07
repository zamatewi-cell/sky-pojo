<template>
  <div class="infinite-scroll" ref="containerRef">
    <slot></slot>
    <div v-if="loading" class="loading-more">
      <el-icon class="loading-icon" :size="20"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    <div v-if="finished && !loading" class="no-more">
      <span>没有更多了</span>
    </div>
    <div v-if="error" class="load-error" @click="retry">
      <el-icon :size="20"><Warning /></el-icon>
      <span>加载失败，点击重试</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

interface Props {
  loading?: boolean
  finished?: boolean
  error?: boolean
  offset?: number
  immediate?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  finished: false,
  error: false,
  offset: 100,
  immediate: true
})

const emit = defineEmits<{
  load: []
  retry: []
}>()

const containerRef = ref<HTMLElement>()
let observer: IntersectionObserver | null = null

const check = () => {
  if (props.loading || props.finished || props.error) return
  emit('load')
}

const retry = () => {
  emit('retry')
}

onMounted(() => {
  if (!containerRef.value) return

  // 创建底部触发元素
  const trigger = document.createElement('div')
  trigger.className = 'scroll-trigger'
  trigger.style.height = '1px'
  containerRef.value.appendChild(trigger)

  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          check()
        }
      })
    },
    { rootMargin: `${props.offset}px` }
  )

  observer.observe(trigger)

  // 立即检查一次
  if (props.immediate) {
    check()
  }
})

onUnmounted(() => {
  observer?.disconnect()
})
</script>

<style scoped lang="scss">
.infinite-scroll {
  .loading-more,
  .no-more,
  .load-error {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 16px;
    color: #999;
    font-size: 14px;
    gap: 8px;

    .loading-icon {
      animation: spin 1s linear infinite;
    }
  }

  .load-error {
    color: #F56C6C;
    cursor: pointer;

    &:active {
      opacity: 0.8;
    }
  }

  .scroll-trigger {
    width: 100%;
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
