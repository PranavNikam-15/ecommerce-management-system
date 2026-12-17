export function toList(data) {
  if (Array.isArray(data)) return data
  return data?.content ?? data?.data ?? []
}

export function normalizeProduct(p) {
  return {
    id: p.id,
    name: p.name ?? 'Unnamed product',
    category: p.category ?? '',
    description: p.description ?? '',
    price: Number(p.price ?? 0),
    stock: Number(p.stock ?? 0),
  }
}

export function normalizeCart(data) {
  const items = (data?.cartItems ?? []).map((i) => ({
    productId: i.productId,
    name: i.productName,
    price: Number(i.unitPrice ?? 0),
    quantity: Number(i.quantity ?? 1),
    subtotal: Number(i.subtotal ?? 0),
  }))
  return { items, total: Number(data?.totalAmount ?? 0) }
}

export function normalizeOrder(o) {
  const items = (o.orderItems ?? []).map((i) => ({
    id: i.id,
    productId: i.productId,
    name: i.productName,
    price: Number(i.price ?? 0),
    quantity: Number(i.quantity ?? 1),
    subtotal: Number(i.subtotal ?? 0),
  }))

  return {
    id: o.id,
    userId: o.userId,
    status: String(o.status),
    total: Number(o.totalAmount ?? 0),
    createdAt: o.orderDate,
    items,
  }
}

export function extractRoles(...sources) {
  const found = new Set()

  const add = (value) => {
    if (!value) return
    if (Array.isArray(value)) return value.forEach(add)
    if (typeof value === 'object') return add(value.name ?? value.authority ?? value.role)
    String(value)
      .split(/[\s,]+/)
      .filter(Boolean)
      .forEach((r) => found.add(r.startsWith('ROLE_') ? r : `ROLE_${r}`))
  }

  sources.forEach((s) => {
    if (!s) return
    add(s.roles)
    add(s.role)
    add(s.authorities)
    add(s.scope)
  })
  return [...found]
}
