export function money(amount) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
  }).format(Number(amount || 0))
}

export function dateTime(value) {
  if (!value) return ''
  return new Date(value).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })
}

export function dateOnly(value) {
  if (!value) return ''
  return new Date(value).toLocaleDateString('en-IN', { dateStyle: 'long' })
}