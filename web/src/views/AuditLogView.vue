<script setup lang="ts">
import { reactive, ref } from 'vue'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, unknown>
const rows = ref<Row[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, keyword: '' })

async function load() {
  const page = await erpApi.page<Row>('audit-logs', { current: query.current, size: query.size }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>ERP 审计日志</h3></div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="关键字（页面过滤）" clearable style="width: 240px" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column v-for="key in Object.keys(rows[0] ?? {})" :key="key" :prop="key" :label="key" min-width="140" />
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current"
                   @current-change="(page: number) => { query.current = page; void load() }" />
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
