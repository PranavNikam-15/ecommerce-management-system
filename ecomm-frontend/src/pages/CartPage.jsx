import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { cartApi } from '../api/services'
import { errorMessage } from '../api/client'
import { normalizeOrder } from '../utils/normalize'
import { useCart } from '../context/CartContext'
import { useToast } from '../context/ToastContext'
import { money } from '../utils/format'

function CartPage() {
  const { cart, busy, setQuantity, remove, clear, refresh } = useCart()
  const toast = useToast()
  const navigate = useNavigate()
  const [placing, setPlacing] = useState(false)

  async function checkout() {
    setPlacing(true)
    try {
      const { data } = await cartApi.checkout()
      const order = normalizeOrder(data)
      await refresh() // the backend emptied the cart
      toast.success('Order placed. Complete the payment to confirm it.')
      navigate(`/orders/${order.id}`)
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setPlacing(false)
    }
  }

  if (cart.items.length === 0) {
    return (
      <div className="empty">
        <h2>Your cart is empty</h2>
        <p className="muted">Add a few products and they will show up here.</p>
        <Link to="/">Browse products</Link>
      </div>
    )
  }

  return (
    <div>
      <div className="page-head">
        <h1>Your cart</h1>
        <button className="btn-ghost" disabled={busy} onClick={clear}>Empty cart</button>
      </div>

      <div className="cart-layout">
        <div className="card list">
          {cart.items.map((item) => (
            <div className="cart-row" key={item.productId}>
              <div className="grow">
                <Link to={`/products/${item.productId}`} className="plain-link">
                  <strong>{item.name}</strong>
                </Link>
                <div className="muted">{money(item.price)} each</div>
              </div>

              <div className="qty">
                <button
                  disabled={busy || item.quantity <= 1}
                  onClick={() => setQuantity(item.productId, item.quantity - 1)}
                >
                  −
                </button>
                <span>{item.quantity}</span>
                <button
                  disabled={busy}
                  onClick={() => setQuantity(item.productId, item.quantity + 1)}
                >
                  +
                </button>
              </div>

              <strong className="line-total">{money(item.subtotal)}</strong>

              <button className="btn-ghost" disabled={busy} onClick={() => remove(item.productId)}>
                Remove
              </button>
            </div>
          ))}
        </div>

        <aside className="card summary">
          <h2>Summary</h2>
          <div className="sum-row">
            <span>Total</span>
            <strong className="price big">{money(cart.total)}</strong>
          </div>
          <p className="muted small">Stock is reserved when you place the order.</p>
          <button className="btn block" disabled={placing || busy} onClick={checkout}>
            {placing ? 'Placing order…' : 'Place order'}
          </button>
        </aside>
      </div>
    </div>
  )
}

export default CartPage;
