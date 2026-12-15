<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
type Option = Record<string, any> & { id: number }
type Line = { productId?: number; requestQty: number }
type StockBatch = {
  productId: number
  batchId: number
  batchNo?: string
  expiryDate?: string
  qty: number
  batchManaged?: number
}
type ShipLine = {
  requestLineId: number
  productId: number
  productName: string
  approvedQty: number
  batchId?: number
  batches: StockBatch[]
}

const statusText: Record<number, string> = {
  1: '草稿', 2: '已提交', 3: '已审批', 4: '已驳回', 5: '已分配',
  6: '已发货', 7: '已收货', 8: '已关闭', 9: '已取消',
}
const rows = ref<Row[]>([])
const total = ref(0)
const companies = ref<Option[]>([])
const stores = ref<Option[]>([])
const products = ref<Option[]>([])
const warehouses = ref<Option[]>([])
const query = reactive({
  current: 1, size: 20, requestNo: '', storeId: undefined as number | undefined,
  status: undefined as number | undefined, startDate: '', endDate: '',
})
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const detail = ref<Row | null>(null)
const form = reactive({
  id: undefined as number | undefined,
  companyId: undefined as number | undefined,
  storeId: undefined as number | undefined,
  requestDate: new Date().toISOString().slice(0, 10),
  remark: '',
  lines: [] as Line[],
})
const approveVisible = ref(false)
const approveTarget = ref<Row | null>(null)
const approveRemark = ref('')
const approveLines = ref<{ lineId: number; approvedQty: number }[]>([])
const aiVisible = ref(false)
const aiResult = ref<Record<string, any> | null>(null)
const aiLoading = ref(false)
const shipVisible = ref(false)
const shipTarget = ref<Row | null>(null)
const shipWarehouseId = ref<number | undefined>()
const shipLines = ref<ShipLine[]>([])

function params() {
  return {
    current: query.current, size: query.size,
    ...(query.requestNo ? { requestNo: query.requestNo } : {}),
    ...(query.storeId ? { storeId: query.storeId } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  const page = await erpApi.page<Row>('replenishments', params()) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadOptions() {
  const [companyPage, storePage, productPage, warehousePage] = await Promise.all([
    erpApi.page<Option>('companies', { current: 1, size: 10_000 }),
    erpApi.page<Option>('stores', { current: 1, size: 10_000, status: 1 }),
    erpApi.page<Option>('products', { current: 1, size: 10_000, status: 1 }),
    erpApi.page<Option>('warehouses', { current: 1, size: 10_000, warehouseType: 1, status: 1 }),
  ])
  companies.value = companyPage.records ?? []
  stores.value = storePage.records ?? []
  products.value = productPage.records ?? []
  warehouses.value = warehousePage.records ?? []
}

function name(options: Option[], id?: number) {
  return options.find((item) => item.id === id)?.name ?? id ?? '-'
}

function resetForm() {
  form.id = undefined
  form.companyId = companies.value[0]?.id
  form.storeId = undefined
  form.requestDate = new Date().toISOString().slice(0, 10)
  form.remark = ''
  form.lines = [{ requestQty: 1 }]
}

function openCreate() {
  resetForm()
  editing.value = true
  dialogVisible.value = true
}

async function openDetail(row: Row, edit = false) {
  detail.value = await erpApi.detail<Row>('replenishments', row.id)
  form.id = detail.value.id
  form.companyId = detail.value.companyId
  form.storeId = detail.value.storeId
  form.requestDate = String(detail.value.requestDate ?? '').slice(0, 10)
  form.remark = detail.value.remark ?? ''
  form.lines = (detail.value.lines ?? []).map((line: Record<string, any>) => ({
    productId: line.productId,
    requestQty: Number(line.requestQty),
  }))
  editing.value = edit
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await erpApi.save('replenishments', {
      ...form,
      lines: form.lines.map((line) => ({ ...line, requestQty: Number(line.requestQty) })),
    })
    dialogVisible.value = false
    ElMessage.success('补货申请已保存')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function simpleAction(row: Row, action: 'submit') {
  try {
    await erpApi.action('replenishments', row.id, action)
    ElMessage.success('提交成功')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '提交失败')
  }
}

async function openApprove(row: Row) {
  const value = await erpApi.detail<Row>('replenishments', row.id)
  approveTarget.value = value
  approveRemark.value = ''
  approveLines.value = (value.lines ?? []).map((line: Record<string, any>) => ({
    lineId: line.id, approvedQty: Number(line.requestQty),
  }))
  approveVisible.value = true
}

async function submitApprove() {
  if (!approveTarget.value) return
  try {
    await erpApi.action('replenishments', approveTarget.value.id, 'approve', {
      approveRemark: approveRemark.value,
      lines: approveLines.value,
    })
    approveVisible.value = false
    ElMessage.success('审批完成')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '审批失败')
  }
}

async function openShip(row: Row) {
  shipTarget.value = row
  shipWarehouseId.value = warehouses.value.find((item) =>
    item.companyId === row.companyId && item.warehouseType === 1)?.id
  const value = await erpApi.detail<Row>('replenishments', row.id)
  shipLines.value = (value.lines ?? [])
    .filter((line: Record<string, any>) => Number(line.approvedQty) > 0)
    .map((line: Record<string, any>) => ({
      requestLineId: line.id,
      productId: line.productId,
      productName: name(products.value, line.productId),
      approvedQty: Number(line.approvedQty),
      batchId: undefined,
      batches: [],
    }))
  await loadShipBatches()
  shipVisible.value = true
}

/**
 * 批量加载调拨出库可选批次。
 *
 * <p>所有出库行共用一个库存请求，再按商品拆分并过滤为有库存的批次；保留的已选批次必须仍然存在。
 */
async function loadShipBatches() {
  if (!shipWarehouseId.value) return
  const productIds = [...new Set(shipLines.value.map((line) => line.productId))]
  if (!productIds.length) return
  const rows = await erpApi.get<StockBatch[]>('inventory/adjustments/stock', {
    warehouseId: shipWarehouseId.value, productIds: productIds.join(','),
  })
  const byProduct = new Map<number, StockBatch[]>()
  for (const row of rows ?? []) {
    const list = byProduct.get(row.productId) ?? []
    list.push(row)
    byProduct.set(row.productId, list)
  }
  for (const line of shipLines.value) {
    line.batches = (byProduct.get(line.productId) ?? []).filter((batch) => Number(batch.qty) > 0)
    if (line.batchId && !line.batches.some((batch) => batch.batchId === line.batchId)) {
      line.batchId = undefined
    }
  }
}

async function submitShip() {
  if (!shipTarget.value) return
  try {
    const transfer = await erpApi.action<Record<string, any>>('replenishments', shipTarget.value.id, 'ship', {
      fromWarehouseId: shipWarehouseId.value,
      lines: shipLines.value
        .filter((line) => line.batchId)
        .map((line) => ({ requestLineId: line.requestLineId, batchId: line.batchId })),
    })
    shipVisible.value = false
    ElMessage.success(`调拨出库成功，调拨单号：${transfer.transferNo ?? '-'}`)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '出库失败')
  }
}

async function getAiSuggestion() {
  if (!query.storeId) {
    ElMessage.warning('请先选择门店')
    return
  }
  aiLoading.value = true
  try {
    aiResult.value = await erpApi.post<Record<string, any>>('ai/replenishments/suggest', {
      storeId: query.storeId,
    })
    aiVisible.value = true
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '获取建议失败')
  } finally {
    aiLoading.value = false
  }
}

