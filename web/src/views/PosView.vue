<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi, systemApi } from '@/api/erp'
import { useOfflineStore, type OfflineProduct, type SyncResult } from '@/stores/offline'
import { useAuthStore } from '@/stores/auth'
import type { PageResult } from '@/types/api'

type Product = OfflineProduct & {
  productId: number
  retailPrice: string | number
  stockQty?: string | number
  saleable?: boolean
  hint?: string
  unit?: string
  batchManaged?: number
  barcode?: string
  packageUnit?: string
  conversionRate?: number
}
type Shift = { id: number; storeId: number; expectedCash?: number; actualCash?: number; cashDiff?: number }
interface CartItem {
  lineKey: string
  productId: number
  name: string
  batchId?: number
  batchNo?: string
  retailPrice: number
  unitQty: number
  conversionRate: number
  unit: string
}
interface BatchRow { batchId: number; batchNo?: string; expiryDate?: string; qty: string | number; expired?: boolean }
interface Payment { method: number; amount: number; transactionNo?: string }
interface ReturnLine { productId: number; name?: string; originalQty: number; returnQty: number; retailPrice: number }

const offline = useOfflineStore()
const auth = useAuthStore()
const stores = ref<Record<string, any>[]>([])
const builtInMethodLabels: Record<number, string> = { 1: '现金', 2: '微信', 3: '支付宝' }
const paymentMethods = ref([
  { label: '现金', value: 1 }, { label: '微信', value: 2 }, { label: '支付宝', value: 3 },
])
const storeId = ref<number | undefined>()
const shift = ref<Shift | null>(null)
const openingCash = ref(0)
const actualCash = ref(0)
const cashDiffReason = ref('')
const keyword = ref('')
const scanInput = ref<HTMLInputElement>()
const products = ref<Product[]>([])
const lines = ref<CartItem[]>([])
const selectedLine = ref(-1)
const payments = ref<Payment[]>([{ method: 1, amount: 0 }])
const lastSale = ref<Record<string, any> | null>(null)
const mode = ref<'sale' | 'return' | 'history'>('sale')
const syncMessage = ref('')
const syncResult = ref<SyncResult | null>(null)
const syncVisible = ref(false)
const batchVisible = ref(false)
const batchRows = ref<BatchRow[]>([])
const batchProduct = ref<Product | null>(null)
const batchUsePackage = ref(false)
const returnLookupNo = ref('')
const returnCandidates = ref<Record<string, any>[]>([])
const returnOriginal = ref<Record<string, any> | null>(null)
const returnLines = ref<ReturnLine[]>([])
const returnPaymentMethod = ref(1)
const historyLoading = ref(false)
const historyRows = ref<Record<string, any>[]>([])
const historyTotal = ref(0)
const historyQuery = reactive({
  current: 1, size: 20, saleNo: '', startDate: '', endDate: '', saleType: undefined as number | undefined,
})
const HELD_KEY = 'therp:pos:held'
const SHIFT_KEY = 'therp:pos:shift'

const baseQty = (line: CartItem) => Number((line.unitQty * line.conversionRate).toFixed(4))
const total = computed(() => lines.value.reduce((sum, line) => sum + line.retailPrice * baseQty(line), 0))
const paidTotal = computed(() => payments.value.reduce((sum, payment) => sum + Number(payment.amount || 0), 0))
const returnTotal = computed(() => returnLines.value.reduce((sum, line) =>
  sum + line.returnQty * line.retailPrice, 0))
const storeName = computed(() => stores.value.find((store) => store.id === storeId.value)?.name ?? storeId.value ?? '-')

function money(value: unknown) {
  return Number(value ?? 0).toFixed(2)
}

function escapeHtml(value: unknown) {
  return String(value ?? '').replace(/[&<>"']/g, (char) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
  }[char] as string))
}

async function loadStores() {
  try {
    const page = await erpApi.page<Record<string, any>>('stores', { current: 1, size: 10_000, status: 1 })
    stores.value = page.records ?? []
    storeId.value ??= stores.value[0]?.id
  } catch {
    stores.value = []
  }
}

