<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import { saveBlob } from '@/utils/download'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
type Option = Record<string, any> & { id: number }
type ReceiptLine = {
  orderLineId: number
  productId: number
  qty: number
  batchNo: string
  productionDate: string
  expiryDate: string
  acceptanceResult: number
}

const statusText: Record<number, string> = { 1: '草稿', 2: '已过账', 3: '已取消', 4: '已红冲' }
const rows = ref<Row[]>([])
const total = ref(0)
const orders = ref<Option[]>([])
const suppliers = ref<Option[]>([])
const products = ref<Option[]>([])
const query = reactive({
  current: 1, size: 20, receiptNo: '', orderId: undefined as number | undefined,
  supplierId: undefined as number | undefined, productId: undefined as number | undefined,
  status: undefined as number | undefined, startDate: '', endDate: '',
})
const dialogVisible = ref(false)
const saving = ref(false)
const viewing = ref(false)
const form = reactive({
  id: undefined as number | undefined,
  companyId: undefined as number | undefined,
  orderId: undefined as number | undefined,
  receiptDate: new Date().toISOString().slice(0, 10),
  remark: '',
  lines: [] as ReceiptLine[],
})
const selectedOrder = computed(() => orders.value.find((order) => order.id === form.orderId))
const editable = computed(() => !viewing.value
  && (!form.id || rows.value.find((row) => row.id === form.id)?.status === 1))

