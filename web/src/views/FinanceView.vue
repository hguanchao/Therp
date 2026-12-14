<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, unknown> & { id?: number }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const rows = ref<Row[]>([])
const total = ref(0)
const detail = ref<Row | null>(null)
const query = reactive({ current: 1, size: 20 })

async function load() {
  const page = await erpApi.page<Row>(resource.value, { current: query.current, size: query.size }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function openDetail(row: Row) {
  if (!row.id) return
  detail.value = await erpApi.post<Row>(`${resource.value}/detail`, { id: row.id })
}

async function runAction(row: Row, action: string) {
  if (!row.id) return
  if (action === 'init') {
    const companyId = Number(window.prompt('公司 ID', '1'))
    if (!companyId) return
    await erpApi.post(`${resource.value}/init`, { companyId })
  } else if (action === 'open' || action === 'close') {
    const companyId = Number(window.prompt('公司 ID', '1'))
    const period = window.prompt('会计期间（YYYY-MM）', new Date().toISOString().slice(0, 7))
    if (!companyId || !period) return
    await erpApi.post(`${resource.value}/${action}`, { companyId, period })
  } else if (action === 'reverse') {
    const reason = window.prompt('红冲原因', '')
    if (!reason) return
    await erpApi.action(resource.value, row.id, 'reverse', { reason })
  } else {
    await erpApi.action(resource.value, row.id, action)
  }
  ElMessage.success(`${action} 成功`)
  await load()
}

function onPageChange(page: number) {
  query.current = page
  void load()
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>{{ route.meta.title }}</h3></div>
    <div class="toolbar">
      <el-button @click="load">刷新</el-button>
      <el-button v-if="resource === 'finance/accounts'" @click="runAction({}, 'init')">初始化科目</el-button>
    </div>
    <el-table :data="rows" border stripe @row-click="openDetail">
      <el-table-column v-for="key in Object.keys(rows[0] ?? {})" :key="key" :prop="key" :label="key" min-width="130" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button v-if="resource === 'finance/vouchers'" link type="primary" @click.stop="runAction(row, 'post')">过账</el-button>
          <el-button v-if="resource === 'finance/vouchers'" link type="warning" @click.stop="runAction(row, 'reverse')">红冲</el-button>
          <el-button v-if="resource === 'finance/periods'" link type="primary" @click.stop="runAction(row, 'open')">开启</el-button>
          <el-button v-if="resource === 'finance/periods'" link type="warning" @click.stop="runAction(row, 'close')">关账</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current" @current-change="onPageChange" />
    <el-dialog v-model="detail" :title="`${route.meta.title}详情`" width="900px">
      <pre>{{ JSON.stringify(detail, null, 2) }}</pre>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
pre { background: #f6f8fa; padding: 12px; max-height: 60vh; overflow: auto; }
</style>