async function loadPaymentMethods() {
  try {
    const options = await systemApi.get<{ label: string; value: string }[]>(
      'dict', 'options/ERP_PAYMENT_METHOD')
    if (options.length) {
      paymentMethods.value = options.map((item) => ({ label: item.label, value: Number(item.value) }))
    }
  } catch {
    // 字典接口异常时使用系统内置支付方式
  }
}

async function loadShift() {
  shift.value = null
  if (!storeId.value) return
  if (!offline.online) {
    const saved = JSON.parse(localStorage.getItem(SHIFT_KEY) ?? 'null') as Shift | null
    shift.value = saved?.storeId === storeId.value ? saved : null
    return
  }
  try {
    shift.value = await erpApi.post<Shift>('pos/shifts/current', storeId.value)
    if (shift.value) localStorage.setItem(SHIFT_KEY, JSON.stringify(shift.value))
    else localStorage.removeItem(SHIFT_KEY)
  } catch {
    shift.value = null
  }
}

async function cacheCatalog() {
  if (!storeId.value || !offline.online) return
  try {
    const list = await erpApi.get<Product[]>('pos/products', { storeId: storeId.value, keyword: '' })
    await offline.cacheCatalog(storeId.value, list)
  } catch {
    // 商品快照只用于离线检索，不阻断在线收银
  }
}

async function openShift() {
  if (!storeId.value) {
    ElMessage.warning('请选择门店')
    return
  }
  try {
    shift.value = await erpApi.post<Shift>('pos/shifts/open', {
      storeId: storeId.value, openingCash: openingCash.value,
    })
    localStorage.setItem(SHIFT_KEY, JSON.stringify(shift.value))
    ElMessage.success('开班成功')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '开班失败')
  }
}

async function closeShift() {
  if (!shift.value) return
  try {
    const closed = await erpApi.action<Shift>('pos/shifts', shift.value.id, 'close', {
      actualCash: actualCash.value,
      cashDiffReason: cashDiffReason.value,
    })
    ElMessage.success(`关班成功，现金差异 ${money(closed.cashDiff)} 元`)
    shift.value = null
    cashDiffReason.value = ''
    localStorage.removeItem(SHIFT_KEY)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '关班失败')
  }
}

async function search(scan = false) {
  if (!storeId.value) {
    ElMessage.warning('请选择门店')
    return
  }
  if (!offline.online) {
    const cached = await offline.cachedCatalog(storeId.value)
    const key = keyword.value.trim().toLowerCase()
    products.value = cached.filter((product) =>
      !key || String(product.code ?? '').toLowerCase().includes(key)
      || String(product.name ?? '').toLowerCase().includes(key)
      || String(product.barcode ?? '').toLowerCase().includes(key))
    if (scan && products.value.length === 1) await addProduct(products.value[0], true)
    return
  }
  try {
    products.value = await erpApi.get<Product[]>('pos/products', {
      storeId: storeId.value, keyword: keyword.value.trim(),
    })
    if (scan && products.value.length === 1) await addProduct(products.value[0], true)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '商品查询失败')
  }
}

async function addProduct(product: Product, scanned = false) {
  if (product.saleable === false) {
    ElMessage.warning(product.hint || '商品不可销售')
    return
  }
  if (product.batchManaged === 1 && offline.online) {
    try {
      const stock = await erpApi.get<BatchRow[]>('pos/stock', {
        storeId: storeId.value, productId: product.productId,
      })
      batchRows.value = stock.filter((row) => !row.expired && Number(row.qty) > 0)
      batchProduct.value = product
      batchUsePackage.value = scanned
      batchVisible.value = true
    } catch (error) {
      ElMessage.error(error instanceof Error ? error.message : '批次查询失败')
    }
    return
  }
  pushLine(product, scanned)
}

function pushLine(product: Product, scanned = false, batch?: BatchRow) {
  const usePackage = scanned && product.barcode && keyword.value.trim() === product.barcode
  const conversionRate = usePackage ? Math.max(Number(product.conversionRate ?? 1), 1) : 1
  const unit = usePackage ? (product.packageUnit || product.unit || '件') : (product.unit || '份')
  const lineKey = `${product.productId}:${batch?.batchId ?? 0}:${conversionRate}:${unit}`
  const existing = lines.value.find((line) => line.lineKey === lineKey)
  if (existing) {
    existing.unitQty += 1
  } else {
    lines.value.push({
      lineKey,
      productId: product.productId,
      name: product.name || String(product.productId),
      batchId: batch?.batchId,
      batchNo: batch?.batchNo,
      retailPrice: Number(product.retailPrice ?? 0),
      unitQty: 1,
      conversionRate,
      unit,
    })
  }
  if (payments.value.length === 1) payments.value[0].amount = total.value
}

