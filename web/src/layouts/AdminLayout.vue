<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const menus = computed(() => [
  { group: '概览', items: [{ title: '首页', name: 'dashboard' }] },
  {
    group: '主数据',
    items: [
      { title: '商品档案', name: 'products' },
      { title: '门店档案', name: 'stores' },
      { title: '供应商', name: 'suppliers' },
      { title: '仓库', name: 'warehouses' },
      { title: '门店商品', name: 'store-products' },
    ],
  },
  {
    group: '采购与补货',
    items: [
      { title: '采购订单', name: 'purchase-orders' },
      { title: '采购收货', name: 'purchase-receipts' },
      { title: '补货申请', name: 'replenishments' },
      { title: '门店收货', name: 'store-receipts' },
    ],
  },
  {
    group: '运营',
    items: [
      { title: 'POS 收银', name: 'pos' },
      { title: '日结对账', name: 'settlements' },
      { title: '门店报表', name: 'reports' },
      { title: 'AI 辅助', name: 'ai' },
    ],
  },
  {
    group: '财务',
    items: [
      { title: '会计科目', name: 'finance-accounts' },
      { title: '会计凭证', name: 'finance-vouchers' },
    ],
  },
])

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
