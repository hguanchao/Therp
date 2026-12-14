import { describe, expect, it } from 'vitest'
import { cartTotal } from '@/stores/offline'

describe('cartTotal', () => {
  it('汇总数量乘单价', () => {
    expect(cartTotal([
      { productId: 1, retailPrice: 20, qty: 2 },
      { productId: 2, retailPrice: 5.5, qty: 3 },
    ])).toBe(56.5)
  })

  it('空购物车金额为 0', () => {
    expect(cartTotal([])).toBe(0)
  })
})