function chooseBatch(batch: BatchRow) {
  if (!batchProduct.value) return
  pushLine(batchProduct.value, batchUsePackage.value, batch)
  batchVisible.value = false
}

function removeLine(index: number) {
  lines.value.splice(index, 1)
  if (selectedLine.value >= lines.value.length) selectedLine.value = lines.value.length - 1
}

function resetCheckout() {
  lines.value = []
  selectedLine.value = -1
  payments.value = [{ method: 1, amount: 0 }]
  keyword.value = ''
  void nextTick(() => scanInput.value?.focus())
}

function addPayment(method = 1) {
  payments.value.push({ method, amount: 0 })
}

async function submitSale() {
  if (!shift.value || !lines.value.length) {
    ElMessage.warning('请先开班并添加商品')
    return
  }
  if (Math.abs(paidTotal.value - total.value) > 0.005) {
    ElMessage.warning('支付合计必须等于应收金额')
    return
  }
  if (!offline.online && payments.value.some((payment) => payment.method !== 1)) {
    ElMessage.warning('离线销售仅支持现金支付')
    return
  }
  const clientSaleId = crypto.randomUUID()
  const now = new Date()
  const bizDate = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
  const payload = {
    clientSaleId,
    storeId: storeId.value,
    shiftId: shift.value.id,
    bizDate,
    offline: !offline.online,
    items: lines.value.map((line) => ({
      productId: line.productId,
      batchId: line.batchId,
      qty: baseQty(line),
      retailPrice: line.retailPrice,
    })),
    payments: payments.value.map((payment) => ({
      method: payment.method,
      amount: Number(payment.amount),
      transactionNo: payment.transactionNo,
    })),
  }
  try {
    if (offline.online) {
      const posted = await erpApi.post<{ saleId: number }>('pos/sales', payload)
      lastSale.value = await erpApi.get<Record<string, any>>(`pos/sales/${posted.saleId}`)
      ElMessage.success('销售成功')
    } else {
      await offline.enqueue({ clientSaleId, payload, createdAt: now.getTime() })
      ElMessage.success('已离线保存，联网后请同步')
    }
    resetCheckout()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '销售失败')
  }
}

async function syncOffline() {
  try {
    syncResult.value = await offline.sync()
    syncVisible.value = true
    syncMessage.value = `成功 ${syncResult.value.successCount ?? 0} 笔，失败 ${syncResult.value.failedCount ?? 0} 笔`
    if (syncResult.value.failedCount) ElMessage.warning('存在同步失败或库存冲突，请查看明细')
    else ElMessage.success('离线销售已全部同步')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '同步失败')
  }
}

async function resolveConflict(item: { clientSaleId: string; saleId?: number }) {
  if (!item.saleId) return
  await ElMessageBox.confirm('处理冲突会删除冲突占位单，请确认已补足库存。处理后自动重新同步。', '处理离线冲突', {
    type: 'warning',
  })
  try {
    await erpApi.action('pos/sales', item.saleId, 'conflict/resolve')
    await syncOffline()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '处理失败')
  }
}

