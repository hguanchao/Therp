<script setup lang="ts">
import * as echarts from 'echarts/core'
import { BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import type { ECharts } from 'echarts/core'
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import { download } from '@/api/http'
import { saveBlob } from '@/utils/download'

// 按需注册当前页面使用的柱状图和组件，避免把完整 ECharts 打入报表页产物。
echarts.use([BarChart, GridComponent, TooltipComponent, CanvasRenderer])

type Row = Record<string, any>
const types = [
  { value: 1, label: '门店销售日报', path: 'reports/store-sales', x: 'storeName', y: 'netSales' },
  { value: 2, label: '商品销售报表', path: 'reports/product-sales', x: 'productName', y: 'grossSales' },
  { value: 3, label: '门店库存报表', path: 'reports/store-inventory', x: 'productName', y: 'qty' },
  { value: 4, label: '补货执行报表', path: 'reports/replenishment', x: 'storeName', y: 'approvedQty' },
  { value: 5, label: '日结汇总报表', path: 'reports/daily-settlement', x: 'storeName', y: 'netSales' },
  { value: 6, label: '门店毛利报表', path: 'reports/store-profit', x: 'storeName', y: 'grossProfit' },
]
const labels: Record<string, string> = {
  storeId: '门店ID', storeName: '门店', bizDate: '业务日期', grossSales: '含税销售', returnAmount: '退货',
  netSales: '净销售', taxAmount: '税额', costAmount: '成本', orderCount: '订单数',
  averageOrderAmount: '客单价', cashAmount: '现金', wechatAmount: '微信', alipayAmount: '支付宝',
  productId: '商品ID', productCode: '商品编码', productName: '商品', category: '品类', unit: '单位',
  qty: '数量', grossProfit: '毛利', grossMargin: '毛利率', warehouseId: '仓库ID', batchNo: '批号',
  productionDate: '生产日期', expiryDate: '有效期', availableQty: '可用量', inTransitQty: '在途量', unitCost: '单位成本',
  requestNo: '补货单号', requestDate: '申请日期', status: '状态', requestedQty: '申请量', approvedQty: '批准量',
  shippedQty: '发货量', receivedQty: '收货量', diffQty: '差异量', executionRate: '执行率',
  actualCash: '实收现金', cashDiff: '现金差异', totalDiff: '总差异', voucherNo: '凭证号', revenue: '收入',
}

const companies = ref<Row[]>([])
const stores = ref<Row[]>([])
const products = ref<Row[]>([])
const query = reactive({
  companyId: undefined as number | undefined,
  reportType: 1,
  storeId: undefined as number | undefined,
  productId: undefined as number | undefined,
  category: '',
  startDate: '',
  endDate: '',
  expiryWarnOnly: false,
  diffOnly: false,
})
const asyncTaskId = ref<number | null>(null)
const asyncTaskStatus = ref<number | null>(null)
const rows = ref<Row[]>([])
const loading = ref(false)
const chartRef = ref<HTMLDivElement | null>(null)
let chart: ECharts | null = null
let pollTimer: number | undefined

const currentType = computed(() => types.find((item) => item.value === query.reportType) ?? types[0])
const categories = computed(() => [...new Set(products.value.map((item) => item.category).filter(Boolean))])
const columns = computed(() => Object.keys(rows.value[0] ?? {}))
const filteredStores = computed(() => stores.value.filter((store) => !query.companyId || store.companyId === query.companyId))

function params() {
  return {
    companyId: query.companyId,
    reportType: query.reportType,
    ...(query.storeId ? { storeId: query.storeId } : {}),
    ...(query.productId ? { productId: query.productId } : {}),
    ...(query.category ? { category: query.category } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
    ...([3].includes(query.reportType) && query.expiryWarnOnly ? { expiryWarnOnly: true } : {}),
    ...([5].includes(query.reportType) && query.diffOnly ? { diffOnly: true } : {}),
  }
}

async function loadOptions() {
  const [companyPage, storePage] = await Promise.all([
    erpApi.page<Row>('companies', { current: 1, size: 10_000 }),
    erpApi.page<Row>('stores', { current: 1, size: 10_000 }),
  ])
  companies.value = companyPage.records ?? []
  stores.value = storePage.records ?? []
  query.companyId ??= companies.value[0]?.id
}

/**
 * 商品下拉仅商品销售和门店库存报表使用，首次切换到相关报表时再加载并复用结果。
 */
async function loadProducts() {
  if (products.value.length) return
  const productPage = await erpApi.page<Row>('products', { current: 1, size: 10_000 })
  products.value = productPage.records ?? []
}

async function load() {
  if (!query.companyId) {
    ElMessage.warning('请选择公司')
    return
  }
  loading.value = true
  try {
    rows.value = await erpApi.get<Row[]>(currentType.value.path, params())
    renderChart()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '报表查询失败')
  } finally {
    loading.value = false
  }
}

function renderChart() {
  if (!chartRef.value || !rows.value.length) {
    chart?.clear()
    return
  }
  chart ??= echarts.init(chartRef.value)
  // 图表只展示前 30 条，完整结果仍保留在表格中，避免大结果集拖慢交互。
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: rows.value.slice(0, 30).map((row) => String(row[currentType.value.x] ?? '')) },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: rows.value.slice(0, 30).map((row) => Number(row[currentType.value.y] ?? 0)) }],
  }, true)
}

