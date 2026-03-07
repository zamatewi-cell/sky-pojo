import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useAdminStore = defineStore('admin', () => {
  // State
  const token = ref<string>(localStorage.getItem('admin_token') || '')
  const adminInfo = ref<any>(null)
  
  // Getters
  const isLoggedIn = computed(() => !!token.value)
  
  // Actions
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('admin_token', newToken)
  }
  
  const setAdminInfo = (info: any) => {
    adminInfo.value = info
  }
  
  const logout = () => {
    token.value = ''
    adminInfo.value = null
    localStorage.removeItem('admin_token')
  }
  
  return {
    token,
    adminInfo,
    isLoggedIn,
    setToken,
    setAdminInfo,
    logout
  }
})
