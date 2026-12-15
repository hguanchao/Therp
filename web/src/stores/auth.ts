import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '@/api/erp'
import { AUTH_STORAGE_KEY } from '@/constants/auth'
import type { AuthInfo, AuthPerm, AuthSession } from '@/types/api'

function flattenPerms(nodes: AuthPerm[] | undefined, result: string[] = []): string[] {
  for (const node of nodes ?? []) {
    if (node.perms) {
      result.push(node.perms)
    }
    flattenPerms(node.children, result)
  }
  return result
}

export const useAuthStore = defineStore('auth', () => {
  const saved = localStorage.getItem(AUTH_STORAGE_KEY)
  const session = ref<AuthSession | null>(saved ? (JSON.parse(saved) as AuthSession) : null)
  const permissions = computed(() => flattenPerms(session.value?.permissions))
  const isLogin = computed(() => Boolean(session.value?.accessToken))
  const isSuper = computed(() => session.value?.isSuper === 1)

  async function login(account: string, password: string, tenantId = '') {
    const info = await authApi.login<AuthInfo>({
      grantType: 'password',
      account,
      password,
      tenantId,
    })
    const next: AuthSession = { ...info, savedAt: Date.now() }
    session.value = next
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(next))
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch {
      // 本地会话必须清理，服务端失败不阻断退出
    } finally {
      session.value = null
      localStorage.removeItem(AUTH_STORAGE_KEY)
    }
  }

  function can(required: string): boolean {
    if (isSuper.value) {
      return true
    }
    const wanted = required.split(':')
    return permissions.value.some((held) => {
      const parts = held.split(':')
      return parts.length === wanted.length
        && parts.every((part, index) => part === '*' || part === wanted[index])
    })
  }

  async function refresh(): Promise<boolean> {
    if (!session.value?.refreshToken) {
      return false
    }
    try {
      const info = await authApi.refresh<AuthInfo>(session.value.refreshToken)
      const next: AuthSession = { ...info, savedAt: Date.now() }
      session.value = next
      localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(next))
      return true
    } catch {
      return false
    }
  }

  return { session, permissions, isLogin, isSuper, login, logout, refresh, can }
})
