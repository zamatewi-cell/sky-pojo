import axios, { type AxiosInstance, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import router from '@/router'
import { useMerchantStore } from '@/stores/merchant'
import { showErrorMessage } from '@/utils/request-error'

export interface ApiResponse<T = any> {
  code: number
  message?: string
  msg?: string
  data: T
}

interface RequestConfigWithSilent extends InternalAxiosRequestConfig {
  silentError?: boolean
}

type RequestInstance = Omit<AxiosInstance, 'get' | 'post' | 'put' | 'delete'> & {
  get<T = any>(url: string, config?: any): Promise<ApiResponse<T>>
  post<T = any>(url: string, data?: any, config?: any): Promise<ApiResponse<T>>
  put<T = any>(url: string, data?: any, config?: any): Promise<ApiResponse<T>>
  delete<T = any>(url: string, config?: any): Promise<ApiResponse<T>>
}

const redirectToLogin = async () => {
  if (router.currentRoute.value.path !== '/login') {
    await router.push('/login')
  }
}

const axiosInstance: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

axiosInstance.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const merchantStore = useMerchantStore()
    if (merchantStore.token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${merchantStore.token}`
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

axiosInstance.interceptors.response.use(
  ((response: AxiosResponse) => {
    const res = response.data as ApiResponse
    const message = res.message || res.msg || '请求失败'
    const silentError = Boolean((response.config as RequestConfigWithSilent)?.silentError)

    if (res.code !== 200) {
      showErrorMessage(message, silentError)
      if (res.code === 401) {
        const merchantStore = useMerchantStore()
        merchantStore.logout()
        redirectToLogin()
      }
      return Promise.reject(new Error(message))
    }

    return res
  }) as any,
  (error) => {
    const response = error?.response
    const silentError = Boolean((error?.config as RequestConfigWithSilent)?.silentError)
    const message = response
      ? resolveHttpErrorMessage(response.status, response.data as ApiResponse)
      : '网络连接失败'

    if (response?.status === 401) {
      const merchantStore = useMerchantStore()
      merchantStore.logout()
      redirectToLogin()
    }

    showErrorMessage(message, silentError)
    return Promise.reject(new Error(message))
  }
)

const request = axiosInstance as RequestInstance
export default request
