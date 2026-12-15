<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

interface SettlementRow {
  id: number
  storeId: number
  bizDate: string
  status: number
  netSales?: string
  actualCash?: string
  totalDiff?: string
}

const rows = ref<SettlementRow[]>([])
const total = ref(0)
const detail = ref<Record<string, unknown> | null>(null)
const detailVisible = ref(false)
const query = reactive({ current: 1, size: 20, storeId: undefined as number | undefined })
const reconcileForm = reactive({ id: 0, actualCash: 0, differenceReason: '' })
const importFile = ref<File | null>(null)

async function load() {
  const page = await erpApi.page<SettlementRow>('settlements', {
    current: query.current,
    size: query.size,
    ...(query.storeId ? { storeId: query.storeId } : {}),
  }) as PageResult<SettlementRow>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function createSettlement() {
  if (!query.storeId) {
    ElMessage.warning('请先选择门店')
    return
  }
  const now = new Date()
  const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
  const value = await erpApi.post<SettlementRow>('settlements', { storeId: query.storeId, bizDate: today })
  await openDetail(value.id)
  await load()
}

async function openDetail(id: number) {
  detail.value = await erpApi.detail<Record<string, unknown>>('settlements', id)
  detailVisible.value = true
  reconcileForm.id = id
}

async function reconcile() {
  await erpApi.action('settlements', reconcileForm.id, 'reconcile', {
    actualCash: reconcileForm.actualCash,
    differenceReason: reconcileForm.differenceReason,
  })
  ElMessage.success('对账完成')
  await openDetail(reconcileForm.id)
  await load()
}

async function confirm(id: number) {
  await erpApi.action('settlements', id, 'confirm')
  ElMessage.success('日结已确认')
  await openDetail(id)
  await load()
}

async function importStatements() {
  if (!importFile.value) {
    ElMessage.warning('请选择 CSV 文件')
    return
  }
  const result = await erpApi.upload<Record<string, unknown>>(`settlements/${reconcileForm.id}/statements/import`, importFile.value)
  ElMessage.success(`导入完成：${JSON.stringify(result)}`)
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>日结对账</h3></div>
    <div class="toolbar">
      <el-input-number v-model="query.storeId" :min="1" placeholder="门店 ID" />
      <el-button @click="load">查询</el-button>
      <el-button type="primary" @click="createSettlement">创建/获取日结</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="bizDate" label="业务日期" />
      <el-table-column prop="storeId" label="门店" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="netSales" label="净销售额" />
      <el-table-column prop="totalDiff" label="差异" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
          <el-button link type="success" @click="confirm(row.id)">确认</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="query.current = $event; load()" />
    <el-dialog v-model="detailVisible" title="日结详情与对账" width="900px">
      <pre>{{ JSON.stringify(detail, null, 2) }}</pre>
      <div class="form-grid">
        <el-form-item label="实际现金"><el-input-number v-model="reconcileForm.actualCash" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="差异原因"><el-input v-model="reconcileForm.differenceReason" /></el-form-item>
      </div>
      <el-button type="primary" @click="reconcile">保存对账</el-button>
      <el-divider />
      <input type="file" accept=".csv,text/csv" @change="importFile = ($event.target as HTMLInputElement).files?.[0] ?? null" />
      <el-button @click="importStatements">导入支付流水</el-button>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
pre { max-height: 320px; overflow: auto; background: #f6f8fa; padding: 12px; }
</style>
