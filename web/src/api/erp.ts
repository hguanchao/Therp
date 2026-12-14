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
  post<T>(url: string, body?: Body): Promise<T> {
    return request({ url: `/therp-erp/${url}`, method: 'post', data: body ?? {} })
  },
  get<T>(url: string, params?: Query): Promise<T> {
    return request({ url: `/therp-erp/${url}`, method: 'get', params })
  },
  export(url: string, body: Body): Promise<Blob> {
    return download({ url: `/therp-erp/${url}`, method: 'post', data: body })
  },
}

export const authApi = {
  login<T>(body: Body): Promise<T> {
    return request({ url: '/therp-auth/login', method: 'post', data: body })
  },
  logout(): Promise<string> {
    return request({ url: '/therp-auth/logout', method: 'post' })
  },
}
