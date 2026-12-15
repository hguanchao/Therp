<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id?: number }
const rows = ref<Row[]>([])
const total = ref(0)
const roles = ref<Row[]>([])
const depts = ref<Row[]>([])
const posts = ref<Row[]>([])
const query = reactive({ current: 1, size: 20, keyword: '', status: undefined as number | undefined })
const authorizeVisible = ref(false)
const currentUser = ref<Row>({})
const selectedRoleIds = ref<number[]>([])
const editVisible = ref(false)
const editing = reactive<Row>({})

async function load() {
  try {
    const page = await systemApi.page<Row>('user', {
      current: query.current, size: query.size,
      ...(query.keyword ? { keyword: query.keyword } : {}),
      ...(query.status !== undefined ? { status: query.status } : {}),
    }) as PageResult<Row>
    rows.value = page.records ?? []
    total.value = page.total ?? 0
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  }
}

async function loadOptions() {
  const [rolePage, deptList, postPage] = await Promise.all([
    systemApi.page<Row>('role', { current: 1, size: 10_000 }),
    systemApi.tree<Row>('dept', 'treeList'),
    systemApi.page<Row>('post', { current: 1, size: 10_000 }),
  ])
  roles.value = rolePage.records ?? []
  depts.value = deptList
  posts.value = postPage.records ?? []
}

function openCreate() {
  for (const key of Object.keys(editing)) delete editing[key]
  Object.assign(editing, {
    account: '', password: '', nickname: '', email: '', phone: '', birthday: '',
    gender: 0, address: '', status: 1, deptId: [], postId: [], oauthId: '', roleId: '',
  })
  editVisible.value = true
}

function openEdit(row: Row) {
  for (const key of Object.keys(editing)) delete editing[key]
  Object.assign(editing, {
    ...row, password: '', birthday: row.birthday ? String(row.birthday).slice(0, 10) : '',
    deptId: String(row.deptId ?? '').split(',').filter(Boolean),
    postId: String(row.postId ?? '').split(',').filter(Boolean),
    oauthId: row.oauthId ?? '',
    roleId: row.roleId == null ? '' : String(row.roleId),
  })
  editVisible.value = true
}

async function save() {
  try {
    const payload = {
      id: editing.id,
      account: editing.account,
      password: editing.password,
      nickname: editing.nickname,
      email: editing.email,
      phone: editing.phone,
      birthday: editing.birthday || null,
      gender: editing.gender,
      address: editing.address,
      status: editing.status,
      deptId: (editing.deptId ?? []).join(','),
      postId: (editing.postId ?? []).join(','),
      oauthId: editing.oauthId,
      roleId: editing.roleId,
    }
    await systemApi.save('user', payload)
    editVisible.value = false
    ElMessage.success('保存成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}

async function remove(row: Row) {
  if (!row.id) return
  await ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' })
  try {
    await systemApi.remove('user', [row.id])
    ElMessage.success('删除成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败')
  }
}

async function openAuthorize(row: Row) {
  currentUser.value = row
  selectedRoleIds.value = String(row.roleId ?? '').split(',').filter(Boolean).map(Number)
  authorizeVisible.value = true
}

async function saveAuthorize() {
  await systemApi.post('user/authorizeRole', {
    authorizeIds: selectedRoleIds.value,
    authorizedIds: [currentUser.value.id],
  })
  authorizeVisible.value = false
  ElMessage.success('角色授权成功')
  await load()
}

async function resetPassword(row: Row) {
  if (!row.id) return
  await ElMessageBox.confirm('确认重置密码为系统默认密码？', '提示', { type: 'warning' })
  await systemApi.post(`user/resetPassword/${row.id}`)
  ElMessage.success('重置成功')
}

function flattenDept(nodes: Row[], level = 0): { id: number; name: string }[] {
  const result: { id: number; name: string }[] = []
  for (const node of nodes) {
    if (node.id) {
      result.push({ id: node.id, name: `${'　'.repeat(level)}${node.name ?? node.id}` })
    }
    result.push(...flattenDept(node.children ?? [], level + 1))
  }
  return result
}
const deptOptions = () => flattenDept(depts.value)

void Promise.all([load(), loadOptions()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>用户管理</h3>
      <el-button v-permission="'system:user:save'" type="primary" @click="openCreate">新增用户</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="账号、昵称或手机" clearable style="width: 240px" @keyup.enter="load" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 110px">
        <el-option label="启用" :value="1" /><el-option label="停用" :value="0" />
      </el-select>
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="account" label="账号" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="phone" label="手机" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template></el-table-column>
      <el-table-column label="角色"><template #default="{ row }">{{ String(row.roleId ?? '').split(',').map((id) => roles.find((role) => String(role.id) === id)?.name ?? id).join('、') }}</template></el-table-column>
      <el-table-column label="操作" width="330" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'system:user:save'" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-permission="'system:user:authorizeRole'" link type="primary" @click="openAuthorize(row)">角色授权</el-button>
          <el-button v-permission="'system:user:resetPassword'" link type="warning" @click="resetPassword(row)">重置密码</el-button>
          <el-button v-permission="'system:user:deleted'" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="editVisible" :title="editing.id ? '编辑用户' : '新增用户'" width="760px">
      <el-form :model="editing" label-width="90px">
        <div class="form-grid">
          <el-form-item label="账号" required><el-input v-model="editing.account" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="editing.password" type="password" placeholder="编辑时留空表示不修改" /></el-form-item>
          <el-form-item label="昵称"><el-input v-model="editing.nickname" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="editing.email" /></el-form-item>
          <el-form-item label="手机"><el-input v-model="editing.phone" /></el-form-item>
          <el-form-item label="生日"><el-date-picker v-model="editing.birthday" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          <el-form-item label="性别">
            <el-select v-model="editing.gender"><el-option label="未知" :value="0" /><el-option label="男" :value="1" /><el-option label="女" :value="2" /></el-select>
          </el-form-item>
          <el-form-item label="状态"><el-switch v-model="editing.status" :active-value="1" :inactive-value="0" /></el-form-item>
          <el-form-item label="部门">
            <el-select v-model="editing.deptId" multiple clearable filterable>
              <el-option v-for="item in deptOptions()" :key="item.id" :label="item.name" :value="String(item.id)" />
            </el-select>
          </el-form-item>
          <el-form-item label="岗位">
            <el-select v-model="editing.postId" multiple clearable>
              <el-option v-for="item in posts" :key="item.id" :label="item.name" :value="String(item.id)" />
            </el-select>
          </el-form-item>
          <el-form-item label="地址"><el-input v-model="editing.address" /></el-form-item>
          <el-form-item label="第三方认证id"><el-input v-model="editing.oauthId" /></el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="authorizeVisible" :title="`为 ${currentUser.nickname ?? currentUser.account ?? ''} 分配角色`" width="520px">
      <el-select v-model="selectedRoleIds" multiple placeholder="请选择角色" style="width: 100%">
        <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" />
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
