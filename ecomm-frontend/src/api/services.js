import client from './client'

export const authApi = {
  register: (body) => client.post('/auth/register', body),
  login: (body) => client.post('/auth/login', body),
}

export const productApi = {
  list: () => client.get('/products'),
  get: (id) => client.get(`/products/${id}`),
  create: (body) => client.post('/products', body), // admin
  update: (id, body) => client.put(`/products/${id}`, body), // admin
}

export const userApi = {
  me: () => client.get('/users/me'),
  list: () => client.get('/users'), // admin
  get: (id) => client.get(`/users/${id}`), // admin
}

export const cartApi = {
  get: () => client.get('/cart'),
  add: (productId, quantity) => client.post('/cart/items', { productId, quantity }),
  setQuantity: (productId, quantity) => client.put(`/cart/items/${productId}`, { quantity }),
  remove: (productId) => client.delete(`/cart/items/${productId}`),
  clear: () => client.delete('/cart'),
  checkout: () => client.post('/cart/checkout'),
}

export const orderApi = {
  mine: () => client.get('/orders/my'),
  get: (id) => client.get(`/orders/${id}`),
  cancel: (id) => client.put(`/orders/${id}/cancel`),
  all: () => client.get('/orders'), // admin
  setStatus: (id, status) => client.put(`/orders/${id}/status`, { status }), // admin
}

export const paymentApi = {
  create: (orderId) => client.post(`/payments/create/${orderId}`),
  verify: (body) => client.post('/payments/verify', body),
}
