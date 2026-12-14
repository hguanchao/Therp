<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, unknown> & { id?: number }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const title = computed(() => String(route.meta.title ?? ''))
const rows = ref<Row[]>([])
const allRoles = ref<Row[]>([])
const selectedRoleIds = ref<number[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, keyword: '' })
const authorizeVisible = ref(false)
const currentUser = ref<Row>({})

async function load() {
  const page = await systemApi.page<Row>(resource.value, {
    current: query.current,
    size: query.size,
    ...(query.keyword ? { keyword: query.keyword } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function openAuthorize(row: Row) {
  currentUser.value = row
  const page = await systemApi.page<Row>('role', { current: 1, size: 10_000 }) as PageResult<Row>
  allRoles.value = page.records ?? []
  selectedRoleIds.value = String(row.roleId ?? '')
    .split(',').filter(Boolean).map(Number)
  authorizeVisible.value = true
}

async function saveAuthorize() {
  await systemApi.post('user/authorizeRole', {
    authorizeIds: selectedRoleIds.value,
    authorizedIds: [currentUser.value.id],
  })
  authorizeVisible.value = false
  ElMessage.success('授权成功')
  await load()
}

async function resetPassword(row: Row) {
  if (!row.id) return
  await ElMessageBox.confirm('确认重置密码为系统默认密码？', '提示', { type: 'warning' })
  await systemApi.post(`user/resetPassword/${row.id}`)
  ElMessage.success('重置成功')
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
      <el-input v-model="query.keyword" placeholder="账号或昵称" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="account" label="账号" min-width="140" />
      <el-table-column prop="nickname" label="昵称" min-width="140" />
      <el-table-column prop="status" label="状态" width="90" />
      <el-table-column prop="roleId" label="角色ID" min-width="140" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'system:user:authorizeRole'" link type="primary" @click="openAuthorize(row)">角色授权</el-button>
          <el-button v-permission="'system:user:resetPassword'" link type="warning" @click="resetPassword(row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current" @current-change="onPageChange" />
    <el-dialog v-model="authorizeVisible" :title="`为 ${currentUser.nickname ?? ''} 分配角色`" width="520px">
      <el-select v-model="selectedRoleIds" multiple placeholder="请选择角色" style="width: 100%">
        <el-option v-for="role in allRoles" :key="String(role.id)" :label="String(role.name ?? '')" :value="Number(role.id)" />
      </el-select>
      <template #footer>
        <el-button @click="authorizeVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAuthorize">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
