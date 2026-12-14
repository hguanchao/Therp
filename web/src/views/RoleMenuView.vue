<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { systemApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, unknown> & { id?: number }
type MenuNode = Record<string, unknown> & { id?: number; children?: MenuNode[] }
const rows = ref<Row[]>([])
const menus = ref<MenuNode[]>([])
const checkedMenuIds = ref<number[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, keyword: '' })
const currentRole = ref<Row>({})
const treeRef = ref()
const dialogVisible = ref(false)

async function load() {
  const page = await systemApi.page<Row>('role', {
    current: query.current, size: query.size,
    ...(query.keyword ? { keyword: query.keyword } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function openMenu(row: Row) {
  if (!row.id) return
  currentRole.value = row
  menus.value = await systemApi.tree<MenuNode>('menu', 'treeList')
  const roleMenus = await systemApi.get<MenuNode[]>('role', 'menuList', { id: row.id })
  checkedMenuIds.value = roleMenus.map((menu) => Number(menu.id)).filter(Boolean)
  dialogVisible.value = true
}

async function saveMenu() {
  const checked = treeRef.value?.getCheckedKeys?.() ?? checkedMenuIds.value
  await systemApi.post('role/authorizeMenu', {
    authorizeIds: checked,
    authorizedIds: [currentRole.value.id],
  })
  dialogVisible.value = false
  ElMessage.success('授权成功')
}

function onPageChange(page: number) {
  query.current = page
  void load()
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>角色管理</h3></div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="角色名称" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="code" label="编码" min-width="140" />
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'system:role:authorizeMenu'" link type="primary" @click="openMenu(row)">菜单授权</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current" @current-change="onPageChange" />
    <el-dialog v-model="dialogVisible" :title="`为 ${currentRole.name ?? ''} 分配菜单`" width="560px">
      <el-tree ref="treeRef" :data="menus" show-checkbox node-key="id"
               :props="{ label: 'name', children: 'children' }"
               :default-checked-keys="checkedMenuIds" default-expand-all check-strictly />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMenu">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
