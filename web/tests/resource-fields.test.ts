import { describe, expect, it } from 'vitest'
import { createDefaultForm, masterDataFields } from '@/config/resourceFields'

describe('主数据表单配置', () => {
  it('新增表单应根据配置生成可编辑字段', () => {
    const form = createDefaultForm(masterDataFields.products)
    expect(Object.keys(form).length).toBeGreaterThan(5)
    expect(form.status).toBe(1)
    expect(form.batchManaged).toBe(0)
  })

  it('采购业务不再使用空对象新增表单', () => {
    expect(masterDataFields.products.some((field) => field.key === 'name')).toBe(true)
    expect(Object.keys(createDefaultForm(masterDataFields.stores))).toContain('companyId')
  })
})
