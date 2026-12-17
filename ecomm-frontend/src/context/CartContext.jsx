import { createContext, useContext, useEffect, useState } from 'react'
import { cartApi } from '../api/services'
import { errorMessage } from '../api/client'
import { normalizeCart } from '../utils/normalize'
import { useAuth } from './AuthContext'
import { useToast } from './ToastContext'

const CartContext = createContext(null)

export function useCart() {
  return useContext(CartContext)
}

const EMPTY_CART = { items: [], total: 0 }

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth()
  const toast = useToast()

  const [cart, setCart] = useState(EMPTY_CART)
  const [busy, setBusy] = useState(false)

  async function refresh() {
    if (!isAuthenticated) {
      setCart(EMPTY_CART)
      return
    }
    try {
      const { data } = await cartApi.get()
      setCart(normalizeCart(data))
    } catch {
      setCart(EMPTY_CART)
    }
  }

  useEffect(() => {
    refresh()
  }, [isAuthenticated])

  async function run(action, successMessage) {
    setBusy(true)
    try {
      await action()
      await refresh()
      if (successMessage) toast.success(successMessage)
      return true
    } catch (err) {
      toast.error(errorMessage(err))
      return false
    } finally {
      setBusy(false)
    }
  }

  const value = {
    cart,
    busy,
    count: cart.items.reduce((sum, i) => sum + i.quantity, 0),
    refresh,
    add: (productId, qty = 1) => run(() => cartApi.add(productId, qty), 'Added to cart'),
    setQuantity: (productId, qty) => run(() => cartApi.setQuantity(productId, qty)),
    remove: (productId) => run(() => cartApi.remove(productId), 'Item removed'),
    clear: () => run(() => cartApi.clear(), 'Cart emptied'),
  }

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}