async function adoptSuggestion() {
  if (!aiResult.value?.suggestionId) return
  await erpApi.action('ai/suggestions', aiResult.value.suggestionId, 'accept')
  resetForm()
  const store = stores.value.find((item) => item.id === query.storeId)
  form.companyId = store?.companyId
  form.storeId = query.storeId
  form.lines = (aiResult.value.items ?? []).map((item: Record<string, any>) => ({
    productId: item.productId,
    requestQty: Math.max(0.0001, Number(item.suggestedQty) + Number(item.currentQty) + Number(item.inTransitQty)),
  }))
  aiVisible.value = false
  editing.value = true
  dialogVisible.value = true
}

async function rejectSuggestion() {
  if (!aiResult.value?.suggestionId) return
  const reason = await ElMessageBox.prompt('请输入拒绝原因', '拒绝建议', {
    inputPattern: /\S+/, inputErrorMessage: '原因不能为空',
  })
  await erpApi.action('ai/suggestions', aiResult.value.suggestionId, 'reject', { reason: reason.value })
  aiVisible.value = false
}

const dialogTitle = computed(() => editing.value
  ? (form.id ? '编辑补货申请' : '新增补货申请')
  : '补货申请详情')

void Promise.all([load(), loadOptions()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>补货申请</h3>
      <el-button :loading="aiLoading" @click="getAiSuggestion">AI 补货建议</el-button>
      <el-button v-permission="'replenishment:request:save'" type="primary" @click="openCreate">新增申请</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.requestNo" placeholder="补货单号" clearable style="width: 180px" />
      <el-select v-model="query.storeId" placeholder="门店" clearable filterable style="width: 190px">
        <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="requestNo" label="补货单号" min-width="170" />
      <el-table-column label="门店"><template #default="{ row }">{{ name(stores, row.storeId) }}</template></el-table-column>
      <el-table-column prop="requestDate" label="申请日期"><template #default="{ row }">{{ String(row.requestDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column prop="approveRemark" label="审批意见" />
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button link @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 1" link type="primary" @click="openDetail(row, true)">编辑</el-button>
          <el-button v-if="row.status === 1" v-permission="'replenishment:request:submit'" link type="primary" @click="simpleAction(row, 'submit')">提交</el-button>
          <el-button v-if="row.status === 2" v-permission="'replenishment:request:approve'" link type="success" @click="openApprove(row)">审批</el-button>
          <el-button v-if="row.status === 3" v-permission="'replenishment:request:ship'" link type="warning" @click="openShip(row)">调拨出库</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px">
      <el-form :model="form" label-width="100px" :disabled="!editing">
        <div class="form-grid">
          <el-form-item label="所属公司" required>
            <el-select v-model="form.companyId" style="width: 100%">
              <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="门店" required>
            <el-select v-model="form.storeId" filterable style="width: 100%">
              <el-option v-for="item in stores.filter((item) => item.companyId === form.companyId)" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="申请日期" required><el-date-picker v-model="form.requestDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
        </div>
        <div v-if="editing" class="toolbar">
          <strong>补货明细</strong>
          <el-button plain type="primary" @click="form.lines.push({ requestQty: 1 })">添加商品</el-button>
        </div>
        <el-table v-if="editing" :data="form.lines" border>
          <el-table-column label="商品" min-width="240">
            <template #default="{ row }">
              <el-select v-model="row.productId" filterable style="width: 100%">
                <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="申请数量（目标库存）" width="190">
            <template #default="{ row }"><el-input-number v-model="row.requestQty" :min="0.0001" :precision="4" :controls="false" /></template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }"><el-button link type="danger" @click="form.lines.splice($index, 1)">删除</el-button></template>
          </el-table-column>
        </el-table>
        <el-table v-else-if="detail" :data="detail.lines ?? []" border>
          <el-table-column label="商品"><template #default="{ row }">{{ name(products, row.productId) }}</template></el-table-column>
          <el-table-column prop="currentQty" label="当前库存" />
          <el-table-column prop="inTransitQty" label="在途" />
          <el-table-column prop="suggestedQty" label="建议补货" />
          <el-table-column prop="requestQty" label="申请数量" />
          <el-table-column prop="approvedQty" label="审批数量" />
        </el-table>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="editing" type="primary" :loading="saving" @click="save">保存草稿</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="approveVisible" title="补货审批" width="760px">
      <el-input v-model="approveRemark" placeholder="审批意见" />
      <el-table :data="approveLines" border style="margin-top: 12px">
        <el-table-column label="商品">
          <template #default="{ row }">{{ name(products, approveTarget?.lines?.find((line: any) => line.id === row.lineId)?.productId) }}</template>
        </el-table-column>
        <el-table-column label="申请数量">
          <template #default="{ row }">{{ approveTarget?.lines?.find((line: any) => line.id === row.lineId)?.requestQty }}</template>
        </el-table-column>
        <el-table-column label="批准数量" width="180">
          <template #default="{ row }"><el-input-number v-model="row.approvedQty" :min="0" :precision="4" :controls="false" /></template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApprove">确认审批</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="shipVisible" title="调拨出库" width="760px">
      <el-form label-width="100px">
        <el-form-item label="调出配送仓" required>
          <el-select v-model="shipWarehouseId" style="width: 100%" @change="loadShipBatches">
            <el-option v-for="item in warehouses.filter((item) => item.companyId === shipTarget?.companyId && item.warehouseType === 1)"
                       :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <el-table :data="shipLines" border size="small">
        <el-table-column prop="productName" label="商品" min-width="180" />
        <el-table-column prop="approvedQty" label="批准数量" width="110" />
        <el-table-column label="出库批次（不选则按先到期先出）" min-width="260">
          <template #default="{ row }">
            <el-select v-model="row.batchId" clearable filterable placeholder="自动分配" style="width: 100%">
              <el-option v-for="batch in row.batches" :key="batch.batchId"
                         :label="`${batch.batchNo || '无批号'} / 库存 ${batch.qty}${batch.expiryDate ? ' / 效期 ' + batch.expiryDate : ''}`"
                         :value="batch.batchId" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip">确认出库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="aiVisible" title="AI 补货建议" width="1100px">
      <el-alert :title="aiResult?.fallback ? '当前为公式降级建议' : 'AI 已结合销售趋势给出建议，采纳后仍可人工调整'"
                :type="aiResult?.fallback ? 'warning' : 'success'" :closable="false" />
      <el-table :data="aiResult?.items ?? []" border style="margin-top: 12px">
        <el-table-column label="商品"><template #default="{ row }">{{ row.productCode }} - {{ row.productName }}</template></el-table-column>
        <el-table-column prop="currentQty" label="当前库存" />
        <el-table-column prop="inTransitQty" label="在途" />
        <el-table-column prop="avgDailySales" label="日均销量" />
        <el-table-column prop="expiryRiskQty" label="临期库存" />
        <el-table-column prop="formulaQty" label="公式基线" />
        <el-table-column prop="suggestedQty" label="建议补货" />
        <el-table-column prop="reason" label="依据" min-width="260" />
      </el-table>
      <template #footer>
        <el-button type="danger" plain @click="rejectSuggestion">拒绝</el-button>
        <el-button type="primary" @click="adoptSuggestion">采纳并创建申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
