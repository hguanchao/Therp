<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/erp'
import { createDefaultForm, systemFields, type FormField } from '@/config/resourceFields'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id?: number }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const fields = computed<FormField[]>(() => systemFields[resource.value] ?? [])
const permission = computed(() => String(route.meta.permission ?? '').replace(/:pageList$/, ''))
const rows = ref<Row[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, keyword: '' })
const dialogVisible = ref(false)
const editing = ref<Row>({})

async function load() {
  const page = await systemApi.page<Row>(resource.value, {
    current: query.current, size: query.size,
    ...(query.keyword && resource.value !== 'config' ? { name: query.keyword } : {}),
    ...(query.keyword && resource.value === 'config' ? { name: query.keyword } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

function openCreate() {
  const value = createDefaultForm(fields.value) as Row
  if (resource.value === 'post') value.tenantId = '000000'
  editing.value = value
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
      payload[field.key] = editing.value[field.key]
    }
    await systemApi.save(resource.value, payload)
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
    await systemApi.remove(resource.value, [row.id])
    ElMessage.success('删除成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败')
  }
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>{{ route.meta.title }}</h3>
      <el-button v-permission="`${permission}:save`" type="primary" @click="openCreate">新增</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="关键字" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column v-for="field in fields" :key="field.key" :label="field.label" min-width="140">
        <template #default="{ row }">
          <template v-if="field.options">{{ field.options.find((item) => String(item.value) === String(row[field.key]))?.label ?? row[field.key] }}</template>
          <template v-else>{{ row[field.key] }}</template>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="`${permission}:save`" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-permission="`${permission}:deleted`" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />
    <el-dialog v-model="dialogVisible" :title="editing.id ? '编辑' : '新增'" width="720px">
      <el-form :model="editing" label-width="110px">
        <div class="form-grid">
          <el-form-item v-for="field in fields" :key="field.key" :label="field.label" :required="field.required">
            <el-select v-if="field.type === 'select'" v-model="editing[field.key]" style="width: 100%">
              <el-option v-for="option in field.options ?? []" :key="String(option.value)" :label="option.label" :value="option.value" />
            </el-select>
            <el-input-number v-else-if="field.type === 'number'" v-model="editing[field.key]" :min="field.min" :precision="field.precision"
                             controls-position="right" style="width: 100%" />
            <el-input v-else-if="field.type === 'password'" v-model="editing[field.key]" type="password" :placeholder="field.placeholder" />
            <el-input v-else v-model="editing[field.key]" :placeholder="field.placeholder" />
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
