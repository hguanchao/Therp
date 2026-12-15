import Dexie, { type Table } from 'dexie'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { erpApi } from '@/api/erp'

export interface OfflineSale {
  clientSaleId: string
  payload: Record<string, unknown>
  createdAt: number
}

class OfflineDatabase extends Dexie {
  sales!: Table<OfflineSale, string>

  constructor() {
    super('therp-pos')
    this.version(1).stores({ sales: 'clientSaleId, createdAt' })
  }
}

export interface CartLine {
  productId: number
  batchId?: number
  retailPrice: number
  qty: number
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

  async function sync() {
    if (!online.value || !pending.value.length) {
      return
    }
    const result = await erpApi.post<{ failedCount?: number }>('pos/sales/sync',
      pending.value.map((sale) => sale.payload) as unknown as Record<string, unknown>)
    if (!result.failedCount) {
      await db.sales.clear()
      await refresh()
    }
  }

  void refresh()
  return { online, pending, pendingCount, refresh, enqueue, sync }
})
