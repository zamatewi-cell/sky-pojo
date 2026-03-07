import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useMerchantStore = defineStore('merchant', () => {
  // State
  const token = ref<string>(localStorage.getItem('merchant_token') || '')
  const merchantInfo = ref<any>(null)
  
  // Getters
  const isLoggedIn = computed(() => !!token.value)
  
  // Actions
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('merchant_token', newToken)
  }
  
  const setMerchantInfo = (info: any) => {
    merchantInfo.value = info
  }
  
  const logout = () => {
    token.value = ''
    merchantInfo.value = null
    localStorage.removeItem('merchant_token')
  }
  
  return {
    token,
    merchantInfo,
    isLoggedIn,
    setToken,
    setMerchantInfo,
    logout
  }
})
