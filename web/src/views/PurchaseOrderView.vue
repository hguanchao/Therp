<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import { saveBlob } from '@/utils/download'
import type { PageResult } from '@/types/api'

type Option = Record<string, any> & { id: number }
type OrderRow = Record<string, any> & { id: number }
type OrderLine = { productId?: number; qty: number; price: number; taxRate: number }

const statusText: Record<number, string> = {
  1: '草稿', 2: '已提交', 3: '已审批', 4: '部分收货', 5: '已完成', 6: '已作废',
}
const rows = ref<OrderRow[]>([])
const total = ref(0)
const companies = ref<Option[]>([])
const suppliers = ref<Option[]>([])
const warehouses = ref<Option[]>([])
const products = ref<Option[]>([])
const query = reactive({
  current: 1, size: 20, orderNo: '', supplierId: undefined as number | undefined,
  productId: undefined as number | undefined,
  status: undefined as number | undefined, startDate: '', endDate: '',
})
const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive({
  id: undefined as number | undefined,
  companyId: undefined as number | undefined,
  supplierId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  orderDate: new Date().toISOString().slice(0, 10),
  expectedDate: '',
  remark: '',
  lines: [] as OrderLine[],
})
const totalAmount = computed(() => form.lines.reduce((sum, line) => {
  const net = Number(line.qty || 0) * Number(line.price || 0)
  return sum + net * (1 + Number(line.taxRate || 0) / 100)
}, 0))

