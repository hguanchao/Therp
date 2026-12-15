import Dexie, { type Table } from 'dexie'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { erpApi } from '@/api/erp'

export interface OfflineSale {
  clientSaleId: string
  payload: Record<string, unknown>
  createdAt: number
}

export interface OfflineProduct {
  key: string
  storeId: number
  productId: number
  code?: string
  name?: string
  spec?: string
  unit?: string
  barcode?: string
  packageUnit?: string
  conversionRate?: number
  retailPrice: string | number
  stockQty: string | number
  saleable?: boolean
  hint?: string
  batchManaged?: number
  productStatus?: number
  storeProductStatus?: number
  effectiveActive?: boolean
}

class OfflineDatabase extends Dexie {
  sales!: Table<OfflineSale, string>
  catalog!: Table<OfflineProduct, string>

  constructor() {
    super('therp-pos')
    this.version(1).stores({ sales: 'clientSaleId, createdAt' })
    this.version(2).stores({
      sales: 'clientSaleId, createdAt',
      catalog: 'key, storeId',
    })
  }
}

export interface CartLine {
  productId: number
  batchId?: number
  retailPrice: number
  qty: number
}

export interface SyncResult {
  successCount?: number
  failedCount?: number
  items?: { clientSaleId: string; saleId?: number; saleNo?: string; success: boolean; message?: string }[]
}

export function cartTotal(lines: CartLine[]): number {
  return lines.reduce((total, line) => total + line.retailPrice * line.qty, 0)
}

export const useOfflineStore = defineStore('offline', () => {
  const db = new OfflineDatabase()
  const online = ref(navigator.onLine)
  const pending = ref<OfflineSale[]>([])
  const pendingCount = computed(() => pending.value.length)

  window.addEventListener('online', () => { online.value = true })
  window.addEventListener('offline', () => { online.value = false })

  async function refresh() {
    pending.value = await db.sales.orderBy('createdAt').toArray()
  }

  async function enqueue(sale: OfflineSale) {
    await db.sales.put(sale)
    await refresh()
  }

  async function cacheCatalog(storeId: number, products: OfflineProduct[]) {
    const rows = products.map((product) => ({
      ...product,
      key: `${storeId}:${product.productId}`,
      storeId,
    }))
    await db.catalog.bulkPut(rows)
  }

  async function cachedCatalog(storeId: number) {
    return db.catalog.where('storeId').equals(storeId).toArray()
  }

  async function removePending(clientSaleId: string) {
    await db.sales.delete(clientSaleId)
    await refresh()
  }

  /**
   * 分批同步离线销售。
   *
   * <p>先复制待同步队列并按 50 条拆分请求，控制单次请求体积和事务耗时；仅删除服务端确认成功的记录，
   * 失败项继续留在 IndexedDB 等待重试，避免网络中断或部分失败造成销售数据丢失。
   */
  async function sync(): Promise<SyncResult> {
    if (!online.value || !pending.value.length) {
      return { successCount: 0, failedCount: 0, items: [] }
    }
    const queue = [...pending.value]
    const items: NonNullable<SyncResult['items']> = []
    let successCount = 0
    let failedCount = 0
    for (let offset = 0; offset < queue.length; offset += 50) {
      const chunk = queue.slice(offset, offset + 50)
      const result = await erpApi.post<SyncResult>('pos/sales/sync',
        chunk.map((sale) => sale.payload) as unknown as Record<string, unknown>)
      successCount += result.successCount ?? 0
      failedCount += result.failedCount ?? 0
      for (const item of result.items ?? []) {
        items.push(item)
        if (item.success) {
          await db.sales.delete(item.clientSaleId)
        }
      }
    }
    await refresh()
    return { successCount, failedCount, items }
  }

  void refresh()
  return {
    online, pending, pendingCount, refresh, enqueue, cacheCatalog,
    cachedCatalog, removePending, sync,
  }
})
