import { describe, expect, it } from 'vitest'
import { formatAmount, sumAmount, toNumber } from '@/utils/amount'

describe('amount utils', () => {
  it('转换后端字符串数值', () => {
    expect(toNumber('12.3400')).toBe(12.34)
  })

  it('格式化金额', () => {
    expect(formatAmount('12.345', 2)).toBe('12.35')
  })

  it('汇总金额', () => {
    expect(sumAmount(['1', 2.5, null, undefined])).toBe(3.5)
  })
})
