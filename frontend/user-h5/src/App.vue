<template>
  <ErrorBoundary>
    <router-view v-slot="{ Component }">
      <keep-alive :include="['Home', 'Menu']">
        <component :is="Component" />
      </keep-alive>
    </router-view>
  </ErrorBoundary>
</template>

<script setup lang="ts">
import { ErrorBoundary } from '@/components'
</script>

<style lang="scss">
@use './styles/global.scss';
</style>
