<script setup lang="ts">
import * as echarts from 'echarts'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import { download } from '@/api/http'
import { saveBlob } from '@/utils/download'

const types = [
  { value: 1, label: '门店销售日报', path: 'reports/store-sales', resource: 'storeSales', x: 'storeName', y: 'netSales' },
  { value: 2, label: '商品销售报表', path: 'reports/product-sales', resource: 'productSales', x: 'productName', y: 'grossSales' },
  { value: 3, label: '门店库存报表', path: 'reports/store-inventory', resource: 'storeInventory', x: 'productName', y: 'qty' },
  { value: 4, label: '补货执行报表', resource: 'replenishment', x: 'storeName', y: 'approvedQty', path: 'reports/replenishment' },
  { value: 5, label: '日结汇总报表', path: 'reports/daily-settlement', resource: 'dailySettlement', x: 'storeName', y: 'netSales' },
  { value: 6, label: '门店毛利报表', path: 'reports/store-profit', resource: 'storeProfit', x: 'storeName', y: 'grossProfit' },
]

const query = reactive({ companyId: 1 as number | undefined, reportType: 1, startDate: '', endDate: '' })
const asyncTaskId = ref<number | null>(null)
const asyncTaskStatus = ref<number | null>(null)
const rows = ref<Record<string, unknown>[]>([])
const chartRef = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null

function currentType() {
  return types.find((item) => item.value === query.reportType) ?? types[0]
}

function params() {
  return {
    companyId: query.companyId,
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  const type = currentType()
  rows.value = await erpApi.get<Record<string, unknown>[]>(type.path, params())
  renderChart()
}

function renderChart() {
  if (!chartRef.value || !rows.value.length) return
  chart ??= echarts.init(chartRef.value)
  const type = currentType()
  chart.setOption({
    tooltip: {},
    xAxis: { type: 'category', data: rows.value.slice(0, 20).map((row) => String(row[type.x] ?? '')) },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: rows.value.slice(0, 20).map((row) => row[type.y] ?? 0) }],
  })
}

async function exportExcel() {
  if (!query.companyId) {
    ElMessage.warning('请填写公司 ID')
    return
  }
  const blob = await erpApi.export('reports/export', { ...params(), reportType: query.reportType })
  saveBlob(blob, `report-${query.reportType}.xlsx`)
}

async function submitAsyncExport() {
  if (!query.companyId) {
    ElMessage.warning('请填写公司 ID')
    return
  }
  const result = await erpApi.post<{ taskId: number; status: number }>('reports/export/async', {
    ...params(), reportType: query.reportType,
  })
  asyncTaskId.value = result.taskId
  asyncTaskStatus.value = result.status
  ElMessage.success(`已提交异步导出任务 ${result.taskId}`)
}

async function refreshTask() {
  if (!asyncTaskId.value) return
  const task = await erpApi.get<{ status: number; errorMsg?: string }>(`reports/export/tasks/${asyncTaskId.value}`)
  asyncTaskStatus.value = task.status
  if (task.status === 3) ElMessage.error(task.errorMsg || '导出失败')
}

async function downloadAsync() {
  if (!asyncTaskId.value) return
  const blob = await download({
    url: `/therp-erp/reports/export/tasks/${asyncTaskId.value}/download`,
    method: 'get',
  })
  saveBlob(blob, `report-${asyncTaskId.value}.xlsx`)
}

onMounted(() => {
  void load()
  window.addEventListener('resize', () => chart?.resize())
})
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>门店报表</h3></div>
    <div class="toolbar">
      <el-select v-model="query.reportType" style="width: 180px">
        <el-option v-for="item in types" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-input-number v-model="query.companyId" :min="1" placeholder="公司 ID" />
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="load">查询</el-button>
      <el-button v-permission="'report:export'" type="primary" @click="exportExcel">导出 xlsx</el-button>
      <el-button v-permission="'report:export'" @click="submitAsyncExport">异步导出</el-button>
      <el-button v-if="asyncTaskId" @click="refreshTask">刷新状态</el-button>
      <el-button v-if="asyncTaskStatus === 2" type="success" @click="downloadAsync">下载文件</el-button>
    </div>
    <div ref="chartRef" class="chart" />
    <div v-if="asyncTaskId" class="async-status">异步任务 {{ asyncTaskId }}：{{ asyncTaskStatus === 2 ? '已完成' : asyncTaskStatus === 3 ? '失败' : '处理中' }}</div>
    <el-table :data="rows" border stripe max-height="420">
      <el-table-column v-for="key in Object.keys(rows[0] ?? {})" :key="key" :prop="key" :label="key" min-width="130" />
    </el-table>
  </div>
</template>

<style scoped>
.chart { height: 300px; background: #fff; margin-bottom: 12px; }
</style>
