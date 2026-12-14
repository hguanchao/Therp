export function toNumber(value: unknown): number {
  if (typeof value === 'number') {
    return value
  }
  if (typeof value === 'string' && value.trim()) {
    return Number(value)
  }
  return 0
}

export function formatAmount(value: unknown, digits = 2): string {
  return toNumber(value).toFixed(digits)
}

export function sumAmount(values: unknown[]): number {
  return values.reduce<number>((total, value) => total + toNumber(value), 0)
}
