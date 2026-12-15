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
        if (payload.traceId) {
          sessionStorage.setItem('therp:traceId', payload.traceId)
        }
        return payload.data as never
      }
      const error = new Error(payload.msg || '请求失败') as Error & { code?: number }
      error.code = payload.code
      return Promise.reject(error)
    }
    return response.data as never
  },
  (error) => {
    const original = error.config as (AxiosRequestConfig & { _retry?: boolean }) | undefined
    if (error.response?.status === 401
      && original
      // 每个请求最多重放一次，避免刷新成功后仍返回 401 时形成重试循环
      && !original._retry
      && !isRefreshRequest(original)) {
      original._retry = true
      return tryRefresh().then((refreshed) => {
        if (refreshed) {
          return http.request(original)
        }
        clearSessionAndRedirect()
        return Promise.reject(new Error(error.response?.data?.msg || '登录已失效，请重新登录'))
      })
    }
    if (error.response?.status === 401) {
      clearSessionAndRedirect()
    }
    const message = error.response?.data?.msg || error.message || '网络异常'
    return Promise.reject(new Error(message))
  },
)

/**
 * 并发 401 单飞刷新令牌：所有失败请求共享同一个 Promise，避免重复刷新导致旧令牌互相覆盖。
 */
let refreshing: Promise<boolean> | null = null

function isRefreshRequest(config: AxiosRequestConfig): boolean {
  return Boolean(config.url?.includes('/therp-auth/refresh'))
}

function clearSessionAndRedirect() {
  localStorage.removeItem(AUTH_STORAGE_KEY)
  if (location.hash !== '#/login') {
    location.hash = '#/login'
  }
}

/**
 * 执行令牌刷新；无论成功或失败都在 finally 释放单飞状态，使下一次登录失效仍可重新刷新。
 */
async function tryRefresh(): Promise<boolean> {
  if (!refreshing) {
    refreshing = (async () => {
      const session = readSession()
      if (!session?.refreshToken) {
        return false
      }
      try {
        const response = await axios.post<ApiResult<AuthSession>>('/therp-auth/refresh', {
          refreshToken: session.refreshToken,
        })
        if (response.data.code !== 200 || !response.data.data) {
          return false
        }
        const next = { ...response.data.data, savedAt: Date.now() }
        localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(next))
        return true
      } catch {
        return false
      }
    })().finally(() => {
      refreshing = null
    })
  }
  return refreshing
}

export function request<T>(config: AxiosRequestConfig): Promise<T> {
  return http.request(config) as Promise<T>
}

export function download(config: AxiosRequestConfig): Promise<Blob> {
  return http.request({ ...config, responseType: 'blob' }) as Promise<Blob>
}
