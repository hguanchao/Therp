<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const allMenus = [
  { group: '概览', items: [{ title: '首页', name: 'dashboard' }] },
  {
    group: '主数据',
    items: [
      { title: '公司档案', name: 'companies' },
      { title: '商品档案', name: 'products' },
      { title: '门店档案', name: 'stores' },
      { title: '供应商', name: 'suppliers' },
      { title: '仓库', name: 'warehouses' },
      { title: '门店商品', name: 'store-products' },
      { title: '商品条码', name: 'product-barcodes' },
      { title: '期初库存导入', name: 'initial-stock' },
      { title: '调价审批', name: 'price-changes' },
      { title: '库存调整', name: 'inventory-adjustments' },
    ],
  },
  {
    group: '采购与补货',
    items: [
      { title: '采购订单', name: 'purchase-orders' },
      { title: '采购收货', name: 'purchase-receipts' },
      { title: '补货申请', name: 'replenishments' },
      { title: '门店收货', name: 'store-receipts' },
      { title: '库存调拨/在途', name: 'transfers' },
    ],
  },
  {
    group: '运营',
    items: [
      { title: 'POS 收银', name: 'pos' },
      { title: 'POS 销售单', name: 'pos-sales' },
      { title: '日结对账', name: 'settlements' },
      { title: '门店报表', name: 'reports' },
      { title: 'AI 辅助', name: 'ai' },
      { title: 'ERP 审计日志', name: 'audit-logs' },
    ],
  },
  {
    group: '财务',
    items: [
      { title: '会计科目', name: 'finance-accounts' },
      { title: '会计凭证', name: 'finance-vouchers' },
      { title: '记账规则', name: 'finance-rules' },
      { title: '会计期间', name: 'finance-periods' },
    ],
  },
  {
    group: '系统管理',
    items: [
      { title: '用户管理', name: 'system-users' },
      { title: '角色管理', name: 'system-roles' },
      { title: '菜单管理', name: 'system-menus' },
      { title: '参数配置', name: 'system-configs' },
      { title: '数据字典', name: 'system-dicts' },
      { title: '部门管理', name: 'system-depts' },
      { title: '岗位管理', name: 'system-posts' },
      { title: '区域管理', name: 'system-regions' },
      { title: '租户管理', name: 'system-tenants' },
    ],
  },
]
const menus = computed(() => allMenus.map((group) => ({
  ...group,
  items: group.items.filter((item) => {
    const target = router.resolve({ name: item.name })
    const permission = String(target.meta.permission ?? '')
    return !permission || auth.can(permission)
  }),
})).filter((group) => group.items.length > 0))

async function logout() {
  await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
  try {
    await auth.logout()
  } finally {
    await router.push({ name: 'login' })
    ElMessage.success('已退出')
  }
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">Therp ERP</div>
      <el-menu :default-active="String(route.name)" router>
        <template v-for="menu in menus" :key="menu.group">
          <div class="menu-group">{{ menu.group }}</div>
          <el-menu-item v-for="item in menu.items" :key="item.name" :index="item.name">
            {{ item.title }}
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ String(route.meta.title ?? 'Therp ERP') }}</span>
        <span>{{ auth.session?.nickname || auth.session?.account }}</span>
        <el-button size="small" @click="logout">退出</el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout { height: 100%; }
.aside { background: #001529; overflow-y: auto; }
.brand { color: #fff; font-size: 18px; font-weight: 700; padding: 18px; }
.menu-group { color: #7f8c9a; font-size: 12px; padding: 14px 20px 4px; }
.el-menu { border-right: none; background: transparent; }
.header { display: flex; gap: 16px; align-items: center; justify-content: flex-end; background: #fff; border-bottom: 1px solid #e6e8eb; }
.header > span:first-child { margin-right: auto; font-weight: 600; }
.main { background: #f5f7fa; }
</style>
