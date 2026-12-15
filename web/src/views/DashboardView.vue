<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { erpApi } from '@/api/erp'

const router = useRouter()
const metrics = ref([
  { label: '待审批采购订单', value: 0, name: 'purchase-orders', type: 'primary' },
  { label: '待审批补货申请', value: 0, name: 'replenishments', type: 'primary' },
  { label: '待审批收货差异', value: 0, name: 'store-receipts', type: 'warning' },
  { label: '日结差异待审批', value: 0, name: 'settlements', type: 'warning' },
  { label: '离线销售冲突', value: 0, name: 'pos-sales', type: 'danger' },
])

async function count(resource: string, params: Record<string, unknown>) {
  try {
    return (await erpApi.page(resource, { current: 1, size: 1, ...params })).total ?? 0
  } catch {
    return 0
  }
}

async function load() {
  const [purchase, replenishment, receiptDiff, settlementDiff, conflict] = await Promise.all([
    count('purchase-orders', { status: 2 }),
    count('replenishments', { status: 2 }),
    count('store-receipts', { status: 4 }),
    count('settlements', { status: 3 }),
    count('pos/sales', { syncStatus: 3 }),
  ])
  metrics.value[0].value = purchase
  metrics.value[1].value = replenishment
  metrics.value[2].value = receiptDiff
  metrics.value[3].value = settlementDiff
  metrics.value[4].value = conflict
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>首页</h3><el-button @click="load">刷新</el-button></div>
    <div class="metrics">
      <el-card v-for="metric in metrics" :key="metric.label" shadow="hover" @click="router.push({ name: metric.name })">
        <div class="metric">{{ metric.label }}</div>
        <el-statistic :value="metric.value" />
        <el-tag :type="metric.type" style="margin-top: 8px">查看待办</el-tag>
      </el-card>
    </div>
    <el-alert title="所有 AI 输出仅作为建议或草稿，必须由有权限的人员确认；模型不可用时可直接使用页面中的手工流程。"
              type="info" :closable="false" style="margin-top: 18px" />
  </div>
</template>

<style scoped>
.metrics { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 14px; }
.el-card { cursor: pointer; }
.metric { color: #667085; margin-bottom: 8px; }
</style>
