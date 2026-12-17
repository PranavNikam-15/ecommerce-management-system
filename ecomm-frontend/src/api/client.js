import axios from 'axios'

export const TOKEN_KEY = 'shop_token'

const client = axios.create({
  baseURL: '/api',
})

// Runs before EVERY request: add the token if we have one
client.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Runs after EVERY response: a 401 while holding a token means it expired
client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && localStorage.getItem(TOKEN_KEY)) {
      localStorage.removeItem(TOKEN_KEY)
      window.dispatchEvent(new Event('auth:expired'))
    }
    return Promise.reject(error)
  }
)

export function errorMessage(err) {
  if (!err.response) return 'Cannot reach the server. Is the backend running?'
  const data = err.response.data
  if (typeof data === 'string' && data) return data
  if (data?.message) return data.message
  if (data?.error) return data.error
  return `Request failed (${err.response.status})`
}

export default client;