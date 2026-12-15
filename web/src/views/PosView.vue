<script setup lang="ts">
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import { cartTotal, useOfflineStore, type CartLine } from '@/stores/offline'

type Product = { productId: number; name?: string; retailPrice?: string | number; stockQty?: string | number; saleable?: boolean; hint?: string }
type Shift = { id: number; storeId: number }

const offline = useOfflineStore()
const shift = ref<Shift | null>(null)
const keyword = ref('')
const products = ref<Product[]>([])
const lines = ref<CartLine[]>([])
const paymentMethod = ref(1)
const storeId = ref(1)
const openingCash = ref(0)
const actualCash = ref(0)
const syncMessage = ref('')
const total = computed(() => cartTotal(lines.value))
const lastSale = ref<Record<string, any> | null>(null)

async function openShift() {
  shift.value = await erpApi.post<Shift>('pos/shifts/open', {
    storeId: storeId.value,
    openingCash: openingCash.value,
  })
  ElMessage.success('开班成功')
}

async function closeShift() {
  if (!shift.value) return
  await erpApi.action('pos/shifts', shift.value.id, 'close', { actualCash: actualCash.value })
  shift.value = null
  ElMessage.success('关班成功')
}

async function search() {
  products.value = await erpApi.get<Product[]>('pos/products', { storeId: storeId.value, keyword: keyword.value })
}

function add(product: Product) {
  if (product.saleable === false) {
    ElMessage.warning(product.hint || '商品不可销售')
    return
  }
  const existing = lines.value.find((line: CartLine) => line.productId === product.productId)
  if (existing) {
    existing.qty += 1
  } else {
    lines.value.push({ productId: product.productId, retailPrice: Number(product.retailPrice ?? 0), qty: 1 })
  }
}

async function submit() {
  if (!shift.value || !lines.value.length) {
    ElMessage.warning('请先开班并添加商品')
    return
  }
  const payload = {
    clientSaleId: crypto.randomUUID(),
    storeId: storeId.value,
    shiftId: shift.value.id,
    offline: !offline.online,
    items: lines.value.map((line: CartLine) => ({ ...line })),
    payments: [{ method: paymentMethod.value, amount: total.value }],
  }
  if (!offline.online && paymentMethod.value !== 1) {
    ElMessage.warning('离线销售仅支持现金支付')
    return
  }
  try {
    if (offline.online) {
      const posted = await erpApi.post<{ saleId: number }>('pos/sales', payload)
      lastSale.value = await erpApi.get<Record<string, any>>(`pos/sales/${posted.saleId}`)
      ElMessage.success('销售成功')
    } else {
      await offline.enqueue({
        clientSaleId: payload.clientSaleId,
        payload,
        createdAt: Date.now(),
      })
      ElMessage.success('已离线保存')
    }
    lines.value = []
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '销售失败')
  }
}

async function syncOffline() {
  await offline.sync()
  syncMessage.value = offline.pendingCount ? `仍有 ${offline.pendingCount} 笔待同步` : '全部同步完成'
}

function printReceipt() {
  if (!lastSale.value) {
    ElMessage.warning('请先完成一笔销售')
    return
  }
  const win = window.open('', '_blank', 'width=360,height=640')
  if (!win) {
    ElMessage.warning('请允许弹出窗口后重试')
    return
  }
  const sale = lastSale.value
  const items = (sale.lines ?? []).map((line: Record<string, any>) =>
    `<div>${line.productName ?? line.productId} × ${line.qty}　¥${(Number(line.retailPrice ?? 0) * Number(line.qty ?? 0)).toFixed(2)}</div>`).join('')
  win.document.write(`<html><head><title>小票</title><style>body{font-family:monospace;width:80mm;margin:8mm}div{line-height:1.5}</style></head><body>
    <h3>赛尔连锁零售 ERP</h3><div>门店：${sale.storeId ?? ''}</div><div>单号：${sale.saleNo ?? sale.id ?? ''}</div>
    <div>时间：${sale.createTime ?? ''}</div><hr/>${items}<hr/>
    <div>合计：¥${sale.grossAmount ?? total.value}</div><button onclick="window.print()">打印</button></body></html>`)
  win.document.close()
}

</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>POS 收银</h3>
      <el-tag :type="offline.online ? 'success' : 'danger'">{{ offline.online ? '在线' : '离线模式' }}</el-tag>
    </div>
    <div class="toolbar">
      <span>门店</span>
      <el-input-number v-model="storeId" :min="1" />
      <template v-if="!shift">
        <span>备用金</span>
        <el-input-number v-model="openingCash" :min="0" :precision="2" />
        <el-button v-permission="'pos:shift:open'" type="primary" @click="openShift">开班</el-button>
      </template>
      <template v-else>
        <span>班次 {{ shift.id }}</span>
        <span>实收现金</span>
        <el-input-number v-model="actualCash" :min="0" :precision="2" />
        <el-button v-permission="'pos:shift:close'" @click="closeShift">关班</el-button>
      </template>
    </div>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="编码 / 名称 / 条码" clearable @keyup.enter="search" />
      <el-button @click="search">查询商品</el-button>
      <el-select v-model="paymentMethod" style="width: 130px">
        <el-option :value="1" label="现金" />
        <el-option :value="2" label="微信" :disabled="!offline.online" />
        <el-option :value="3" label="支付宝" :disabled="!offline.online" />
      </el-select>
    </div>
    <el-table :data="products" border>
      <el-table-column prop="productId" label="商品 ID" width="100" />
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="retailPrice" label="零售价" width="110" />
      <el-table-column prop="hint" label="提示" min-width="120" />
      <el-table-column prop="stockQty" label="库存" width="100" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }"><el-button link type="primary" @click="add(row)">加入</el-button></template>
      </el-table-column>
    </el-table>
    <h4>购物车</h4>
    <el-table :data="lines" border>
      <el-table-column prop="productId" label="商品 ID" />
      <el-table-column prop="retailPrice" label="单价" />
      <el-table-column prop="qty" label="数量" />
      <el-table-column label="金额">
        <template #default="{ row }">{{ (row.retailPrice * row.qty).toFixed(2) }}</template>
      </el-table-column>
    </el-table>
    <div class="checkout">
      <strong>合计：{{ total.toFixed(2) }}</strong>
      <el-button v-permission="'pos:sale:create'" type="primary" @click="submit">提交销售</el-button>
      <el-button :disabled="!lastSale" @click="printReceipt">打印/重打小票</el-button>
      <el-button :disabled="!offline.online || !offline.pendingCount" @click="syncOffline">同步离线单（{{ offline.pendingCount }}）</el-button>
    </div>
    <div v-if="syncMessage">{{ syncMessage }}</div>
  </div>
</template>

<style scoped>
.checkout { display: flex; gap: 16px; align-items: center; justify-content: flex-end; margin-top: 16px; }
</style>
