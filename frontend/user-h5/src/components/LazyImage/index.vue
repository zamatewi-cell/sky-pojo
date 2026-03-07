<template>
  <div class="lazy-image" :style="{ width, height }">
    <img
      v-if="loaded"
      :src="src"
      :alt="alt"
      @load="onLoad"
      @error="onError"
    />
    <div v-else class="placeholder" :style="{ backgroundColor: placeholderColor }">
      <el-icon v-if="loading" class="loading-icon" :size="iconSize"><Loading /></el-icon>
      <el-icon v-else-if="error" class="error-icon" :size="iconSize"><Picture /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

interface Props {
  src: string
  alt?: string
  width?: string
  height?: string
  placeholderColor?: string
  iconSize?: number
  threshold?: number
}

const props = withDefaults(defineProps<Props>(), {
  alt: '',
  width: '100%',
  height: '100%',
  placeholderColor: '#f0f0f0',
  iconSize: 24,
  threshold: 0.1
})

const loaded = ref(false)
const loading = ref(true)
const error = ref(false)
let observer: IntersectionObserver | null = null

const onLoad = () => {
  loading.value = false
}

const onError = () => {
  loading.value = false
  error.value = true
}

const loadImage = () => {
  const img = new Image()
  img.src = props.src
  img.onload = () => {
    loaded.value = true
    loading.value = false
  }
  img.onerror = () => {
    loading.value = false
    error.value = true
  }
}

onMounted(() => {
  const element = document.querySelector('.lazy-image')
  if (!element) return

  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          loadImage()
          observer?.unobserve(entry.target)
        }
      })
    },
    { threshold: props.threshold }
  )

  observer.observe(element)
})

onUnmounted(() => {
  observer?.disconnect()
})
</script>

<style scoped lang="scss">
.lazy-image {
  position: relative;
  overflow: hidden;
  border-radius: 4px;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    animation: fadeIn 0.3s ease;
  }

  .placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;

    .loading-icon {
      color: #ccc;
      animation: spin 1s linear infinite;
    }

    .error-icon {
      color: #999;
    }
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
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
