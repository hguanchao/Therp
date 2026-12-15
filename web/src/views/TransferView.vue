<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any>
const tab = ref<'transfers' | 'transit'>('transfers')
const rows = ref<Row[]>([])
const total = ref(0)
const stores = ref<Row[]>([])
const products = ref<Row[]>([])
const detail = ref<Row | null>(null)
const detailVisible = ref(false)
const query = reactive({
  current: 1, size: 20, storeId: undefined as number | undefined,
  requestId: undefined as number | undefined, productId: undefined as number | undefined,
  transferNo: '', status: undefined as number | undefined, startDate: '', endDate: '',
})

async function load() {
  try {
    if (tab.value === 'transfers') {
      const page = await erpApi.page<Row>('transfers', {
        current: query.current, size: query.size,
        ...(query.storeId ? { storeId: query.storeId } : {}),
        ...(query.requestId ? { requestId: query.requestId } : {}),
        ...(query.transferNo ? { transferNo: query.transferNo } : {}),
        ...(query.status !== undefined ? { status: query.status } : {}),
        ...(query.startDate ? { startDate: query.startDate } : {}),
        ...(query.endDate ? { endDate: query.endDate } : {}),
      }) as PageResult<Row>
      rows.value = page.records ?? []
      total.value = page.total ?? 0
    } else {
      const page = await erpApi.post<PageResult<Row>>('transfers/in-transit', {
        current: query.current, size: query.size,
        ...(query.storeId ? { storeId: query.storeId } : {}),
        ...(query.requestId ? { requestId: query.requestId } : {}),
        ...(query.productId ? { productId: query.productId } : {}),
      })
      rows.value = page.records ?? []
      total.value = page.total ?? 0
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  }
}

async function loadOptions() {
  const [storePage, productPage] = await Promise.all([
    erpApi.page<Row>('stores', { current: 1, size: 10_000 }),
    erpApi.page<Row>('products', { current: 1, size: 10_000 }),
  ])
  stores.value = storePage.records ?? []
  products.value = productPage.records ?? []
}

async function openDetail(row: Row) {
  detail.value = await erpApi.detail<Row>('transfers', row.id)
  detailVisible.value = true
}

function changeTab() {
  query.current = 1
  void load()
}

void Promise.all([loadOptions(), load()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>库存调拨与在途</h3>
      <el-radio-group v-model="tab" @change="changeTab">
        <el-radio-button value="transfers">调拨单</el-radio-button>
        <el-radio-button value="transit">在途查询</el-radio-button>
      </el-radio-group>
    </div>
    <div class="toolbar">
      <el-select v-model="query.storeId" placeholder="门店" clearable filterable style="width: 170px">
        <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input-number v-model="query.requestId" :min="1" placeholder="补货单 ID" />
      <template v-if="tab === 'transit'">
        <el-select v-model="query.productId" placeholder="商品" clearable filterable style="width: 210px">
          <el-option v-for="item in products" :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
        </el-select>
      </template>
      <template v-else>
        <el-input v-model="query.transferNo" placeholder="调拨单号" clearable style="width: 180px" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
          <el-option label="已创建" :value="1" /><el-option label="已发货" :value="2" />
          <el-option label="部分收货" :value="3" /><el-option label="已收货" :value="4" />
        </el-select>
      </template>
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>

    <el-table v-if="tab === 'transfers'" :data="rows" border stripe @row-dblclick="openDetail">
      <el-table-column prop="transferNo" label="调拨单号" />
      <el-table-column label="调入门店"><template #default="{ row }">{{ stores.find((item) => item.id === row.toStoreId)?.name ?? row.toStoreId }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{ row }">{{ ({ 1: '已创建', 2: '已发货', 3: '部分收货', 4: '已收货', 5: '已关闭' } as any)[row.status] }}</template></el-table-column>
      <el-table-column prop="shipDate" label="发货日期"><template #default="{ row }">{{ String(row.shipDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作"><template #default="{ row }"><el-button link @click="openDetail(row)">详情</el-button></template></el-table-column>
    </el-table>
    <el-table v-else :data="rows" border stripe>
      <el-table-column prop="transferNo" label="调拨单号" />
      <el-table-column label="门店"><template #default="{ row }">{{ stores.find((item) => item.id === row.storeId)?.name ?? row.storeId }}</template></el-table-column>
      <el-table-column prop="productCode" label="商品编码" />
      <el-table-column prop="productName" label="商品" />
      <el-table-column prop="shippedQty" label="已发数量" />
      <el-table-column prop="receivedQty" label="已收数量" />
      <el-table-column prop="diffQty" label="差异核销" />
      <el-table-column prop="inTransitQty" label="在途数量" />
      <el-table-column prop="requestId" label="补货单 ID" />
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="detailVisible" :title="`调拨单 ${detail?.transferNo ?? ''}`" width="900px">
      <el-descriptions v-if="detail" :column="2" border>
        <el-descriptions-item label="调出仓">{{ detail.fromWarehouseId }}</el-descriptions-item>
        <el-descriptions-item label="调入仓">{{ detail.toWarehouseId }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail?.lines ?? []" border style="margin-top: 12px">
        <el-table-column label="商品"><template #default="{ row }">{{ products.find((item) => item.id === row.productId)?.name ?? row.productId }}</template></el-table-column>
        <el-table-column prop="batchId" label="批次 ID" />
        <el-table-column prop="qty" label="发货数量" />
        <el-table-column prop="receivedQty" label="已收数量" />
        <el-table-column prop="diffQty" label="差异核销" />
        <el-table-column prop="unitCost" label="单位成本" />
        <el-table-column prop="amount" label="金额" />
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