async function printReceipt(saleOverride?: Record<string, any>) {
  const sale = saleOverride ?? lastSale.value
  if (!sale) {
    ElMessage.warning('请先完成一笔销售或退货')
    return
  }
  const win = window.open('', '_blank', 'width=380,height=720')
  if (!win) {
    ElMessage.warning('请允许弹出窗口后重试')
    return
  }
  try {
    if (sale.id) await erpApi.action('pos/sales', sale.id, 'print')
  } catch {
    // 打印审计不阻断小票输出
  }
  const items = (sale.lines ?? []).map((line: Record<string, any>) =>
    `<div>${escapeHtml(line.productName ?? line.productId)} × ${escapeHtml(line.qty)}　¥${money(Number(line.retailPrice ?? 0) * Number(line.qty ?? 0))}</div>`).join('')
  const paymentText = (sale.payments ?? []).map((payment: Record<string, any>) =>
    `<div>${paymentMethods.value.find((item) => item.value === payment.paymentMethod)?.label ?? builtInMethodLabels[payment.paymentMethod] ?? payment.paymentMethod}：¥${money(payment.amount)}</div>`).join('')
  win.document.write(`<html><head><title>小票</title><style>body{font-family:monospace;width:80mm;margin:8mm}div{line-height:1.55}</style></head><body>
    <h3>连锁零售 ERP</h3><div>门店：${escapeHtml(storeName.value)}</div>
    <div>单号：${escapeHtml(sale.saleNo ?? sale.id ?? '')}</div><div>时间：${escapeHtml(sale.createTime ?? '')}</div>
    <div>收银员：${escapeHtml(auth.session?.account ?? '')}</div>
    ${sale.saleType === 2 ? '<div>【退货】</div>' : ''}${sale.offlineFlag === 1 ? '<div>【离线销售】</div>' : ''}
    <hr/>${items}<hr/><div>合计：¥${money(sale.grossAmount ?? 0)}</div>${paymentText}
    <button onclick="window.print()">打印</button></body></html>`)
  win.document.close()
}

function holdCart() {
  if (!lines.value.length) return
  const held = JSON.parse(localStorage.getItem(HELD_KEY) ?? '[]') as Record<string, any>[]
  held.push({ lines: lines.value, payments: payments.value, time: Date.now() })
  localStorage.setItem(HELD_KEY, JSON.stringify(held.slice(-20)))
  resetCheckout()
  ElMessage.success('已挂单')
}

function resumeCart() {
  const held = JSON.parse(localStorage.getItem(HELD_KEY) ?? '[]') as Record<string, any>[]
  const value = held.pop()
  if (!value) {
    ElMessage.info('没有待取订单')
    return
  }
  lines.value = value.lines ?? []
  payments.value = value.payments ?? [{ method: 1, amount: total.value }]
  localStorage.setItem(HELD_KEY, JSON.stringify(held))
  ElMessage.success('已取单')
}

async function lookupReturn() {
  try {
    const page = await erpApi.get<PageResult<Record<string, any>>>('pos/sales', {
      current: 1, size: 20, storeId: storeId.value, saleNo: returnLookupNo.value || undefined,
      saleType: 1, status: 1,
    })
    returnCandidates.value = page.records ?? []
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询原销售单失败')
  }
}

async function selectReturnSale(row: Record<string, any>) {
  try {
    returnOriginal.value = await erpApi.get<Record<string, any>>(`pos/sales/${row.id}`)
    const grouped = new Map<number, ReturnLine>()
    for (const line of returnOriginal.value.lines ?? []) {
      const existing = grouped.get(line.productId)
      if (existing) existing.originalQty += Number(line.qty)
      else grouped.set(line.productId, {
        productId: line.productId,
        name: line.productName,
        originalQty: Number(line.qty),
        returnQty: 0,
        retailPrice: Number(line.retailPrice),
      })
    }
    returnLines.value = [...grouped.values()]
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载原单失败')
  }
}

async function submitReturn() {
  if (!shift.value || !returnOriginal.value) {
    ElMessage.warning('请先开班并选择原销售单')
    return
  }
  const items = returnLines.value.filter((line) => line.returnQty > 0)
    .map((line) => ({ productId: line.productId, qty: line.returnQty }))
  if (!items.length || returnTotal.value <= 0) {
    ElMessage.warning('请填写退货数量')
    return
  }
  try {
    const posted = await erpApi.post<{ saleId: number }>('pos/sales/return', {
      clientSaleId: crypto.randomUUID(),
      storeId: storeId.value,
      shiftId: shift.value.id,
      originalSaleId: returnOriginal.value.id,
      items,
      payments: [{ method: returnPaymentMethod.value, amount: returnTotal.value }],
    })
    lastSale.value = await erpApi.get<Record<string, any>>(`pos/sales/${posted.saleId}`)
    ElMessage.success('退货成功')
    returnLines.value = []
    returnOriginal.value = null
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '退货失败')
  }
}

