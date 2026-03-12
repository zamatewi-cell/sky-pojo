import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

const TOKEN_KEY = 'merchant_token'

const isValidToken = (value: string | null) => Boolean(value && value !== 'undefined' && value !== 'null')

const getInitialToken = () => {
  const sessionToken = sessionStorage.getItem(TOKEN_KEY)
  if (isValidToken(sessionToken)) {
    return sessionToken as string
  }

  const legacyToken = localStorage.getItem(TOKEN_KEY)
  if (isValidToken(legacyToken)) {
    sessionStorage.setItem(TOKEN_KEY, legacyToken as string)
    localStorage.removeItem(TOKEN_KEY)
    return legacyToken as string
  }

  return ''
}

export const useMerchantStore = defineStore('merchant', () => {
  // State
  const token = ref<string>(getInitialToken())
  const merchantInfo = ref<any>(null)
  
  // Getters
  const isLoggedIn = computed(() => !!token.value)
  
  // Actions
  const setToken = (newToken: string) => {
    if (!isValidToken(newToken)) {
      logout()
      return
    }

    token.value = newToken
    sessionStorage.setItem(TOKEN_KEY, newToken)
    localStorage.removeItem(TOKEN_KEY)
  }
  
  const setMerchantInfo = (info: any) => {
    merchantInfo.value = info
  }
  
  const logout = () => {
    token.value = ''
    merchantInfo.value = null
    sessionStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(TOKEN_KEY)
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
