<template>
  <div class="skeleton" :style="{ width, height }">
    <div class="skeleton-content" :class="{ animated: animated }"></div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  width?: string
  height?: string
  animated?: boolean
}

withDefaults(defineProps<Props>(), {
  width: '100%',
  height: '20px',
  animated: true
})
</script>

<style scoped lang="scss">
.skeleton {
  display: inline-block;
  border-radius: 4px;
  overflow: hidden;
  background: #f0f0f0;

  .skeleton-content {
    width: 100%;
    height: 100%;
    background: linear-gradient(
      90deg,
      #f0f0f0 25%,
      #e0e0e0 50%,
      #f0f0f0 75%
    );
    background-size: 200% 100%;

    &.animated {
      animation: shimmer 1.5s infinite;
    }
  }
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style>
