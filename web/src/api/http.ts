import axios, { type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { AUTH_STORAGE_KEY } from '@/constants/auth'
import type { ApiResult, AuthSession } from '@/types/api'

const http = axios.create({
  baseURL: '/',
  timeout: 30_000,
})

function readSession(): AuthSession | null {
  const raw = localStorage.getItem(AUTH_STORAGE_KEY)
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw) as AuthSession
  } catch {
    localStorage.removeItem(AUTH_STORAGE_KEY)
    return null
  }
}

http.interceptors.request.use((config) => {
  const session = readSession()
  if (session?.accessToken) {
    const header = session.tokenHeader || 'Authorization'
    const prefix = session.tokenPrefix || 'Bearer'
    config.headers[header] = `${prefix} ${session.accessToken}`.trim()
  }
  return config
})

http.interceptors.response.use(
  (response: AxiosResponse) => {
    if (response.config.responseType === 'blob') {
      return response.data as never
    }
    const payload = response.data as ApiResult<unknown>
    if (payload && typeof payload === 'object' && 'code' in payload) {
      if (payload.code === 200) {
        return payload.data as never
      }
      const error = new Error(payload.msg || '请求失败') as Error & { code?: number }
      error.code = payload.code
      return Promise.reject(error)
    }
    return response.data as never
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem(AUTH_STORAGE_KEY)
      if (location.hash !== '#/login') {
        location.hash = '#/login'
      }
    }
    const message = error.response?.data?.msg || error.message || '网络异常'
    return Promise.reject(new Error(message))
  },
)

export function request<T>(config: AxiosRequestConfig): Promise<T> {
  return http.request(config) as Promise<T>
}

export function download(config: AxiosRequestConfig): Promise<Blob> {
  return http.request({ ...config, responseType: 'blob' }) as Promise<Blob>
}
