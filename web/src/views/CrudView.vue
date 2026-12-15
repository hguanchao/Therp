<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi, systemApi } from '@/api/erp'
import { download, request } from '@/api/http'
import { saveBlob } from '@/utils/download'
import { createDefaultForm, masterDataFields, type FormField } from '@/config/resourceFields'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id?: number }
type Option = { id: number; name?: string; label?: string; code?: string }

const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const permission = computed(() => String(route.meta.permission ?? '').replace(/:pageList$/, ''))
const fields = computed<FormField[]>(() => masterDataFields[resource.value] ?? [])
const exportable = computed(() =>
  ['purchase-orders', 'purchase-receipts', 'store-receipts'].includes(resource.value))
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
const referenceOptions = reactive<Record<string, Option[]>>({})
const importErrors = ref<{ row: number; message: string }[]>([])
const importErrorVisible = ref(false)
const visibleColumns = computed(() => fields.value.filter((field) =>
  !['remark', 'address'].includes(field.key)))

async function load() {
  const keywordKey = resource.value === 'product-barcodes' ? 'barcode'
    : ['companies', 'products', 'stores', 'suppliers', 'warehouses'].includes(resource.value) ? 'name' : ''
  const page = await erpApi.page<Row>(resource.value, {
    current: query.current,
    size: query.size,
    ...(query.keyword && keywordKey ? { [keywordKey]: query.keyword } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadReferences() {
  const sources = new Set(fields.value.map((field) => field.source).filter(Boolean) as string[])
  await Promise.all([...sources].map(async (source) => {
    try {
      if (source === 'regions') {
        referenceOptions[source] = await systemApi.tree<Option>('region', 'treeList')
      } else {
        const page = await erpApi.page<Option>(source, { current: 1, size: 10_000 })
        referenceOptions[source] = page.records ?? []
      }
    } catch {
      referenceOptions[source] = []
    }
  }))
}

function optionText(option: Option): string {
  return [option.code, option.name ?? option.label].filter(Boolean).join(' - ') || String(option.id)
}

function displayValue(field: FormField, value: unknown): string {
  if (value === null || value === undefined || value === '') return '-'
  if (field.options) {
    return field.options.find((option) => String(option.value) === String(value))?.label ?? String(value)
  }
  if (field.source) {
    const option = referenceOptions[field.source]?.find((item) => String(item.id) === String(value))
    return option ? optionText(option) : String(value)
  }
  return String(value)
}

function openCreate() {
  editing.value = createDefaultForm(fields.value) as Row
  dialogVisible.value = true
}

function openEdit(row: Row) {
  editing.value = { ...row }
  dialogVisible.value = true
}

async function save() {
  try {
    const payload: Row = {}
    if (editing.value.id) payload.id = editing.value.id
    for (const field of fields.value) {
      const value = editing.value[field.key]
      payload[field.key] = !field.required && value === '' ? null : value
    }
    await erpApi.save(resource.value, payload)
    dialogVisible.value = false
    ElMessage.success('保存成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}

async function remove(row: Row) {
  if (!row.id) return
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  try {
    await erpApi.remove(resource.value, [row.id])
    ElMessage.success('删除成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败')
  }
}

function onPageChange(page: number) {
  query.current = page
  void load()
}

async function exportExcel() {
  const blob = await erpApi.export(`${resource.value}/export`, { current: 1, size: 10_000 })
  saveBlob(blob, `${resource.value}.xlsx`)
}

async function downloadTemplate() {
  if (!importable.value) return
  const blob = await download({
    url: `/therp-erp/masterdata/import/templates/${importable.value}`,
    method: 'get',
  })
  saveBlob(blob, `${importable.value}-template.xlsx`)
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
    importErrors.value = result.errors ?? []
    importErrorVisible.value = importErrors.value.length > 0
    ElMessage.success(`导入成功 ${result.success} 行，失败 ${result.failed} 行`)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导入失败')
  }
  await load()
}

void Promise.all([load(), loadReferences()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>{{ route.meta.title }}</h3>
      <el-button v-if="exportable" @click="exportExcel">导出 xlsx</el-button>
      <template v-if="importable">
        <el-button @click="downloadTemplate">下载导入模板</el-button>
        <el-upload :auto-upload="false" :limit="1" accept=".xlsx" :show-file-list="false" @change="importExcel">
          <el-button v-permission="`${permission}:save`">导入 xlsx</el-button>
        </el-upload>
      </template>
      <el-button v-permission="`${permission}:save`" type="primary" @click="openCreate">新增</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="关键字" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column v-for="field in visibleColumns" :key="field.key" :label="field.label" min-width="140">
        <template #default="{ row }">{{ displayValue(field, row[field.key]) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="`${permission}:save`" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-permission="`${permission}:deleted`" link type="danger" @click="remove(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="editing.id ? '编辑' : '新增'" width="760px">
      <el-form :model="editing" label-width="110px">
        <div class="form-grid">
          <el-form-item v-for="field in fields" :key="field.key" :label="field.label" :required="field.required">
            <el-select v-if="field.type === 'select' && field.source"
                       v-model="editing[field.key]" filterable clearable style="width: 100%">
              <el-option v-for="option in referenceOptions[field.source] ?? []" :key="option.id"
                         :label="optionText(option)" :value="option.id" />
            </el-select>
            <el-select v-else-if="field.type === 'select'" v-model="editing[field.key]" style="width: 100%">
              <el-option v-for="option in field.options ?? []" :key="String(option.value)"
                         :label="option.label" :value="option.value" />
            </el-select>
            <el-input-number v-else-if="field.type === 'number'" v-model="editing[field.key]"
                             :precision="field.precision" :min="field.min" :max="field.max"
                             controls-position="right" style="width: 100%" />
            <el-date-picker v-else-if="field.type === 'date'" v-model="editing[field.key]"
                            type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            <el-date-picker v-else-if="field.type === 'datetime'" v-model="editing[field.key]"
                            type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            <el-input v-else-if="field.type === 'textarea'" v-model="editing[field.key]" type="textarea" />
            <el-input v-else v-model="editing[field.key]" :type="field.type === 'password' ? 'password' : 'text'"
                      :placeholder="field.placeholder" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="importErrorVisible" title="导入错误行" width="680px">
      <el-table :data="importErrors" border max-height="360">
        <el-table-column prop="row" label="Excel 行号" width="120" />
        <el-table-column prop="message" label="错误原因" />
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
