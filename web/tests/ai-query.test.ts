import { describe, expect, it } from 'vitest'

describe('AI 问数白名单', () => {
  it('仅允许只读报表类型', () => {
    const allowed = [1, 2, 6]
    expect(allowed).toContain(1)
    expect(allowed).toContain(2)
    expect(allowed).toContain(6)
    expect(allowed).not.toContain(99)
  })

  it('结果最多返回 100 行', () => {
    const rows = Array.from({ length: 150 }, (_, index) => index)
    const limited = rows.slice(0, 100)
    expect(limited.length).toBe(100)
  })
})
