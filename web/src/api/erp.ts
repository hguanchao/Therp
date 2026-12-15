import { download, request } from '@/api/http'
import type { PageResult } from '@/types/api'

type Query = Record<string, unknown>
type Body = Record<string, unknown>

export const erpApi = {
  page<T>(resource: string, query: Query): Promise<PageResult<T>> {
    return request({ url: `/therp-erp/${resource}/pageList`, method: 'post', data: query })
  },
  list<T>(resource: string, query?: Query): Promise<T[]> {
    return request<PageResult<T>>({ url: `/therp-erp/${resource}/pageList`, method: 'post', data: query ?? {} })
      .then((page) => page.records)
  },
  detail<T>(resource: string, id: number): Promise<T> {
    return request({ url: `/therp-erp/${resource}/detail`, method: 'post', data: id })
  },
  save<T>(resource: string, body: Body): Promise<T> {
    return request({ url: `/therp-erp/${resource}/save`, method: 'post', data: body })
  },
  remove(resource: string, ids: number[]): Promise<string> {
    return request({ url: `/therp-erp/${resource}/deleted`, method: 'post', data: ids })
  },
  action<T>(resource: string, id: number | string, action: string, body?: Body): Promise<T> {
    return request({ url: `/therp-erp/${resource}/${id}/${action}`, method: 'post', data: body ?? {} })
  },
  post<T>(url: string, body?: unknown): Promise<T> {
    return request({ url: `/therp-erp/${url}`, method: 'post', data: body ?? {} })
  },
  get<T>(url: string, params?: Query): Promise<T> {
    return request({ url: `/therp-erp/${url}`, method: 'get', params })
  },
  export(url: string, body: Body): Promise<Blob> {
    return download({ url: `/therp-erp/${url}`, method: 'post', data: body })
  },
  upload<T>(url: string, file: File): Promise<T> {
    const form = new FormData()
    form.append('file', file)
    return request<T>({ url: `/therp-erp/${url}`, method: 'post', data: form,
      headers: { 'Content-Type': 'multipart/form-data' } })
  },
}

export const systemApi = {
  page<T>(resource: string, query: Query): Promise<PageResult<T>> {
    return request({ url: `/therp-system/${resource}/pageList`, method: 'post', data: query })
  },
  list<T>(resource: string, action: string, query?: Query): Promise<T[]> {
    return request({ url: `/therp-system/${resource}/${action}`, method: 'post', data: query ?? {} })
  },
  tree<T>(resource: string, action: string, query?: Query): Promise<T[]> {
    return request({ url: `/therp-system/${resource}/${action}`, method: 'post', data: query ?? {} })
  },
  detail<T>(resource: string, id: number | string, queryKey = 'id'): Promise<T> {
    return request({ url: `/therp-system/${resource}/detail`, method: 'get', params: { [queryKey]: id } })
  },
  get<T>(resource: string, action: string, params?: Query): Promise<T> {
    return request({ url: `/therp-system/${resource}/${action}`, method: 'get', params })
  },
  save<T>(resource: string, body: Body): Promise<T> {
    return request({ url: `/therp-system/${resource}/save`, method: 'post', data: body })
  },
  remove<T>(resource: string, ids: number[]): Promise<T> {
    return request({ url: `/therp-system/${resource}/deleted`, method: 'post', data: ids })
  },
  deleteRequest<T>(url: string, body?: Body): Promise<T> {
    return request({ url: `/therp-system/${url}`, method: 'delete', data: body ?? {} })
  },
  post<T>(url: string, body?: Body): Promise<T> {
    return request({ url: `/therp-system/${url}`, method: 'post', data: body ?? {} })
  },
}

export const authApi = {
  login<T>(body: Body): Promise<T> {
    return request({ url: '/therp-auth/login', method: 'post', data: body })
  },
  logout(): Promise<string> {
    return request({ url: '/therp-auth/logout', method: 'post' })
  },
  refresh<T>(refreshToken: string): Promise<T> {
    return request({ url: '/therp-auth/refresh', method: 'post', data: { refreshToken } })
  },
}