function params() {
  return {
    current: query.current,
    size: query.size,
    ...(query.orderNo ? { orderNo: query.orderNo } : {}),
    ...(query.supplierId ? { supplierId: query.supplierId } : {}),
    ...(query.productId ? { productId: query.productId } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  const page = await erpApi.page<OrderRow>('purchase-orders', params()) as PageResult<OrderRow>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadOptions() {
  const [companyPage, supplierPage, warehousePage, productPage] = await Promise.all([
    erpApi.page<Option>('companies', { current: 1, size: 10_000 }),
    erpApi.page<Option>('suppliers', { current: 1, size: 10_000 }),
    erpApi.page<Option>('warehouses', { current: 1, size: 10_000, warehouseType: 1 }),
    erpApi.page<Option>('products', { current: 1, size: 10_000, status: 1 }),
  ])
  companies.value = companyPage.records ?? []
  suppliers.value = supplierPage.records ?? []
  warehouses.value = warehousePage.records ?? []
  products.value = productPage.records ?? []
}

function label(options: Option[], id?: number) {
  return options.find((item) => item.id === id)?.name ?? id ?? '-'
}

function resetForm() {
  form.id = undefined
  form.companyId = companies.value[0]?.id
  form.supplierId = undefined
  form.warehouseId = undefined
  form.orderDate = new Date().toISOString().slice(0, 10)
  form.expectedDate = ''
  form.remark = ''
  form.lines = [{ qty: 1, price: 0, taxRate: 13 }]
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

async function openEdit(row: OrderRow) {
  const detail = await erpApi.detail<OrderRow>('purchase-orders', row.id)
  form.id = detail.id
  form.companyId = detail.companyId
  form.supplierId = detail.supplierId
  form.warehouseId = detail.warehouseId
  form.orderDate = String(detail.orderDate ?? '').slice(0, 10)
  form.expectedDate = detail.expectedDate ? String(detail.expectedDate).slice(0, 10) : ''
  form.remark = detail.remark ?? ''
  form.lines = (detail.lines ?? []).map((line: Record<string, any>) => ({
    productId: line.productId,
    qty: Number(line.qty),
    price: Number(line.price),
    taxRate: Number(line.taxRate),
  }))
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await erpApi.save('purchase-orders', {
      ...form,
      expectedDate: form.expectedDate || null,
      lines: form.lines.map((line) => ({ ...line, qty: Number(line.qty), price: Number(line.price), taxRate: Number(line.taxRate) })),
    })
    dialogVisible.value = false
    ElMessage.success('采购订单已保存')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function action(row: OrderRow, actionName: 'submit' | 'approve' | 'cancel') {
  const text = { submit: '提交', approve: '审批通过', cancel: '作废' }[actionName]
  await ElMessageBox.confirm(`确认${text}采购订单 ${row.orderNo}？`, '提示', { type: 'warning' })
  try {
    await erpApi.action('purchase-orders', row.id, actionName)
    ElMessage.success(`${text}成功`)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : `${text}失败`)
  }
}

async function exportExcel() {
  const blob = await erpApi.export('purchase-orders/export', params())
  saveBlob(blob, 'purchase-orders.xlsx')
}

void Promise.all([load(), loadOptions()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>采购订单</h3>
      <el-button @click="exportExcel">导出 xlsx</el-button>
      <el-button v-permission="'purchase:order:save'" type="primary" @click="openCreate">新增订单</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width: 180px" />
      <el-select v-model="query.supplierId" placeholder="供应商" clearable filterable style="width: 190px">
        <el-option v-for="item in suppliers" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.productId" placeholder="商品" clearable filterable style="width: 210px">
        <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column label="供应商"><template #default="{ row }">{{ label(suppliers, row.supplierId) }}</template></el-table-column>
      <el-table-column label="收货仓"><template #default="{ row }">{{ label(warehouses, row.warehouseId) }}</template></el-table-column>
      <el-table-column prop="orderDate" label="订单日期"><template #default="{ row }">{{ String(row.orderDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column prop="expectedDate" label="预计到货"><template #default="{ row }">{{ String(row.expectedDate ?? '').slice(0, 10) || '-' }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 1" v-permission="'purchase:order:submit'" link type="primary" @click="action(row, 'submit')">提交</el-button>
          <el-button v-if="row.status === 2" v-permission="'purchase:order:approve'" link type="success" @click="action(row, 'approve')">审批</el-button>
          <el-button v-if="[1, 3].includes(row.status)" v-permission="'purchase:order:cancel'" link type="danger" @click="action(row, 'cancel')">作废</el-button>
          <el-button link @click="openEdit(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '采购订单详情/编辑' : '新增采购订单'" width="980px">
      <el-form :model="form" label-width="100px" :disabled="form.id !== undefined && rows.find((row) => row.id === form.id)?.status !== 1">
        <div class="form-grid">
          <el-form-item label="所属公司" required>
            <el-select v-model="form.companyId" style="width: 100%">
              <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="供应商" required>
            <el-select v-model="form.supplierId" filterable style="width: 100%">
              <el-option v-for="item in suppliers.filter((item) => item.status === 1)" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="配送仓" required>
            <el-select v-model="form.warehouseId" filterable style="width: 100%">
              <el-option v-for="item in warehouses.filter((item) => item.companyId === form.companyId)" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="订单日期" required><el-date-picker v-model="form.orderDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          <el-form-item label="预计到货"><el-date-picker v-model="form.expectedDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
        </div>
        <div class="toolbar">
          <strong>商品明细</strong>
          <el-button v-if="!form.id" type="primary" plain @click="form.lines.push({ qty: 1, price: 0, taxRate: 13 })">添加商品</el-button>
        </div>
        <el-table :data="form.lines" border>
          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <el-select v-model="row.productId" filterable :disabled="!!form.id" style="width: 100%">
                <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="130"><template #default="{ row }"><el-input-number v-model="row.qty" :min="0.0001" :precision="4" :controls="false" /></template></el-table-column>
          <el-table-column label="单价" width="130"><template #default="{ row }"><el-input-number v-model="row.price" :min="0" :precision="4" :controls="false" /></template></el-table-column>
          <el-table-column label="税率%" width="110"><template #default="{ row }"><el-input-number v-model="row.taxRate" :min="0" :max="100" :precision="2" :controls="false" /></template></el-table-column>
          <el-table-column label="含税金额" width="130"><template #default="{ row }">{{ (row.qty * row.price * (1 + row.taxRate / 100)).toFixed(2) }}</template></el-table-column>
          <el-table-column v-if="!form.id" label="操作" width="80"><template #default="{ $index }"><el-button link type="danger" @click="form.lines.splice($index, 1)">删除</el-button></template></el-table-column>
        </el-table>
        <div class="total">预计含税总额：¥{{ totalAmount.toFixed(2) }}</div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="!form.id || rows.find((row) => row.id === form.id)?.status === 1" type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
.total { margin-top: 12px; text-align: right; font-weight: 600; }
</style>
