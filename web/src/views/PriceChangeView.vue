<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
const statusText: Record<number, string> = { 1: '草稿', 2: '已提交', 3: '已通过', 4: '已驳回', 5: '已取消' }
const rows = ref<Row[]>([])
const total = ref(0)
const storeProducts = ref<Row[]>([])
const stores = ref<Row[]>([])
const products = ref<Row[]>([])
const query = reactive({
  current: 1, size: 20, storeId: undefined as number | undefined,
  productId: undefined as number | undefined, status: undefined as number | undefined,
})
const dialogVisible = ref(false)
const form = reactive({
  id: undefined as number | undefined,
  storeProductId: undefined as number | undefined,
  newPrice: 0,
  effectiveTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
  reason: '',
})

function params() {
  return {
    current: query.current, size: query.size,
    ...(query.storeId ? { storeId: query.storeId } : {}),
    ...(query.productId ? { productId: query.productId } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
  }
}

async function load() {
  const page = await erpApi.page<Row>('price-changes', params()) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadOptions() {
  const [storeProductPage, storePage, productPage] = await Promise.all([
    erpApi.page<Row>('store-products', { current: 1, size: 10_000, status: 1 }),
    erpApi.page<Row>('stores', { current: 1, size: 10_000 }),
    erpApi.page<Row>('products', { current: 1, size: 10_000 }),
  ])
  storeProducts.value = storeProductPage.records ?? []
  stores.value = storePage.records ?? []
  products.value = productPage.records ?? []
}

function storeProductLabel(item: Row) {
  const store = stores.value.find((value) => value.id === item.storeId)?.name ?? item.storeId
  const product = products.value.find((value) => value.id === item.productId)
  return `${store} / ${product?.code ?? item.productId} ${product?.name ?? ''} / 当前 ¥${item.retailPrice}`
}

function openCreate() {
  form.id = undefined
  form.storeProductId = undefined
  form.newPrice = 0
  form.effectiveTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
  form.reason = ''
  dialogVisible.value = true
}

async function openEdit(row: Row) {
  const detail = await erpApi.detail<Row>('price-changes', row.id)
  form.id = detail.id
  form.storeProductId = detail.storeProductId
  form.newPrice = Number(detail.newPrice)
  form.effectiveTime = String(detail.effectiveTime ?? '').slice(0, 19).replace('T', ' ')
  form.reason = detail.reason ?? ''
  dialogVisible.value = true
}

async function save() {
  try {
    await erpApi.save('price-changes', { ...form, newPrice: Number(form.newPrice) })
    dialogVisible.value = false
    ElMessage.success('调价草稿已保存')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}

async function action(row: Row, actionName: 'submit' | 'approve' | 'reject' | 'cancel') {
  if (actionName === 'reject') {
    const reason = await ElMessageBox.prompt('请输入驳回原因', '驳回调价', { inputPattern: /\S+/, inputErrorMessage: '原因不能为空' })
    await erpApi.action('price-changes', row.id, 'reject', { reason: reason.value })
  } else {
    await erpApi.action('price-changes', row.id, actionName)
  }
  ElMessage.success('操作成功')
  await load()
}

void Promise.all([load(), loadOptions()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>调价审批</h3>
      <el-button v-permission="'masterdata:priceChange:save'" type="primary" @click="openCreate">新增调价</el-button>
    </div>
    <div class="toolbar">
      <el-select v-model="query.storeId" placeholder="门店" clearable filterable style="width: 180px">
        <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.productId" placeholder="商品" clearable filterable style="width: 220px">
        <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column label="门店"><template #default="{ row }">{{ stores.find((item) => item.id === row.storeId)?.name ?? row.storeId }}</template></el-table-column>
      <el-table-column label="商品"><template #default="{ row }">{{ products.find((item) => item.id === row.productId)?.name ?? row.productId }}</template></el-table-column>
      <el-table-column prop="oldPrice" label="原价" />
      <el-table-column prop="newPrice" label="新价" />
      <el-table-column prop="effectiveTime" label="生效时间" min-width="160" />
      <el-table-column prop="reason" label="原因" min-width="180" />
      <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 1" v-permission="'masterdata:priceChange:submit'" link type="primary" @click="action(row, 'submit')">提交</el-button>
          <el-button v-if="row.status === 2" v-permission="'masterdata:priceChange:approve'" link type="success" @click="action(row, 'approve')">通过</el-button>
          <el-button v-if="row.status === 2" v-permission="'masterdata:priceChange:approve'" link type="danger" @click="action(row, 'reject')">驳回</el-button>
          <el-button v-if="[1, 2].includes(row.status)" link @click="action(row, 'cancel')">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑调价申请' : '新增调价申请'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="门店商品" required>
          <el-select v-model="form.storeProductId" filterable style="width: 100%" :disabled="!!form.id">
            <el-option v-for="item in storeProducts" :key="item.id" :label="storeProductLabel(item)" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="新零售价" required><el-input-number v-model="form.newPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="生效时间" required><el-date-picker v-model="form.effectiveTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></el-form-item>
        <el-form-item label="调价原因" required><el-input v-model="form.reason" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存草稿</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
