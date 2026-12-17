import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { orderApi, paymentApi } from '../api/services'
import { errorMessage } from '../api/client'
import { normalizeOrder } from '../utils/normalize'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { dateTime, money } from '../utils/format'
import { loadRazorpay } from '../utils/razorpay'
import Spinner from '../components/Spinner'
import StatusBadge from '../components/StatusBadge'

function OrderDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const toast = useToast()

  const [order, setOrder] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function load() {
    try {
      const { data } = await orderApi.get(id)
      setOrder(normalizeOrder(data))
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  useEffect(() => {
    load()
  }, [id])

  async function cancel() {
    if (!window.confirm('Cancel this order?')) return
    setBusy(true)
    try {
      await orderApi.cancel(id)
      toast.success('Order cancelled')
      await load()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  async function pay() {
    setBusy(true)
    try {
      // 1. load Razorpay's script
      const loaded = await loadRazorpay()
      if (!loaded) throw new Error('Could not load Razorpay. Check your internet connection.')

      // 2. ask our backend to create the payment request
      const { data: p } = await paymentApi.create(order.id)

      // 3. open the popup
      const razorpay = new window.Razorpay({
        key: p.keyId,
        order_id: p.razorpayOrderId,
        currency: p.currency,
        name: 'shop.',
        description: `Order #${order.id}`,
        prefill: { name: user?.name, email: user?.email },
        theme: { color: '#0f5c4d' },

        // 4. runs after a successful payment: our backend verifies the signature
        handler: async (response) => {
          try {
            await paymentApi.verify({
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            })
            toast.success('Payment successful. Order confirmed!')
          } catch (err) {
            toast.error(errorMessage(err))
          } finally {
            await load()
            setBusy(false)
          }
        },

        // user closed the popup without paying
        modal: {
          ondismiss: () => {
            setBusy(false)
            toast.error('Payment window closed. You can pay again any time.')
          },
        },
      })

      razorpay.on('payment.failed', (res) => {
        toast.error(res.error?.description || 'Payment failed')
      })

      razorpay.open()
    } catch (err) {
      toast.error(err.response ? errorMessage(err) : err.message)
      setBusy(false)
    }
  }

  if (error) {
    return (
      <div>
        <div className="alert">{error}</div>
        <Link to="/orders">← My orders</Link>
      </div>
    )
  }
  if (!order) return <Spinner />

  // an admin may open any order, but only the owner can pay for it
  const isOwner = user?.id === order.userId

  return (
    <div className="narrow">
      <Link to="/orders">← My orders</Link>

      <div className="page-head">
        <h1>Order #{order.id}</h1>
        <StatusBadge status={order.status} />
      </div>
      <p className="muted">Placed {dateTime(order.createdAt)}</p>

      <div className="card list">
        {order.items.map((item) => (
          <div className="order-item" key={item.id}>
            <span className="grow">{item.name}</span>
            <span className="muted">{item.quantity} × {money(item.price)}</span>
            <strong>{money(item.subtotal)}</strong>
          </div>
        ))}
        <div className="order-item total">
          <span className="grow">Total</span>
          <strong className="price big">{money(order.total)}</strong>
        </div>
      </div>

      {order.status === 'PENDING' && (
        <div className="row end">
          <button className="btn-ghost" disabled={busy} onClick={cancel}>Cancel order</button>
          {isOwner && (
            <button className="btn" disabled={busy} onClick={pay}>Pay {money(order.total)}</button>
          )}
        </div>
      )}

      {order.status === 'FAILED' && (
        <div className="alert">This order failed. The stock was returned.</div>
      )}
      {order.status === 'CANCELLED' && <p className="muted">This order was cancelled.</p>}
    </div>
  )
}

export default OrderDetailPage;
