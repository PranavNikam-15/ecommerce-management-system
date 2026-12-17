import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { orderApi } from '../api/services'
import { errorMessage } from '../api/client'
import { normalizeOrder, toList } from '../utils/normalize'
import { dateTime, money } from '../utils/format'
import Spinner from '../components/Spinner'
import StatusBadge from '../components/StatusBadge'

function OrdersPage() {
  const [orders, setOrders] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const { data } = await orderApi.mine()
        const list = toList(data).map(normalizeOrder)
        setOrders(list.sort((a, b) => b.id - a.id)) // newest first
      } catch (err) {
        setError(errorMessage(err))
      }
    }
    load()
  }, [])

  if (error) return <div className="alert">{error}</div>
  if (!orders) return <Spinner />

  if (orders.length === 0) {
    return (
      <div className="empty">
        <h2>No orders yet</h2>
        <p className="muted">Your orders will appear here after checkout.</p>
        <Link to="/">Start shopping</Link>
      </div>
    )
  }

  return (
    <div>
      <h1>My orders</h1>
      <div className="card list">
        {orders.map((o) => (
          <Link to={`/orders/${o.id}`} className="order-row" key={o.id}>
            <div className="grow">
              <strong>Order #{o.id}</strong>
              <div className="muted small">{dateTime(o.createdAt)}</div>
            </div>
            <StatusBadge status={o.status} />
            <strong>{money(o.total)}</strong>
          </Link>
        ))}
      </div>
    </div>
  )
}

export default OrdersPage;