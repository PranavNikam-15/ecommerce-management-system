import { createContext, useContext, useEffect, useState } from 'react'
import { authApi, userApi } from '../api/services'
import { TOKEN_KEY } from '../api/client'
import { decodeJwt } from '../utils/jwt'
import { extractRoles } from '../utils/normalize'

const AuthContext = createContext(null)

export function useAuth() {
  return useContext(AuthContext)
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(localStorage.getItem(TOKEN_KEY))
  const [user, setUser] = useState(null)
  const [roles, setRoles] = useState([])
  const [loading, setLoading] = useState(true)

  async function loadUser(tok) {
    const claims = decodeJwt(tok)
    let me = null
    try {
      const res = await userApi.me()
      me = res.data
    } catch {
      // invalid token: the interceptor already logs us out
    }
    setUser(me ?? (claims ? { email: claims.sub } : null))
    setRoles(extractRoles(me, claims))
  }

  useEffect(() => {
    async function restore() {
      if (token) await loadUser(token)
      setLoading(false)
    }
    restore()
  }, [])

  function logout() {
    localStorage.removeItem(TOKEN_KEY)
    setToken(null)
    setUser(null)
    setRoles([])
  }

  useEffect(() => {
    window.addEventListener('auth:expired', logout)
    return () => window.removeEventListener('auth:expired', logout)
  }, [])

  async function login(email, password) {
    const { data } = await authApi.login({ email, password })
    const tok = data.token ?? data.accessToken
    if (!tok) throw new Error('No token in the login response')

    localStorage.setItem(TOKEN_KEY, tok)
    setToken(tok)
    await loadUser(tok)
  }

  function register(name, email, password) {
    return authApi.register({ name, email, password })
  }

  const value = {
    token,
    user,
    roles,
    loading,
    isAuthenticated: !!token,
    isAdmin: roles.includes('ROLE_ADMIN'),
    login,
    logout,
    register,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}