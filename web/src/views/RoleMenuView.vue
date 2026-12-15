<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/erp'
import { request } from '@/api/http'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id?: number }
type MenuNode = Record<string, any> & { id?: number; children?: MenuNode[] }
const rows = ref<Row[]>([])
const menus = ref<MenuNode[]>([])
const checkedMenuIds = ref<number[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, keyword: '' })
const currentRole = ref<Row>({})
const treeRef = ref()
const dialogVisible = ref(false)
const editVisible = ref(false)
const editing = reactive<Row>({})
const scopeVisible = ref(false)
const scopeRole = ref<Row>({})
const scopeTree = ref<Row[]>([])
const scopeTreeRef = ref()
const scopeForm = reactive({ dataScope: 1, deptIds: [] as number[] })

async function load() {
  const page = await systemApi.page<Row>('role', {
    current: query.current, size: query.size,
    ...(query.keyword ? { name: query.keyword } : {}),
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
    authorizeIds: checked, authorizedIds: [currentRole.value.id],
  })
  dialogVisible.value = false
  ElMessage.success('菜单授权成功')
}

async function openScope(row: Row) {
  scopeRole.value = row
  scopeForm.dataScope = Number(row.dataScope ?? 1)
  scopeForm.deptIds = row.deptIds ?? []
  scopeTree.value = await systemApi.tree<Row>('dept', 'treeList')
  scopeVisible.value = true
}

async function saveScope() {
  const checked = scopeTreeRef.value?.getCheckedKeys?.(false) ?? scopeForm.deptIds
  const halfChecked = scopeTreeRef.value?.getHalfCheckedKeys?.() ?? []
  const deptIds = scopeForm.dataScope === 2 ? [...new Set([...checked, ...halfChecked])] : []
  try {
    await request({
      url: `/therp-system/role/authorizeDataScope/${scopeRole.value.id}/${scopeForm.dataScope}`,
      method: 'post',
      data: deptIds,
    })
    scopeVisible.value = false
    ElMessage.success('数据范围授权成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '授权失败')
  }
}

function openCreate() {
  for (const key of Object.keys(editing)) delete editing[key]
  Object.assign(editing, { code: '', name: '', status: 1, sort: 0, remark: '' })
  editVisible.value = true
}

function openEdit(row: Row) {
  for (const key of Object.keys(editing)) delete editing[key]
  Object.assign(editing, row)
  editVisible.value = true
}

async function saveRole() {
  try {
    await systemApi.save('role', {
      id: editing.id,
      code: editing.code,
      name: editing.name,
      status: editing.status,
      sort: editing.sort,
      remark: editing.remark,
    })
    editVisible.value = false
    ElMessage.success('保存成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}

async function remove(row: Row) {
  if (!row.id) return
  await ElMessageBox.confirm('确认删除该角色？', '提示', { type: 'warning' })
  try {
    await systemApi.remove('role', [row.id])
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
      <h3>角色管理</h3>
      <el-button v-permission="'system:role:save'" type="primary" @click="openCreate">新增角色</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="角色名称/编码" clearable style="width: 240px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template></el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'system:role:save'" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-permission="'system:role:authorizeMenu'" link type="primary" @click="openMenu(row)">菜单授权</el-button>
          <el-button v-permission="'system:role:authorizeDataScope'" link type="primary" @click="openScope(row)">数据范围</el-button>
          <el-button v-permission="'system:role:deleted'" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />
    <el-dialog v-model="dialogVisible" :title="`为 ${currentRole.name ?? ''} 分配菜单`" width="600px">
      <el-tree ref="treeRef" :data="menus" show-checkbox node-key="id"
               :props="{ label: 'name', children: 'children' }"
               :default-checked-keys="checkedMenuIds" default-expand-all check-strictly />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMenu">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="scopeVisible" :title="`数据范围 - ${scopeRole.name ?? ''}`" width="560px">
      <el-form label-width="90px">
        <el-form-item label="范围">
          <el-select v-model="scopeForm.dataScope" style="width: 100%">
            <el-option label="全部数据" :value="1" /><el-option label="自定义数据" :value="2" />
            <el-option label="本部门数据" :value="3" /><el-option label="本部门及以下" :value="4" />
            <el-option label="仅本人数据" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="scopeForm.dataScope === 2" label="部门">
          <el-tree ref="scopeTreeRef" :data="scopeTree" show-checkbox node-key="id"
                   :props="{ label: 'name', children: 'children' }"
                   :default-checked-keys="scopeForm.deptIds" default-expand-all />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scopeVisible = false">取消</el-button>
        <el-button type="primary" @click="saveScope">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="editVisible" :title="editing.id ? '编辑角色' : '新增角色'" width="520px">
      <el-form :model="editing" label-width="80px">
        <el-form-item label="角色编码" required><el-input v-model="editing.code" /></el-form-item>
        <el-form-item label="角色名称" required><el-input v-model="editing.name" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="editing.status" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="editing.sort" :min="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="editing.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
