<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
type Option = Record<string, any> & { id: number }
type StockRow = {
  productId: number
  batchId: number
  batchNo?: string
  qty: number
  unitCost?: number
  expiryDate?: string
  batchManaged?: number
}
type AdjustLine = {
  productId?: number
  batchId?: number
  qty: number
  unitCost: number
  reason: string
  batches: StockRow[]
  batchManaged?: number
}

const typeText: Record<number, string> = { 1: '盘盈', 2: '盘亏', 3: '报损' }
const statusText: Record<number, string> = { 1: '草稿', 2: '已过账', 3: '已取消' }
const rows = ref<Row[]>([])
const total = ref(0)
const companies = ref<Option[]>([])
const warehouses = ref<Option[]>([])
const products = ref<Option[]>([])
const query = reactive({
  current: 1, size: 20, companyId: undefined as number | undefined,
  adjustNo: '', warehouseId: undefined as number | undefined,
  adjustType: undefined as number | undefined, status: undefined as number | undefined,
})
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detail = ref<Row | null>(null)
const editing = ref(false)
const form = reactive({
  id: undefined as number | undefined,
  companyId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  adjustType: 1,
  adjustDate: new Date().toISOString().slice(0, 10),
  reason: '',
  lines: [] as AdjustLine[],
})
const formWarehouses = computed(() => warehouses.value.filter((item) => item.companyId === form.companyId))