async function exportExcel() {
  if (!query.companyId) return
  try {
    const blob = await erpApi.export('reports/export', params())
    saveBlob(blob, `report-${query.reportType}.xlsx`)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导出失败')
  }
}

async function submitAsyncExport() {
  if (!query.companyId) return
  try {
    const result = await erpApi.post<{ taskId: number; status: number }>('reports/export/async', params())
    asyncTaskId.value = result.taskId
    asyncTaskStatus.value = result.status
    ElMessage.success(`已提交异步导出任务 ${result.taskId}`)
    schedulePoll()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '提交失败')
  }
}

/**
 * 使用单条串行定时器轮询导出任务；重排前先清理旧定时器，避免重复操作叠加多个轮询链。
 */
function schedulePoll() {
  window.clearTimeout(pollTimer)
  pollTimer = window.setTimeout(async () => {
    await refreshTask()
    if ([0, 1].includes(asyncTaskStatus.value ?? 0)) schedulePoll()
  }, 1500)
}

async function refreshTask() {
  if (!asyncTaskId.value) return
  try {
    const task = await erpApi.get<{ status: number; errorMsg?: string }>(`reports/export/tasks/${asyncTaskId.value}`)
    asyncTaskStatus.value = task.status
    if (task.status === 3) ElMessage.error(task.errorMsg || '导出失败')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '状态查询失败')
  }
}

async function downloadAsync() {
  if (!asyncTaskId.value) return
  const blob = await download({ url: `/therp-erp/reports/export/tasks/${asyncTaskId.value}/download`, method: 'get' })
  saveBlob(blob, `report-${asyncTaskId.value}.xlsx`)
}

async function changeType() {
  query.storeId = undefined
  query.productId = undefined
  query.category = ''
  if ([2, 3].includes(query.reportType)) {
    await loadProducts()
  }
  await load()
}

onMounted(async () => {
  await loadOptions()
  if ([2, 3].includes(query.reportType)) {
    await loadProducts()
  }
  await load()
  window.addEventListener('resize', resize)
})
function resize() { chart?.resize() }
onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  window.clearTimeout(pollTimer)
  chart?.dispose()
})
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>门店报表</h3></div>
    <div class="toolbar">
      <el-select v-model="query.reportType" style="width: 170px" @change="changeType">
        <el-option v-for="item in types" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="query.companyId" placeholder="公司" style="width: 180px">
        <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.storeId" placeholder="门店" clearable filterable style="width: 170px">
        <el-option v-for="item in filteredStores" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <template v-if="[2, 3].includes(query.reportType)">
        <el-select v-model="query.productId" placeholder="商品" clearable filterable style="width: 210px">
          <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
        </el-select>
        <el-select v-model="query.category" placeholder="品类" clearable style="width: 140px">
          <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
        </el-select>
      </template>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-checkbox v-if="query.reportType === 3" v-model="query.expiryWarnOnly">仅效期预警</el-checkbox>
      <el-checkbox v-if="query.reportType === 5" v-model="query.diffOnly">仅差异不为 0</el-checkbox>
      <el-button :loading="loading" type="primary" @click="load">查询</el-button>
      <el-button v-permission="'report:export'" @click="exportExcel">导出 xlsx</el-button>
      <el-button v-permission="'report:export'" @click="submitAsyncExport">异步导出</el-button>
    </div>
    <div v-if="asyncTaskId" class="async-status">
      异步任务 {{ asyncTaskId }}：{{ asyncTaskStatus === 2 ? '已完成' : asyncTaskStatus === 3 ? '失败' : '处理中' }}
      <el-button v-if="asyncTaskStatus === 2" link type="primary" @click="downloadAsync">下载文件</el-button>
    </div>
    <div ref="chartRef" class="chart" />
    <el-table v-loading="loading" :data="rows" border stripe max-height="440">
      <el-table-column v-for="key in columns" :key="key" :prop="key" :label="labels[key] ?? key" min-width="140" />
    </el-table>
  </div>
</template>

<style scoped>
.chart { height: 300px; background: #fff; margin-bottom: 12px; }
.async-status { margin-bottom: 10px; color: #475467; }
</style>