async function loadHistory() {
  historyLoading.value = true
  try {
    const page = await erpApi.get<PageResult<Record<string, any>>>('pos/sales', {
      current: historyQuery.current, size: historyQuery.size,
      storeId: storeId.value,
      ...(historyQuery.saleNo ? { saleNo: historyQuery.saleNo } : {}),
      ...(historyQuery.startDate ? { startDate: historyQuery.startDate } : {}),
      ...(historyQuery.endDate ? { endDate: historyQuery.endDate } : {}),
      ...(historyQuery.saleType !== undefined ? { saleType: historyQuery.saleType } : {}),
    })
    historyRows.value = page.records ?? []
    historyTotal.value = page.total ?? 0
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '销售查询失败')
  } finally {
    historyLoading.value = false
  }
}

async function showHistoryDetail(row: Record<string, any>) {
  try {
    lastSale.value = await erpApi.get<Record<string, any>>(`pos/sales/${row.id}`)
    await ElMessageBox.alert(
      `<div style="max-height:360px;overflow:auto">${escapeHtml(JSON.stringify(lastSale.value, null, 2)).replace(/\n/g, '<br/>')}</div>`,
      `销售单 ${row.saleNo ?? row.id}`, { dangerouslyUseHTMLString: true },
    )
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '详情加载失败')
  }
}

function handleShortcut(event: KeyboardEvent) {
  if (mode.value !== 'sale') return
  if (event.key === 'F2') {
    event.preventDefault()
    const target = lines.value[selectedLine.value >= 0 ? selectedLine.value : lines.value.length - 1]
    if (target) target.unitQty += 1
  } else if (event.key === 'F3') {
    event.preventDefault()
    removeLine(selectedLine.value >= 0 ? selectedLine.value : lines.value.length - 1)
  } else if (event.key === 'F4') {
    event.preventDefault()
    void submitSale()
  } else if (event.key === 'F8') {
    event.preventDefault()
    holdCart()
  } else if (event.key === 'F9') {
    event.preventDefault()
    resumeCart()
  }
}

watch(storeId, async () => {
  resetCheckout()
  await Promise.all([loadShift(), cacheCatalog()])
  if (mode.value === 'history') await loadHistory()
})
watch(total, (value) => {
  if (payments.value.length === 1) payments.value[0].amount = Number(value.toFixed(2))
})
watch(mode, (value) => {
  if (value === 'history') void loadHistory()
  if (value === 'sale') void nextTick(() => scanInput.value?.focus())
})