async function load() {
  const page = await erpApi.page<Row>('inventory/adjustments', {
    ...query,
    ...(query.adjustNo ? { adjustNo: query.adjustNo } : {}),
    ...(query.companyId ? { companyId: query.companyId } : {}),
    ...(query.warehouseId ? { warehouseId: query.warehouseId } : {}),
    ...(query.adjustType !== undefined ? { adjustType: query.adjustType } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadOptions() {
  const [companyPage, warehousePage, productPage] = await Promise.all([
    erpApi.page<Option>('companies', { current: 1, size: 10_000 }),
    erpApi.page<Option>('warehouses', { current: 1, size: 10_000, status: 1 }),
    erpApi.page<Option>('products', { current: 1, size: 10_000, status: 1 }),
  ])
  companies.value = companyPage.records ?? []
  warehouses.value = warehousePage.records ?? []
  products.value = productPage.records ?? []
}

function warehouseName(id?: number) {
  return warehouses.value.find((item) => item.id === id)?.name ?? id ?? '-'
}

function typeName(value?: number) {
  return value === undefined ? '-' : (typeText[value] ?? value)
}

function statusName(value?: number) {
  return value === undefined ? '-' : (statusText[value] ?? value)
}

function resetForm() {
  form.id = undefined
  form.companyId = companies.value[0]?.id
  form.warehouseId = warehouses.value.find((item) => item.companyId === form.companyId)?.id
  form.adjustType = 1
  form.adjustDate = new Date().toISOString().slice(0, 10)
  form.reason = ''
  form.lines = [newLine()]
}

function newLine(): AdjustLine {
  return { qty: 1, unitCost: 0, reason: '', batches: [] }
}

function openCreate() {
  resetForm()
  editing.value = true
  dialogVisible.value = true
}

async function openEdit(row: Row) {
  const value = await erpApi.detail<Row>('inventory/adjustments', row.id)
  form.id = value.id
  form.companyId = value.companyId
  form.warehouseId = value.warehouseId
  form.adjustType = value.adjustType
  form.adjustDate = String(value.adjustDate ?? '').slice(0, 10)
  form.reason = value.reason ?? ''
  form.lines = (value.lines ?? []).map((line: Record<string, any>) => ({
    productId: line.productId, batchId: line.batchId || undefined,
    qty: Number(line.qty), unitCost: Number(line.unitCost ?? 0), reason: line.reason ?? '', batches: [],
  }))
  await reloadAllBatches()
  editing.value = true
  dialogVisible.value = true
}

async function openDetail(row: Row) {
  detail.value = await erpApi.detail<Row>('inventory/adjustments', row.id)
  detailVisible.value = true
}

async function loadBatches(line: AdjustLine) {
  if (!form.warehouseId || !line.productId) {
    line.batches = []
    return
  }
  const stock = await erpApi.get<StockRow[]>('inventory/adjustments/stock', {
    warehouseId: form.warehouseId, productId: line.productId,
  })
  line.batches = stock ?? []
  line.batchManaged = line.batches[0]?.batchManaged ?? products.value.find((item) => item.id === line.productId)?.batchManaged
  if (line.batchId && !line.batches.some((batch) => batch.batchId === line.batchId)) {
    line.batchId = undefined
  }
  if (line.batchManaged !== 1 && line.batchId === 0) line.batchId = undefined
}

/**
 * 整单批量回填库存批次。
 *
 * <p>对明细商品 ID 去重后一次请求全部库存，再按商品分组回填；原先已选批次若不再可用则清空，
 * 避免逐行并发查询以及仓库切换后保留失效批次。
 */
async function reloadAllBatches() {
  if (!form.warehouseId) return
  const productIds = [...new Set(form.lines.map((line) => line.productId).filter((id): id is number => !!id))]
  if (!productIds.length) return
  const stock = await erpApi.get<StockRow[]>('inventory/adjustments/stock', {
    warehouseId: form.warehouseId, productIds: productIds.join(','),
  })
  const byProduct = new Map<number, StockRow[]>()
  for (const row of stock ?? []) {
    const list = byProduct.get(row.productId) ?? []
    list.push(row)
    byProduct.set(row.productId, list)
  }
  for (const line of form.lines) {
    line.batches = byProduct.get(line.productId ?? -1) ?? []
    line.batchManaged = line.batches[0]?.batchManaged
      ?? products.value.find((item) => item.id === line.productId)?.batchManaged
    if (line.batchId && !line.batches.some((batch) => batch.batchId === line.batchId)) {
      line.batchId = undefined
    }
  }
}

async function save() {
  try {
    await erpApi.save('inventory/adjustments', {
      id: form.id,
      companyId: form.companyId,
      warehouseId: form.warehouseId,
      adjustType: form.adjustType,
      adjustDate: form.adjustDate,
      reason: form.reason,
      lines: form.lines.map((line) => ({
        productId: line.productId,
        batchId: line.batchManaged === 1 ? line.batchId : 0,
        qty: line.qty,
        unitCost: form.adjustType === 1 ? line.unitCost : 0,
        reason: line.reason,
      })),
    })
    dialogVisible.value = false
    ElMessage.success('保存成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}

async function action(row: Row, name: string) {
  await ElMessageBox.confirm(`确认${name === 'post' ? '过账' : '取消'}该库存调整单？`, '提示', { type: 'warning' })
  try {
    await erpApi.action('inventory/adjustments', row.id, name)
    ElMessage.success(name === 'post' ? '过账成功' : '已取消')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

async function loadInitial() {
  await loadOptions()
  await load()
}

void loadInitial()
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>库存调整</h3>
      <el-button v-permission="'inventory:adjust:save'" type="primary" @click="openCreate">新增调整单</el-button>
    </div>
    <div class="toolbar">
      <el-select v-model="query.companyId" placeholder="公司" clearable style="width: 170px">
        <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.warehouseId" placeholder="仓库" clearable filterable style="width: 190px">
        <el-option v-for="item in warehouses" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.adjustType" placeholder="类型" clearable style="width: 110px">
        <el-option v-for="(text, value) in typeText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 110px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-input v-model="query.adjustNo" placeholder="调整单号" clearable style="width: 190px" @keyup.enter="load" />
      <el-button @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="adjustNo" label="调整单号" min-width="170" />
      <el-table-column label="仓库"><template #default="{ row }">{{ row.warehouseName ?? warehouseName(row.warehouseId) }}</template></el-table-column>
      <el-table-column label="类型" width="90"><template #default="{ row }">{{ typeName(row.adjustType) }}</template></el-table-column>
      <el-table-column label="日期" width="120"><template #default="{ row }">{{ String(row.adjustDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column label="状态" width="90"><template #default="{ row }">{{ statusName(row.status) }}</template></el-table-column>
      <el-table-column prop="reason" label="原因" min-width="160" />
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <template v-if="row.status === 1">
            <el-button v-permission="'inventory:adjust:save'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-permission="'inventory:adjust:post'" link type="success" @click="action(row, 'post')">过账</el-button>
            <el-button v-permission="'inventory:adjust:cancel'" link type="danger" @click="action(row, 'cancel')">取消</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current"
                   @current-change="query.current = $event; load()" />

    <el-dialog v-model="dialogVisible" :title="editing ? '库存调整单' : '详情'" width="1000px">
      <el-form :model="form" label-width="90px">
        <div class="form-grid">
          <el-form-item label="公司" required>
            <el-select v-model="form.companyId" disabled style="width: 100%">
              <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="仓库" required>
            <el-select v-model="form.warehouseId" style="width: 100%" @change="reloadAllBatches">
              <el-option v-for="item in formWarehouses" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="调整类型" required>
            <el-select v-model="form.adjustType" style="width: 100%">
              <el-option label="盘盈" :value="1" /><el-option label="盘亏" :value="2" /><el-option label="报损" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="调整日期" required>
            <el-date-picker v-model="form.adjustDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="原因"><el-input v-model="form.reason" /></el-form-item>
      </el-form>
      <div class="toolbar"><el-button type="primary" plain @click="form.lines.push(newLine())">增加明细</el-button></div>
      <el-table :data="form.lines" border size="small">
        <el-table-column label="商品" min-width="190">
          <template #default="{ row }">
            <el-select v-model="row.productId" filterable style="width: 100%" @change="loadBatches(row)">
              <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="批次" min-width="190">
          <template #default="{ row }">
            <el-select v-if="row.batchManaged === 1" v-model="row.batchId" filterable style="width: 100%">
              <el-option v-for="batch in row.batches" :key="batch.batchId"
                         :label="`${batch.batchNo || '无批号'} / 库存 ${batch.qty}${batch.expiryDate ? ' / ' + batch.expiryDate.slice(0, 10) : ''}`"
                         :value="batch.batchId" />
            </el-select>
            <span v-else class="hint">非批次商品</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="130">
          <template #default="{ row }"><el-input-number v-model="row.qty" :min="0.0001" :precision="4" :controls="false" /></template>
        </el-table-column>
        <el-table-column v-if="form.adjustType === 1" label="单位成本" width="130">
          <template #default="{ row }"><el-input-number v-model="row.unitCost" :min="0" :precision="4" :controls="false" /></template>
        </el-table-column>
        <el-table-column label="行原因" min-width="150"><template #default="{ row }"><el-input v-model="row.reason" /></template></el-table-column>
        <el-table-column label="操作" width="70">
          <template #default="{ $index }"><el-button link type="danger" @click="form.lines.splice($index, 1)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存草稿</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" :title="`库存调整单 ${detail?.adjustNo ?? ''}`" width="900px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="仓库">{{ detail?.warehouseName ?? warehouseName(detail?.warehouseId) }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ typeName(detail?.adjustType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusName(detail?.status) }}</el-descriptions-item>
        <el-descriptions-item label="原因" :span="3">{{ detail?.reason ?? '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail?.lines ?? []" border style="margin-top: 12px">
        <el-table-column label="商品"><template #default="{ row }">{{ row.productCode }} - {{ row.productName }}</template></el-table-column>
        <el-table-column prop="batchNo" label="批号" />
        <el-table-column prop="qty" label="数量" />
        <el-table-column prop="unitCost" label="单位成本" />
        <el-table-column prop="amount" label="金额" />
        <el-table-column prop="reason" label="行原因" />
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0 18px; }
.hint { color: #909399; }
</style>
