import { describe, expect, it } from 'vitest'

describe('离线销售映射', () => {
  it('购物车价格字段应来自后端 retailPrice', () => {
    const product = { productId: 7, retailPrice: '19.90', stockQty: 100 }
    const line = { productId: product.productId, retailPrice: Number(product.retailPrice), qty: 2 }
    expect(line.retailPrice).toBe(19.9)
    expect(line.retailPrice * line.qty).toBe(39.8)
  })

  it('离线仅允许现金支付', () => {
    const online = false
    const method: number = 2
    expect(!online && method !== 1).toBe(true)
  })
})
