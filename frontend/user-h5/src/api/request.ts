import axios, { type AxiosInstance, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import router from '@/router'
import { useUserStore } from '@/store/modules/user'
import { showErrorMessage } from '@/utils/request-error'

interface ApiResponse<T = any> {
  code: number
  message?: string
  msg?: string
  data: T
}

interface RequestConfigWithSilent extends InternalAxiosRequestConfig {
  silentError?: boolean
}

const redirectToLogin = async () => {
  if (router.currentRoute.value.path !== '/login') {
    await router.push('/login')
  }
}

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

const resolveHttpErrorMessage = (status: number, payload?: ApiResponse) => {
  switch (status) {
    case 401:
      return '登录已过期，请重新登录'
    case 403:
      return '没有权限访问'
    case 404:
      return '请求的资源不存在'
    case 500:
      return '服务器内部错误'
    default:
      return payload?.message || payload?.msg || '网络错误'
  }
}

request.interceptors.response.use(
  (response: AxiosResponse): any => {
    const res = response.data as ApiResponse
    const message = res.message || res.msg || '请求失败'
    const silentError = Boolean((response.config as RequestConfigWithSilent)?.silentError)

    if (res.code !== 200) {
      showErrorMessage(message, silentError)

      if (res.code === 401) {
        const userStore = useUserStore()
        userStore.logout()
        redirectToLogin()
      }

      return Promise.reject(new Error(message))
    }

    return res
  },
  (error) => {
    const response = error?.response
    const silentError = Boolean((error?.config as RequestConfigWithSilent)?.silentError)
    const message = response
      ? resolveHttpErrorMessage(response.status, response.data as ApiResponse)
      : '网络连接失败'

    if (response?.status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      redirectToLogin()
    }

    showErrorMessage(message, silentError)
    return Promise.reject(new Error(message))
  }
)

export default request
