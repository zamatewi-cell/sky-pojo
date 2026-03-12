import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { login as loginApi, getUserInfo } from '@/api/user'
import { useAddressStore } from '@/store/modules/address'
import type { UserLoginDTO, UserVO } from '@/types/user'

interface UserLoginResult {
  id: number
  username: string
  nickname: string
  avatar: string
  token: string
  level: number
}

const TOKEN_KEY = 'token'

const isValidToken = (value: string | null): value is string =>
  Boolean(value && value !== 'undefined' && value !== 'null')

const getInitialToken = (): string => {
  const sessionToken = sessionStorage.getItem(TOKEN_KEY)
  if (isValidToken(sessionToken)) {
    return sessionToken
  }

  const legacyToken = localStorage.getItem(TOKEN_KEY)
  if (isValidToken(legacyToken)) {
    sessionStorage.setItem(TOKEN_KEY, legacyToken)
    localStorage.removeItem(TOKEN_KEY)
    return legacyToken
  }

  return ''
}

const extractApiData = <T>(payload: any): T => {
  if (!payload || typeof payload !== 'object') {
    return payload as T
  }

  if ('data' in payload) {
    const firstLayer = payload.data

    if (
      firstLayer &&
      typeof firstLayer === 'object' &&
      'data' in firstLayer &&
      ('code' in firstLayer || 'message' in firstLayer || 'msg' in firstLayer)
    ) {
      return firstLayer.data as T
    }

    return firstLayer as T
  }

  return payload as T
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getInitialToken())
  const userInfo = ref<UserVO | null>(null)

  const isLoggedIn = computed(() => !!token.value)
  const userLevel = computed(() => userInfo.value?.level || 1)

  const setToken = (newToken: string) => {
    if (!isValidToken(newToken)) {
      clearToken()
      return
    }

    token.value = newToken
    sessionStorage.setItem(TOKEN_KEY, newToken)
    localStorage.removeItem(TOKEN_KEY)
  }

  const clearToken = () => {
    const addressStore = useAddressStore()
    token.value = ''
    userInfo.value = null
    sessionStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(TOKEN_KEY)
    addressStore.clearAddressCache()
  }

  const login = async (loginDTO: UserLoginDTO) => {
    const res = await loginApi(loginDTO)
    const loginData = extractApiData<UserLoginResult>(res)

    if (!loginData?.token) {
      throw new Error('登录返回异常，请重试')
    }

    setToken(loginData.token)
    userInfo.value = {
      id: loginData.id,
      username: loginData.username,
      nickname: loginData.nickname,
      avatar: loginData.avatar,
      level: loginData.level
    } as UserVO

    return loginData
  }

  const fetchUserInfo = async () => {
    if (!token.value) return null

    try {
      const res = await getUserInfo()
      const currentUser = extractApiData<UserVO>(res)
      userInfo.value = currentUser
      return currentUser
    } catch (error) {
      clearToken()
      throw error
    }
  }

  const logout = () => {
    clearToken()
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    userLevel,
    login,
    fetchUserInfo,
    logout,
    setToken,
    clearToken
  }
})
