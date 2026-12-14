import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router'
import { AUTH_STORAGE_KEY } from '@/constants/auth'
import type { AuthSession } from '@/types/api'

function readToken(): string | null {
  const raw = localStorage.getItem(AUTH_STORAGE_KEY)
  if (!raw) {
    return null
  }
  try {
    return (JSON.parse(raw) as AuthSession).accessToken ?? null
  } catch {
    localStorage.removeItem(AUTH_STORAGE_KEY)
    return null
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/DashboardView.vue'), meta: { title: '首页' } },
      { path: 'masterdata/products', name: 'products', component: () => import('@/views/CrudView.vue'), meta: { title: '商品档案', resource: 'products', permission: 'masterdata:product:pageList' } },
      { path: 'masterdata/stores', name: 'stores', component: () => import('@/views/CrudView.vue'), meta: { title: '门店档案', resource: 'stores', permission: 'masterdata:store:pageList' } },
      { path: 'masterdata/suppliers', name: 'suppliers', component: () => import('@/views/CrudView.vue'), meta: { title: '供应商', resource: 'suppliers', permission: 'masterdata:supplier:pageList' } },
      { path: 'masterdata/warehouses', name: 'warehouses', component: () => import('@/views/CrudView.vue'), meta: { title: '仓库', resource: 'warehouses', permission: 'masterdata:warehouse:pageList' } },
      { path: 'masterdata/store-products', name: 'store-products', component: () => import('@/views/CrudView.vue'), meta: { title: '门店商品', resource: 'store-products', permission: 'masterdata:storeProduct:pageList' } },
      { path: 'purchase/orders', name: 'purchase-orders', component: () => import('@/views/CrudView.vue'), meta: { title: '采购订单', resource: 'purchase-orders', permission: 'purchase:order:pageList' } },
      { path: 'purchase/receipts', name: 'purchase-receipts', component: () => import('@/views/CrudView.vue'), meta: { title: '采购收货', resource: 'purchase-receipts', permission: 'purchase:receipt:pageList' } },
      { path: 'replenishment/requests', name: 'replenishments', component: () => import('@/views/CrudView.vue'), meta: { title: '补货申请', resource: 'replenishments', permission: 'replenishment:request:pageList' } },
      { path: 'replenishment/store-receipts', name: 'store-receipts', component: () => import('@/views/CrudView.vue'), meta: { title: '门店收货', resource: 'store-receipts', permission: 'replenishment:receipt:pageList' } },
      { path: 'settlements', name: 'settlements', component: () => import('@/views/SettlementView.vue'), meta: { title: '日结对账', permission: 'settlement:pageList' } },
      { path: 'finance/accounts', name: 'finance-accounts', component: () => import('@/views/CrudView.vue'), meta: { title: '会计科目', resource: 'finance/accounts', permission: 'finance:account:pageList' } },
      { path: 'finance/vouchers', name: 'finance-vouchers', component: () => import('@/views/CrudView.vue'), meta: { title: '会计凭证', resource: 'finance/vouchers', permission: 'finance:voucher:pageList' } },
      { path: 'reports', name: 'reports', component: () => import('@/views/ReportView.vue'), meta: { title: '门店报表', permission: 'report:store-sales' } },
      { path: 'ai', name: 'ai', component: () => import('@/views/AiView.vue'), meta: { title: 'AI 辅助', permission: 'ai:report:query' } },
      { path: 'pos', name: 'pos', component: () => import('@/views/PosView.vue'), meta: { title: 'POS 收银', permission: 'pos:sale:create' } },
    ],
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to) => {
  if (!to.meta.public && !readToken()) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && readToken()) {
    return { name: 'dashboard' }
  }
  return true
})

export default router