function params() {
  return {
    current: query.current,
    size: query.size,
    ...(query.receiptNo ? { receiptNo: query.receiptNo } : {}),
    ...(query.orderId ? { orderId: query.orderId } : {}),
    ...(query.supplierId ? { supplierId: query.supplierId } : {}),
    ...(query.productId ? { productId: query.productId } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  const page = await erpApi.page<Row>('purchase-receipts', params()) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadOptions() {
  const [orderPage, productPage, supplierPage] = await Promise.all([
    erpApi.page<Option>('purchase-orders', { current: 1, size: 10_000 }),
    erpApi.page<Option>('products', { current: 1, size: 10_000 }),
    erpApi.page<Option>('suppliers', { current: 1, size: 10_000 }),
  ])
  orders.value = (orderPage.records ?? []).filter((order) => [3, 4].includes(order.status))
  products.value = productPage.records ?? []
  suppliers.value = supplierPage.records ?? []
}

function product(productId: number) {
  return products.value.find((item) => item.id === productId)
}

async function selectOrder(orderId?: number) {
  if (!orderId) {
    form.lines = []
    return
  }
  const detail = await erpApi.detail<Record<string, any>>('purchase-orders', orderId)
  form.companyId = detail.companyId
  form.lines = (detail.lines ?? [])
    .map((line: Record<string, any>) => ({
      orderLineId: line.id,
      productId: line.productId,
      qty: Math.max(0, Number(line.qty) - Number(line.receivedQty ?? 0)),
      batchNo: '',
      productionDate: '',
      expiryDate: '',
      acceptanceResult: 1,
    }))
    .filter((line: ReceiptLine) => line.qty > 0)
}

function openCreate() {
  form.id = undefined
  form.companyId = undefined
  form.orderId = undefined
  form.receiptDate = new Date().toISOString().slice(0, 10)
  form.remark = ''
  form.lines = []
  viewing.value = false
  dialogVisible.value = true
}

async function openDetail(row: Row, readOnly = true) {
  const detail = await erpApi.detail<Row>('purchase-receipts', row.id)
  form.id = detail.id
  form.companyId = detail.companyId
  form.orderId = detail.orderId
  form.receiptDate = String(detail.receiptDate ?? '').slice(0, 10)
  form.remark = detail.remark ?? ''
  form.lines = (detail.lines ?? []).map((line: Record<string, any>) => ({
    orderLineId: line.orderLineId,
    productId: line.productId,
    qty: Number(line.qty),
    batchNo: line.batchNo ?? '',
    productionDate: line.productionDate ? String(line.productionDate).slice(0, 10) : '',
    expiryDate: line.expiryDate ? String(line.expiryDate).slice(0, 10) : '',
    acceptanceResult: line.acceptanceResult ?? 1,
  }))
  viewing.value = readOnly
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await erpApi.save('purchase-receipts', {
      id: form.id,
      companyId: form.companyId,
      orderId: form.orderId,
      receiptDate: form.receiptDate,
      remark: form.remark,
      lines: form.lines.filter((line) => Number(line.qty) > 0).map((line) => ({
        ...line,
        qty: Number(line.qty),
        productionDate: line.productionDate || null,
        expiryDate: line.expiryDate || null,
      })),
    })
    dialogVisible.value = false
    ElMessage.success('采购收货草稿已保存')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function post(row: Row) {
  await ElMessageBox.confirm(`确认将收货单 ${row.receiptNo} 入库过账？`, '提示', { type: 'warning' })
  try {
    const result = await erpApi.action<Record<string, any>>('purchase-receipts', row.id, 'post')
    ElMessage.success(`过账成功，凭证号：${result.voucherNo ?? '-'}`)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '过账失败')
  }
}

async function cancel(row: Row) {
  await ElMessageBox.confirm(`确认取消收货单 ${row.receiptNo}？`, '提示', { type: 'warning' })
  await erpApi.action('purchase-receipts', row.id, 'cancel')
  ElMessage.success('已取消')
  await load()
}

async function reverse(row: Row) {
  const result = await ElMessageBox.prompt('请输入红冲原因', '红冲采购收货', { inputPattern: /\S+/, inputErrorMessage: '原因不能为空' })
  await erpApi.action('purchase-receipts', row.id, 'reverse', { reason: result.value })
  ElMessage.success('已红冲')
  await load()
}

async function exportExcel() {
  saveBlob(await erpApi.export('purchase-receipts/export', params()), 'purchase-receipts.xlsx')
}

void Promise.all([load(), loadOptions()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>采购收货</h3>
      <el-button @click="exportExcel">导出 xlsx</el-button>
      <el-button v-permission="'purchase:receipt:save'" type="primary" @click="openCreate">新增收货单</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.receiptNo" placeholder="收货单号" clearable style="width: 180px" />
      <el-select v-model="query.orderId" placeholder="采购订单" clearable filterable style="width: 210px">
        <el-option v-for="item in orders" :key="item.id" :label="item.orderNo" :value="item.id" />
      </el-select>
      <el-select v-model="query.supplierId" placeholder="供应商" clearable filterable style="width: 180px">
        <el-option v-for="item in suppliers" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.productId" placeholder="商品" clearable filterable style="width: 210px">
        <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="receiptNo" label="收货单号" min-width="170" />
      <el-table-column label="采购订单"><template #default="{ row }">{{ orders.find((item) => item.id === row.orderId)?.orderNo ?? row.orderId }}</template></el-table-column>
      <el-table-column prop="receiptDate" label="收货日期"><template #default="{ row }">{{ String(row.receiptDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button link @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 1" link type="primary" @click="openDetail(row, false)">编辑</el-button>
          <el-button v-if="row.status === 1" v-permission="'purchase:receipt:post'" link type="success" @click="post(row)">过账</el-button>
          <el-button v-if="row.status === 1" v-permission="'purchase:receipt:cancel'" link type="danger" @click="cancel(row)">取消</el-button>
          <el-button v-if="row.status === 2" v-permission="'purchase:receipt:reverse'" link type="warning" @click="reverse(row)">红冲</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '采购收货详情' : '新增采购收货'" width="1080px">
      <el-form :model="form" label-width="100px" :disabled="!editable">
        <div class="form-grid">
          <el-form-item label="采购订单" required>
            <el-select v-model="form.orderId" filterable style="width: 100%" :disabled="!!form.id" @change="selectOrder">
              <el-option v-for="item in orders" :key="item.id" :label="item.orderNo" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="收货日期" required><el-date-picker v-model="form.receiptDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
        </div>
        <el-alert v-if="selectedOrder" :title="`供应商 ID ${selectedOrder.supplierId}，仓库 ID ${selectedOrder.warehouseId}`" type="info" :closable="false" />
      </el-form>
      <el-table :data="form.lines" border>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">{{ product(row.productId)?.code }} - {{ product(row.productId)?.name }}</template>
        </el-table-column>
        <el-table-column label="实收数量" width="130">
          <template #default="{ row }"><el-input-number v-model="row.qty" :disabled="!editable" :min="0" :precision="4" :controls="false" /></template>
        </el-table-column>
        <el-table-column label="批号" min-width="130">
          <template #default="{ row }"><el-input v-model="row.batchNo" :disabled="!editable" /></template>
        </el-table-column>
        <el-table-column label="生产日期" width="155">
          <template #default="{ row }"><el-date-picker v-model="row.productionDate" :disabled="!editable" type="date" value-format="YYYY-MM-DD" /></template>
        </el-table-column>
        <el-table-column label="到期日期" width="155">
          <template #default="{ row }"><el-date-picker v-model="row.expiryDate" :disabled="!editable" type="date" value-format="YYYY-MM-DD" /></template>
        </el-table-column>
        <el-table-column label="验收" width="120">
          <template #default="{ row }">
            <el-select v-model="row.acceptanceResult" :disabled="!editable">
              <el-option label="合格" :value="1" />
              <el-option label="不合格" :value="2" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="editable" type="primary" :loading="saving" @click="save">保存草稿</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
