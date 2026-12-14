<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, unknown> & { id?: number }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const title = computed(() => String(route.meta.title ?? ''))
const permission = computed(() => String(route.meta.permission ?? ''))
const rows = ref<Row[]>([])
const total = ref(0)
const detail = ref<Row | null>(null)
const query = reactive({ current: 1, size: 20, keyword: '' })

const actions = computed(() => {
  if (resource.value === 'price-changes') {
    return [
      { key: 'submit', label: '提交' }, { key: 'approve', label: '审批' },
      { key: 'reject', label: '驳回' }, { key: 'cancel', label: '取消' },
    ]
  }
  if (resource.value === 'replenishments') {
    return [
      { key: 'submit', label: '提交' }, { key: 'approve', label: '审批' }, { key: 'ship', label: '发货' },
    ]
  }
  if (resource.value === 'finance/vouchers') {
    return [{ key: 'post', label: '过账' }]
  }
  return []
})

async function load() {
  const page = await erpApi.page<Row>(resource.value, {
    current: query.current,
    size: query.size,
    ...(query.keyword ? { keyword: query.keyword } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function openDetail(row: Row) {
  if (!row.id) return
  detail.value = await erpApi.detail<Row>(resource.value, row.id)
}

async function runAction(row: Row, action: string) {
  if (!row.id) return
  await erpApi.action(resource.value, row.id, action)
  ElMessage.success(`${action} 成功`)
  await load()
  await openDetail(row)
}

function onPageChange(page: number) {
  query.current = page
  void load()
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>{{ title }}</h3></div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="关键字" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe @row-click="openDetail">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="code" label="编码" min-width="140" />
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="no" label="单号" min-width="180" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button v-for="action in actions" :key="action.key" link type="primary"
                     :v-permission="`${permission}:${action.key}`" @click.stop="runAction(row, action.key)">
            {{ action.label }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current" @current-change="onPageChange" />
    <el-dialog v-model="detail" :title="`${title}详情`" width="900px">
      <pre>{{ JSON.stringify(detail, null, 2) }}</pre>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
pre { background: #f6f8fa; padding: 12px; max-height: 60vh; overflow: auto; }
</style>
