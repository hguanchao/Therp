<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/erp'

type TreeNode = Record<string, unknown> & { id?: number; children?: TreeNode[] }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const title = computed(() => String(route.meta.title ?? ''))
const permission = computed(() => String(route.meta.permission ?? ''))
const tree = ref<TreeNode[]>([])
const editing = ref<TreeNode>({})
const dialogVisible = ref(false)

async function load() {
  tree.value = await systemApi.tree<TreeNode>(resource.value, 'treeList')
}

function openCreate() {
  editing.value = {}
  dialogVisible.value = true
}

function openEdit(node: TreeNode) {
  editing.value = { ...node, children: undefined }
  dialogVisible.value = true
}

async function save() {
  await systemApi.save(resource.value, editing.value)
  dialogVisible.value = false
  ElMessage.success('保存成功')
  await load()
}

async function remove(node: TreeNode) {
  if (!node.id) return
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await systemApi.remove(resource.value, [node.id])
  ElMessage.success('删除成功')
  await load()
}

void load()
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>{{ title }}</h3>
      <el-button v-permission="`${permission}:save`" type="primary" @click="openCreate">新增</el-button>
    </div>
    <el-table :data="tree" row-key="id" border stripe default-expand-all
              :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
      <el-table-column prop="name" label="名称" min-width="220" />
      <el-table-column prop="code" label="编码" min-width="160" />
      <el-table-column prop="type" label="类型" width="100" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="editing.id ? '编辑' : '新增'" width="720px">
      <el-form :model="editing" label-width="110px">
        <div class="form-grid">
          <el-form-item v-for="key in Object.keys(editing).filter((item) => item !== 'children')"
                        :key="key" :label="key">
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
