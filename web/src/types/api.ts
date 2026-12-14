export interface ApiResult<T> {
  code: number
  data: T
  msg: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface AuthPerm {
  id?: string | number
  name?: string
  type?: number
  path?: string
  component?: string
  perms?: string
  isShow?: number
  sort?: number
  children?: AuthPerm[]
}

export interface AuthInfo {
  userId: number
  tenantId?: string
  account: string
  nickname?: string
  avatar?: string
  isSuper?: number
  tokenHeader: string
  tokenPrefix: string
  accessToken: string
  permissions: AuthPerm[]
}

export interface AuthSession extends AuthInfo {
  savedAt: number
}
