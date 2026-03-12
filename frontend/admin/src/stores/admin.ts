import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

const TOKEN_KEY = 'admin_token'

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

export const useAdminStore = defineStore('admin', () => {
  // State
  const token = ref<string>(getInitialToken())
  const adminInfo = ref<any>(null)
  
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
  
  const setAdminInfo = (info: any) => {
    adminInfo.value = info
  }
  
  const logout = () => {
    token.value = ''
    adminInfo.value = null
    sessionStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(TOKEN_KEY)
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
