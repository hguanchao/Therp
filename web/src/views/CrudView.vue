<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import { request } from '@/api/http'
import { saveBlob } from '@/utils/download'
import type { PageResult } from '@/types/api'

type Row = Record<string, unknown> & { id?: number }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const exportable = computed(() => ['purchase-orders', 'purchase-receipts', 'store-receipts'].includes(resource.value))
const importable = computed(() => ({
  products: 'products',
  suppliers: 'suppliers',
  'store-products': 'store-products',
}[resource.value]))
const rows = ref<Row[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, keyword: '' })
const dialogVisible = ref(false)
const editing = ref<Row>({})

async function load() {
  const page = await erpApi.page<Row>(resource.value, {
    current: query.current,
    size: query.size,
    ...(query.keyword ? { keyword: query.keyword } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

function openCreate() {
  editing.value = {}
  dialogVisible.value = true
}

function openEdit(row: Row) {
  editing.value = { ...row }
  dialogVisible.value = true
}

async function save() {
  await erpApi.save(resource.value, editing.value)
  dialogVisible.value = false
  ElMessage.success('保存成功')
  await load()
}

async function remove(row: Row) {
  if (!row.id) return
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await erpApi.remove(resource.value, [row.id])
  ElMessage.success('删除成功')
  await load()
}

function onPageChange(page: number) {
  query.current = page
  void load()
}

async function exportExcel() {
  const blob = await erpApi.export(`${resource.value}/export`, { current: 1, size: 10_000 })
  saveBlob(blob, `${resource.value}.xlsx`)
}

async function importExcel(options: { raw: File }) {
  if (!options.raw.name.toLowerCase().endsWith('.xlsx')) {
    ElMessage.warning('请选择 xlsx 模板文件')
    return
  }
  const form = new FormData()
  form.append('file', options.raw)
  try {
    const result = await request({
      url: `/therp-erp/masterdata/import/${importable.value}`,
      method: 'post',
      data: form,
      headers: { 'Content-Type': 'multipart/form-data' },
    }) as { success: number; failed: number; errors: { row: number; message: string }[] }
    ElMessage.success(`导入成功 ${result.success} 行，失败 ${result.failed} 行`)
    if (result.errors?.length) {
      console.warn('导入错误行', result.errors)
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导入失败')
  }
  await load()
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>{{ route.meta.title }}</h3>
      <el-button v-if="exportable" @click="exportExcel">导出 xlsx</el-button>
      <el-upload v-if="importable" :auto-upload="false" :limit="1" accept=".xlsx" :show-file-list="false" @change="importExcel">
        <el-button v-permission="String(route.meta.permission ?? '') + ':save'">导入 xlsx</el-button>
      </el-upload>
      <el-button v-permission="String(route.meta.permission ?? '') + ':save'" type="primary" @click="openCreate">新增</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="关键字" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="code" label="编码" min-width="140" />
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      class="pagination"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="query.size"
      :current-page="query.current"
      @current-change="onPageChange"
    />
    <el-dialog v-model="dialogVisible" :title="editing.id ? '编辑' : '新增'" width="720px">
      <el-form :model="editing" label-width="100px">
        <div class="form-grid">
        <el-form-item v-for="key in Object.keys(editing)" :key="key" :label="key">
            <el-input v-model="editing[key]" :disabled="key === 'id'" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
