<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/erp'
import { createDefaultForm, systemFields, type FormField } from '@/config/resourceFields'

type TreeNode = Record<string, any> & { id?: number; children?: TreeNode[] }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const fields = computed<FormField[]>(() => systemFields[resource.value] ?? [])
const permission = computed(() => String(route.meta.permission ?? '').replace(/:treeList$/, ''))
const tree = ref<TreeNode[]>([])
const editing = ref<TreeNode>({})
const dialogVisible = ref(false)

async function load() {
  tree.value = await systemApi.tree<TreeNode>(resource.value, 'treeList')
}

function openCreate() {
  editing.value = createDefaultForm(fields.value) as TreeNode
  if (editing.value.parentId === undefined) editing.value.parentId = 0
  dialogVisible.value = true
}

function openEdit(node: TreeNode) {
  editing.value = { ...node, children: undefined }
  dialogVisible.value = true
}

async function save() {
  try {
    const payload: TreeNode = {}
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

async function remove(node: TreeNode) {
  if (!node.id) return
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  try {
    await systemApi.remove(resource.value, [node.id])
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
    <el-table :data="tree" row-key="id" border stripe default-expand-all
              :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
      <el-table-column v-for="field in fields.filter((item) => !['parentId', 'component', 'perms', 'icon'].includes(item.key))"
                       :key="field.key" :label="field.label" min-width="150">
        <template #default="{ row }">
          <template v-if="field.options">{{ field.options.find((item) => String(item.value) === String(row[field.key]))?.label ?? row[field.key] }}</template>
          <template v-else>{{ row[field.key] }}</template>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="`${permission}:save`" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-permission="`${permission}:deleted`" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="editing.id ? '编辑' : '新增'" width="760px">
      <el-form :model="editing" label-width="110px">
        <div class="form-grid">
          <el-form-item v-for="field in fields" :key="field.key" :label="field.label" :required="field.required">
            <el-select v-if="field.type === 'select'" v-model="editing[field.key]" style="width: 100%">
              <el-option v-for="option in field.options ?? []" :key="String(option.value)" :label="option.label" :value="option.value" />
            </el-select>
            <el-input-number v-else-if="field.type === 'number'" v-model="editing[field.key]" :min="field.min" controls-position="right" style="width: 100%" />
            <el-input v-else v-model="editing[field.key]" />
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
