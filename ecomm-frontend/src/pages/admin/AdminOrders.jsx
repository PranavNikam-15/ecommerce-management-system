import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { orderApi } from '../../api/services'
import { errorMessage } from '../../api/client'
import { normalizeOrder, toList } from '../../utils/normalize'
import { useToast } from '../../context/ToastContext'
import { dateTime, money } from '../../utils/format'
import Spinner from '../../components/Spinner'
import StatusBadge from '../../components/StatusBadge'

const FILTERS = ['ALL', 'PENDING', 'CONFIRMED', 'FAILED', 'CANCELLED']

function AdminOrders() {
  const toast = useToast()
  const [orders, setOrders] = useState(null)
  const [filter, setFilter] = useState('ALL')
  const [busyId, setBusyId] = useState(null)

  async function load() {
    try {
      const { data } = await orderApi.all()
      const list = toList(data).map(normalizeOrder)
      setOrders(list.sort((a, b) => b.id - a.id))
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  useEffect(() => {
    load()
  }, [])

  // The backend only allows PENDING -> CONFIRMED or PENDING -> FAILED
  async function changeStatus(order, status) {
    const action = status === 'CONFIRMED' ? 'confirm' : 'mark as FAILED'
    if (!window.confirm(`Do you want to ${action} order #${order.id}?`)) return

    setBusyId(order.id)
    try {
      await orderApi.setStatus(order.id, status)
      toast.success(`Order #${order.id} is now ${status}`)
      await load()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusyId(null)
    }
  }

  if (!orders) return <Spinner />

  const visible = filter === 'ALL' ? orders : orders.filter((o) => o.status === filter)

  return (
    <div>
      <div className="page-head">
        <h2>Orders ({visible.length})</h2>
        <select className="select" value={filter} onChange={(e) => setFilter(e.target.value)}>
          {FILTERS.map((f) => (
            <option key={f} value={f}>{f === 'ALL' ? 'All statuses' : f}</option>
          ))}
        </select>
      </div>

      {visible.length === 0 ? (
        <div className="empty"><p className="muted">No orders with this status.</p></div>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Order</th>
                <th>User ID</th>
                <th>Date</th>
                <th>Total</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {visible.map((o) => (
                <tr key={o.id}>
                  <td><Link to={`/orders/${o.id}`}>#{o.id}</Link></td>
                  <td>{o.userId}</td>
                  <td>{dateTime(o.createdAt)}</td>
                  <td>{money(o.total)}</td>
                  <td><StatusBadge status={o.status} /></td>
                  <td className="right">
                    {o.status === 'PENDING' ? (
                      <div className="actions">
                        <button
                          className="btn-ghost"
                          disabled={busyId === o.id}
                          onClick={() => changeStatus(o, 'CONFIRMED')}
                        >
                          Confirm
                        </button>
                        <button
                          className="btn-ghost danger"
                          disabled={busyId === o.id}
                          onClick={() => changeStatus(o, 'FAILED')}
                        >
                          Mark failed
                        </button>
                      </div>
                    ) : (
                      <span className="muted small">No actions</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

export default AdminOrders;