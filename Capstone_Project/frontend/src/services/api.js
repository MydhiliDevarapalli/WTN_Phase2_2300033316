import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  timeout: 12000,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('nexora_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use((response) => response, (error) => {
  if (error.response?.status === 401) {
    localStorage.removeItem('nexora_token')
    localStorage.removeItem('nexora_user')
  }
  return Promise.reject(error)
})

export const productApi = {
  list: (params = {}) => api.get('/products', { params }),
  get: (id) => api.get(`/products/${id}`),
  adminList: (params = {}) => api.get('/admin/products', { params }),
  adminCreate: (payload) => api.post('/admin/products', payload),
  adminUpdate: (id, payload) => api.put(`/admin/products/${id}`, payload),
  adminDeactivate: (id) => api.delete(`/admin/products/${id}`),
}

export const categoryApi = {
  list: () => api.get('/categories'),
}

export const authApi = {
  login: (payload) => api.post('/auth/login', payload),
  register: (payload) => api.post('/auth/register', payload),
}

export const addressApi = {
  list: () => api.get('/auth/addresses'),
  create: (address) => api.post('/auth/addresses', address),
  update: (id, address) => api.put(`/auth/addresses/${id}`, address),
  remove: (id) => api.delete(`/auth/addresses/${id}`),
}

export const cartApi = {
  get: () => api.get('/cart'),
  add: (productId, quantity) => api.post('/cart/items', { productId, quantity }),
  setQuantity: (productId, quantity) => api.put(`/cart/items/${productId}`, { quantity }),
  remove: (productId) => api.delete(`/cart/items/${productId}`),
  clear: () => api.delete('/cart'),
}

export const wishlistApi = {
  get: () => api.get('/wishlist'),
  add: (productId) => api.post(`/wishlist/${productId}`),
  remove: (productId) => api.delete(`/wishlist/${productId}`),
}

export const orderApi = {
  list: () => api.get('/orders'),
  get: (id) => api.get(`/orders/${id}`),
  createPending: (addressId, idempotencyKey) => api.post('/orders/checkout', { addressId }, { headers: { 'Idempotency-Key': idempotencyKey } }),
  cancel: (id) => api.post(`/orders/${id}/cancel`),
}

export const paymentApi = {
  start: (orderId) => api.post('/payments/checkout-sessions', { orderId }),
  status: (sessionId) => api.get(`/payments/sessions/${encodeURIComponent(sessionId)}`),
}

export default api