onMounted(async () => {
  await Promise.all([loadStores(), loadPaymentMethods()])
  await Promise.all([loadShift(), cacheCatalog()])
  window.addEventListener('keydown', handleShortcut)
  await nextTick(() => scanInput.value?.focus())
})
onBeforeUnmount(() => window.removeEventListener('keydown', handleShortcut))
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>POS 收银</h3>
      <el-tag :type="offline.online ? 'success' : 'danger'">{{ offline.online ? '在线' : '离线模式' }}</el-tag>
      <el-radio-group v-model="mode">
        <el-radio-button value="sale">收银</el-radio-button>
        <el-radio-button value="return">退货</el-radio-button>
        <el-radio-button value="history">销售查询</el-radio-button>
      </el-radio-group>
    </div>
    <div class="toolbar">
      <span>门店</span>
      <el-select v-model="storeId" filterable style="width: 220px">
        <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
      </el-select>
      <template v-if="!shift">
        <span>备用金</span>
        <el-input-number v-model="openingCash" :min="0" :precision="2" />
        <el-button v-permission="'pos:shift:open'" type="primary" :disabled="!offline.online" @click="openShift">开班</el-button>
      </template>
      <template v-else>
        <el-tag type="success">班次 {{ shift.id }}</el-tag>
        <span>实收现金</span>
        <el-input-number v-model="actualCash" :min="0" :precision="2" />
        <el-input v-model="cashDiffReason" placeholder="现金差异原因（有差异时必填）" style="width: 220px" clearable />
        <el-button v-permission="'pos:shift:close'" :disabled="!offline.online" @click="closeShift">关班</el-button>
      </template>
      <el-badge :value="offline.pendingCount" :hidden="!offline.pendingCount">
        <el-button :disabled="!offline.online || !offline.pendingCount" @click="syncOffline">同步离线单</el-button>
      </el-badge>
      <span v-if="syncMessage">{{ syncMessage }}</span>
    </div>

    <template v-if="mode === 'sale'">
      <div class="toolbar">
        <el-input ref="scanInput" v-model="keyword" placeholder="扫码或输入编码/名称后回车" clearable style="width: 330px"
                  @keyup.enter="search(true)" />
        <el-button @click="search(false)">查询商品</el-button>
        <span class="hint">F2 数量+1 · F3 删除行 · F4 结算 · F8 挂单 · F9 取单</span>
      </div>
      <el-table :data="products" border max-height="240" @row-dblclick="addProduct($event, false)">
        <el-table-column prop="code" label="编码" width="120" />
        <el-table-column prop="name" label="商品" min-width="180" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column label="零售价" width="100"><template #default="{ row }">¥{{ money(row.retailPrice) }}</template></el-table-column>
        <el-table-column prop="stockQty" label="库存" width="100" />
        <el-table-column prop="hint" label="提示" min-width="120" />
        <el-table-column label="操作" width="90"><template #default="{ row }"><el-button link type="primary" @click="addProduct(row, false)">加入</el-button></template></el-table-column>
      </el-table>
      <h4>购物车</h4>
      <el-table :data="lines" border @row-click="selectedLine = $event.$index">
        <el-table-column prop="name" label="商品" min-width="180" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column label="单价" width="100"><template #default="{ row }">¥{{ money(row.retailPrice) }}</template></el-table-column>
        <el-table-column label="数量" width="150">
          <template #default="{ row }"><el-input-number v-model="row.unitQty" :min="0.0001" :precision="4" :controls="false" /></template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="conversionRate" label="换算率" width="90" />
        <el-table-column label="基本数量" width="110"><template #default="{ row }">{{ baseQty(row) }}</template></el-table-column>
        <el-table-column label="金额" width="110"><template #default="{ row }">¥{{ money(row.retailPrice * baseQty(row)) }}</template></el-table-column>
        <el-table-column label="操作" width="80"><template #default="{ $index }"><el-button link type="danger" @click.stop="removeLine($index)">删除</el-button></template></el-table-column>
      </el-table>
      <div class="payment-panel">
        <div>
          <strong>应收：¥{{ money(total) }}</strong>
          <span>已付：¥{{ money(paidTotal) }}</span>
          <el-button plain @click="addPayment()">增加组合支付</el-button>
        </div>
        <el-table :data="payments" border size="small">
          <el-table-column label="支付方式" width="170">
            <template #default="{ row }">
              <el-select v-model="row.method">
                <el-option v-for="item in paymentMethods" :key="item.value" :label="item.label"
                           :value="item.value" :disabled="!offline.online && item.value !== 1" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="180"><template #default="{ row }"><el-input-number v-model="row.amount" :min="0" :precision="2" :controls="false" /></template></el-table-column>
          <el-table-column label="交易流水号"><template #default="{ row }"><el-input v-model="row.transactionNo" /></template></el-table-column>
          <el-table-column v-if="payments.length > 1" label="操作" width="80"><template #default="{ $index }"><el-button link type="danger" @click="payments.splice($index, 1)">移除</el-button></template></el-table-column>
        </el-table>
      </div>
      <div class="checkout">
        <el-button v-permission="'pos:sale:create'" type="primary" size="large" @click="submitSale">提交销售（F4）</el-button>
        <el-button :disabled="!lastSale" @click="printReceipt()">打印/重打小票</el-button>
        <el-button @click="holdCart">挂单</el-button>
        <el-button @click="resumeCart">取单</el-button>
        <el-button type="danger" plain @click="resetCheckout">整单取消</el-button>
      </div>
    </template>

    <template v-else-if="mode === 'return'">
      <div class="toolbar">
        <el-input v-model="returnLookupNo" placeholder="原销售单号" clearable style="width: 240px" @keyup.enter="lookupReturn" />
        <el-button @click="lookupReturn">查询原单</el-button>
      </div>
      <el-table :data="returnCandidates" border max-height="220" @row-dblclick="selectReturnSale">
        <el-table-column prop="saleNo" label="销售单号" />
        <el-table-column prop="bizDate" label="业务日期" />
        <el-table-column prop="grossAmount" label="金额" />
        <el-table-column label="操作"><template #default="{ row }"><el-button link type="primary" @click="selectReturnSale(row)">选择</el-button></template></el-table-column>
      </el-table>
      <template v-if="returnOriginal">
        <h4>原销售单 {{ returnOriginal.saleNo }}，可退商品</h4>
        <el-table :data="returnLines" border>
          <el-table-column prop="name" label="商品" />
          <el-table-column prop="originalQty" label="原数量" />
          <el-table-column prop="retailPrice" label="退款单价" />
          <el-table-column label="本次退货数量" width="180">
            <template #default="{ row }"><el-input-number v-model="row.returnQty" :min="0" :max="row.originalQty" :precision="4" :controls="false" /></template>
          </el-table-column>
        </el-table>
        <div class="checkout">
          <el-select v-model="returnPaymentMethod" style="width: 140px">
            <el-option v-for="item in paymentMethods" :key="item.value"
                       :label="`${item.label}退款`" :value="item.value" />
          </el-select>
          <strong>退款金额：¥{{ money(returnTotal) }}</strong>
          <el-button type="primary" :disabled="!offline.online" @click="submitReturn">确认退货</el-button>
        </div>
      </template>
    </template>

    <template v-else>
      <div class="toolbar">
        <el-input v-model="historyQuery.saleNo" placeholder="销售单号" clearable style="width: 200px" />
        <el-select v-model="historyQuery.saleType" placeholder="类型" clearable style="width: 110px">
          <el-option label="销售" :value="1" /><el-option label="退货" :value="2" />
        </el-select>
        <el-date-picker v-model="historyQuery.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
        <el-date-picker v-model="historyQuery.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
        <el-button :loading="historyLoading" @click="loadHistory">查询</el-button>
      </div>
      <el-table v-loading="historyLoading" :data="historyRows" border>
        <el-table-column prop="saleNo" label="单号" min-width="170" />
        <el-table-column prop="bizDate" label="业务日期"><template #default="{ row }">{{ String(row.bizDate ?? '').slice(0, 10) }}</template></el-table-column>
        <el-table-column label="类型"><template #default="{ row }">{{ row.saleType === 2 ? '退货' : '销售' }}</template></el-table-column>
        <el-table-column prop="grossAmount" label="金额" />
        <el-table-column label="离线"><template #default="{ row }">{{ row.offlineFlag === 1 ? '是' : '否' }}</template></el-table-column>
        <el-table-column label="同步"><template #default="{ row }">{{ row.syncStatus === 2 ? '已同步' : '冲突/待同步' }}</template></el-table-column>
        <el-table-column label="操作" width="170">
          <template #default="{ row }">
            <el-button link @click="showHistoryDetail(row)">详情/打印</el-button>
          </template>
        </el-table-column>
      </el-table>
    </template>

    <el-dialog v-model="batchVisible" :title="`选择批次 - ${batchProduct?.name ?? ''}`" width="760px">
      <el-table :data="batchRows" border>
        <el-table-column prop="batchNo" label="批号" />
        <el-table-column prop="expiryDate" label="有效期" />
        <el-table-column prop="qty" label="可用库存" />
        <el-table-column label="操作"><template #default="{ row }"><el-button link type="primary" @click="chooseBatch(row)">选择</el-button></template></el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="syncVisible" title="离线同步结果" width="760px">
      <el-table :data="syncResult?.items ?? []" border>
        <el-table-column prop="clientSaleId" label="客户端单号" min-width="220" />
        <el-table-column prop="message" label="结果" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="!row.success && row.saleId" link type="warning" @click="resolveConflict(row)">处理冲突</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.payment-panel { margin-top: 14px; display: grid; gap: 8px; background: #fff; padding: 14px; }
.payment-panel > div { display: flex; align-items: center; gap: 18px; }
.checkout { display: flex; gap: 12px; align-items: center; justify-content: flex-end; margin-top: 16px; }
.hint { color: #667085; font-size: 12px; }
</style>
