<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
const route = useRoute()
const stores = ref<Row[]>([])
const rows = ref<Row[]>([])
const total = ref(0)
const detail = ref<Row | null>(null)
const detailVisible = ref(false)
const query = reactive({
  current: 1, size: 20,
  storeId: route.query.storeId ? Number(route.query.storeId) : undefined as number | undefined,
  saleNo: '',
  saleType: undefined as number | undefined, status: undefined as number | undefined,
  startDate: String(route.query.startDate ?? ''), endDate: String(route.query.endDate ?? ''),
})

function params() {
  return {
    current: query.current, size: query.size,
    ...(query.storeId ? { storeId: query.storeId } : {}),
    ...(query.saleNo ? { saleNo: query.saleNo } : {}),
    ...(query.saleType !== undefined ? { saleType: query.saleType } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  try {
    const page = await erpApi.get<PageResult<Row>>('pos/sales', params())
    rows.value = page.records ?? []
    total.value = page.total ?? 0
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  }
}

async function loadStores() {
  const page = await erpApi.page<Row>('stores', { current: 1, size: 10_000 })
  stores.value = page.records ?? []
}

async function openDetail(row: Row) {
  try {
    detail.value = await erpApi.get<Row>(`pos/sales/${row.id}`)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '详情加载失败')
  }
}

async function resolve(row: Row) {
  await ElMessageBox.confirm('确认库存已补足并删除冲突占位单？删除后请在 POS 端重新同步原离线单。', '处理冲突', { type: 'warning' })
  try {
    await erpApi.action('pos/sales', row.id, 'conflict/resolve')
    ElMessage.success('冲突占位已清除，请在 POS 端重新同步')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '处理失败')
  }
}

async function reprint(row: Row) {
  try {
    const sale = await erpApi.get<Row>(`pos/sales/${row.id}`)
    await erpApi.action('pos/sales', row.id, 'print')
    const win = window.open('', '_blank', 'width=380,height=640')
    if (!win) {
      ElMessage.warning('请允许弹出窗口后重试')
      return
    }
    const items = (sale.lines ?? []).map((line: Record<string, any>) =>
      `<div>${line.productName ?? line.productId} × ${line.qty}　¥${Number(line.retailPrice * line.qty).toFixed(2)}</div>`).join('')
    win.document.write(`<html><head><title>小票重打</title><style>body{font-family:monospace;width:80mm;margin:8mm}</style></head><body>
      <h3>小票重打</h3><div>门店：${stores.value.find((store) => store.id === row.storeId)?.name ?? row.storeId}</div>
      <div>单号：${sale.saleNo}</div><hr/>${items}<hr/><div>合计：¥${Number(sale.grossAmount).toFixed(2)}</div>
      <button onclick="window.print()">打印</button></body></html>`)
    win.document.close()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '重打失败')
  }
}

void Promise.all([loadStores(), load()])
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>POS 销售单</h3></div>
    <div class="toolbar">
      <el-select v-model="query.storeId" placeholder="门店" clearable filterable style="width: 180px">
        <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input v-model="query.saleNo" placeholder="销售单号" clearable style="width: 190px" />
      <el-select v-model="query.saleType" placeholder="类型" clearable style="width: 110px">
        <el-option label="销售" :value="1" /><el-option label="退货" :value="2" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
        <el-option label="完成" :value="1" /><el-option label="部分退货" :value="2" />
        <el-option label="已退货" :value="3" /><el-option label="已取消" :value="4" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="saleNo" label="单号" min-width="170" />
      <el-table-column label="门店"><template #default="{ row }">{{ stores.find((store) => store.id === row.storeId)?.name ?? row.storeId }}</template></el-table-column>
      <el-table-column label="类型"><template #default="{ row }">{{ row.saleType === 2 ? '退货' : '销售' }}</template></el-table-column>
      <el-table-column prop="bizDate" label="业务日期"><template #default="{ row }">{{ String(row.bizDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column prop="grossAmount" label="含税金额" />
      <el-table-column prop="netAmount" label="净额" />
      <el-table-column label="离线"><template #default="{ row }">{{ row.offlineFlag === 1 ? '是' : '否' }}</template></el-table-column>
      <el-table-column label="同步"><template #default="{ row }">{{ row.syncStatus === 2 ? '已同步' : '冲突/待同步' }}</template></el-table-column>
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link @click="openDetail(row)">详情</el-button>
          <el-button link @click="reprint(row)">重打</el-button>
          <el-button v-if="row.syncStatus === 3" link type="warning" @click="resolve(row)">处理冲突</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />
    <el-dialog v-model="detailVisible" :title="`销售单 ${detail?.saleNo ?? ''}`" width="900px">
      <el-descriptions v-if="detail" :column="2" border>
        <el-descriptions-item label="业务日期">{{ String(detail.bizDate ?? '').slice(0, 10) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
        <el-descriptions-item label="原单号">{{ detail.originalSaleNo ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="离线">{{ detail.offlineFlag === 1 ? '是' : '否' }}</el-descriptions-item>
      </el-descriptions>
      <h4>商品明细</h4>
      <el-table :data="detail?.lines ?? []" border>
        <el-table-column prop="productCode" label="编码" />
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="qty" label="数量" />
        <el-table-column prop="retailPrice" label="单价" />
        <el-table-column prop="netAmount" label="净额" />
        <el-table-column prop="costAmount" label="成本" />
      </el-table>
      <h4>支付明细</h4>
      <el-table :data="detail?.payments ?? []" border>
        <el-table-column prop="paymentMethod" label="方式" />
        <el-table-column prop="amount" label="金额" />
        <el-table-column prop="transactionNo" label="交易号" />
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
