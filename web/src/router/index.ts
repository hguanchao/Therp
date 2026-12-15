import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router'
import { AUTH_STORAGE_KEY } from '@/constants/auth'
import type { AuthSession } from '@/types/api'
import { useAuthStore } from '@/stores/auth'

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
      { path: 'masterdata/companies', name: 'companies', component: () => import('@/views/CrudView.vue'), meta: { title: '公司档案', resource: 'companies', permission: 'masterdata:company:pageList' } },
      { path: 'masterdata/stores', name: 'stores', component: () => import('@/views/CrudView.vue'), meta: { title: '门店档案', resource: 'stores', permission: 'masterdata:store:pageList' } },
      { path: 'masterdata/suppliers', name: 'suppliers', component: () => import('@/views/CrudView.vue'), meta: { title: '供应商', resource: 'suppliers', permission: 'masterdata:supplier:pageList' } },
      { path: 'masterdata/warehouses', name: 'warehouses', component: () => import('@/views/CrudView.vue'), meta: { title: '仓库', resource: 'warehouses', permission: 'masterdata:warehouse:pageList' } },
      { path: 'masterdata/store-products', name: 'store-products', component: () => import('@/views/CrudView.vue'), meta: { title: '门店商品', resource: 'store-products', permission: 'masterdata:storeProduct:pageList' } },
      { path: 'masterdata/product-barcodes', name: 'product-barcodes', component: () => import('@/views/CrudView.vue'), meta: { title: '商品条码', resource: 'product-barcodes', permission: 'masterdata:productBarcode:pageList' } },
      { path: 'masterdata/initial-stock', name: 'initial-stock', component: () => import('@/views/InitialStockView.vue'), meta: { title: '期初库存导入', permission: 'masterdata:storeProduct:save' } },
      { path: 'masterdata/price-changes', name: 'price-changes', component: () => import('@/views/PriceChangeView.vue'), meta: { title: '调价审批', resource: 'price-changes', permission: 'masterdata:priceChange:pageList' } },
      { path: 'inventory/adjustments', name: 'inventory-adjustments', component: () => import('@/views/InventoryAdjustmentView.vue'), meta: { title: '库存调整', permission: 'inventory:adjust:pageList' } },
      { path: 'purchase/orders', name: 'purchase-orders', component: () => import('@/views/PurchaseOrderView.vue'), meta: { title: '采购订单', resource: 'purchase-orders', permission: 'purchase:order:pageList' } },
      { path: 'purchase/receipts', name: 'purchase-receipts', component: () => import('@/views/PurchaseReceiptView.vue'), meta: { title: '采购收货', resource: 'purchase-receipts', permission: 'purchase:receipt:pageList' } },
      { path: 'replenishment/requests', name: 'replenishments', component: () => import('@/views/ReplenishmentView.vue'), meta: { title: '补货申请', resource: 'replenishments', permission: 'replenishment:request:pageList' } },
      { path: 'replenishment/store-receipts', name: 'store-receipts', component: () => import('@/views/StoreReceiptView.vue'), meta: { title: '门店收货', resource: 'store-receipts', permission: 'replenishment:receipt:pageList' } },
      { path: 'replenishment/transfers', name: 'transfers', component: () => import('@/views/TransferView.vue'), meta: { title: '库存调拨/在途', permission: 'replenishment:transfer:pageList' } },
      { path: 'pos/sales', name: 'pos-sales', component: () => import('@/views/PosSalesView.vue'), meta: { title: 'POS 销售单', resource: 'pos/sales', permission: 'pos:sale:pageList' } },
      { path: 'settlements', name: 'settlements', component: () => import('@/views/SettlementView.vue'), meta: { title: '日结对账', permission: 'settlement:pageList' } },
      { path: 'finance/accounts', name: 'finance-accounts', component: () => import('@/views/FinanceView.vue'), meta: { title: '会计科目', resource: 'finance/accounts', permission: 'finance:account:pageList' } },
      { path: 'finance/vouchers', name: 'finance-vouchers', component: () => import('@/views/FinanceView.vue'), meta: { title: '会计凭证', resource: 'finance/vouchers', permission: 'finance:voucher:pageList' } },
      { path: 'finance/rules', name: 'finance-rules', component: () => import('@/views/FinanceView.vue'), meta: { title: '记账规则', resource: 'finance/rules', permission: 'finance:rule:pageList' } },
      { path: 'finance/periods', name: 'finance-periods', component: () => import('@/views/FinanceView.vue'), meta: { title: '会计期间', resource: 'finance/periods', permission: 'finance:period:pageList' } },
      { path: 'reports', name: 'reports', component: () => import('@/views/ReportView.vue'), meta: { title: '门店报表', permission: 'report:store-sales' } },
      { path: 'ai', name: 'ai', component: () => import('@/views/AiView.vue'), meta: { title: 'AI 辅助', permission: 'ai:report:query' } },
      { path: 'audit-logs', name: 'audit-logs', component: () => import('@/views/AuditLogView.vue'), meta: { title: 'ERP 审计日志', permission: 'platform:audit:pageList' } },
      { path: 'system/users', name: 'system-users', component: () => import('@/views/UserRoleView.vue'), meta: { title: '用户管理', resource: 'user', permission: 'system:user:pageList' } },
      { path: 'system/roles', name: 'system-roles', component: () => import('@/views/RoleMenuView.vue'), meta: { title: '角色管理', resource: 'role', permission: 'system:role:pageList' } },
      { path: 'system/menus', name: 'system-menus', component: () => import('@/views/SystemTreeView.vue'), meta: { title: '菜单管理', resource: 'menu', permission: 'system:menu:treeList' } },
      { path: 'system/configs', name: 'system-configs', component: () => import('@/views/SystemCrudView.vue'), meta: { title: '参数配置', resource: 'config', permission: 'system:config:pageList' } },
      { path: 'system/dicts', name: 'system-dicts', component: () => import('@/views/SystemTreeView.vue'), meta: { title: '数据字典', resource: 'dict', permission: 'system:dict:treeList' } },
      { path: 'system/depts', name: 'system-depts', component: () => import('@/views/SystemCrudView.vue'), meta: { title: '部门管理', resource: 'dept', permission: 'system:dept:pageList' } },
      { path: 'system/posts', name: 'system-posts', component: () => import('@/views/SystemCrudView.vue'), meta: { title: '岗位管理', resource: 'post', permission: 'system:post:pageList' } },
      { path: 'system/regions', name: 'system-regions', component: () => import('@/views/SystemTreeView.vue'), meta: { title: '区域管理', resource: 'region', permission: 'system:region:treeList' } },
      { path: 'system/tenants', name: 'system-tenants', component: () => import('@/views/SystemCrudView.vue'), meta: { title: '租户管理', resource: 'tenant', permission: 'system:tenant:pageList' } },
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
  if (!to.meta.public) {
    const auth = useAuthStore()
    const permission = String(to.meta.permission ?? '')
    if (permission && !auth.can(permission)) {
      return { name: 'dashboard' }
    }
  }
  return true
})

export default router
