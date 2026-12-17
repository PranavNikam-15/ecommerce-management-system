import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { orderApi } from '../api/services'
import { normalizeOrder, toList } from '../utils/normalize'
import { dateOnly, money } from '../utils/format'
import { CartIcon, ChevronIcon, LogoutIcon, OrdersIcon, ShieldIcon } from '../components/Icons'

const ROLE_LABELS = { ROLE_ADMIN: 'Admin', ROLE_USER: 'Customer' }

function getInitials(name = '') {
  const parts = name.trim().split(/\s+/).filter(Boolean)
  if (parts.length === 0) return '?'
  const first = parts[0][0]
  const last = parts.length > 1 ? parts[parts.length - 1][0] : ''
  return (first + last).toUpperCase()
}

function ProfilePage() {
  const { user, roles, isAdmin, logout } = useAuth()
  const { count } = useCart()
  const navigate = useNavigate()
  const [orders, setOrders] = useState(null) // null = still loading

  useEffect(() => {
    async function load() {
      try {
        const { data } = await orderApi.mine()
        setOrders(toList(data).map(normalizeOrder))
      } catch {
        setOrders([])
      }
    }
    load()
  }, [])

  function handleLogout() {
    navigate('/')
    logout()
  }

  // stats from the orders list
  const paidOrders = orders ? orders.filter((o) => o.status === 'CONFIRMED') : []
  const totalSpent = paidOrders.reduce((sum, o) => sum + o.total, 0)
  const show = (value) => (orders === null ? '—' : value)

  return (
    <div className="narrow">
      {/* header */}
      <section className="profile-header">
        <div className="avatar">{getInitials(user?.name ?? user?.email)}</div>
        <div>
          <h1>{user?.name ?? 'My account'}</h1>
          <div className="email">{user?.email}</div>
          <div className="role-chips">
            {roles.map((r) => (
              <span className="role-chip" key={r}>
                {ROLE_LABELS[r] ?? r.replace('ROLE_', '')}
              </span>
            ))}
          </div>
        </div>
      </section>

      {/* stats */}
      <section className="stats">
        <div className="card stat">
          <div className="label">Orders</div>
          <div className="value">{show(orders?.length)}</div>
        </div>
        <div className="card stat">
          <div className="label">Paid orders</div>
          <div className="value">{show(paidOrders.length)}</div>
        </div>
        <div className="card stat">
          <div className="label">Total spent</div>
          <div className="value">{show(money(totalSpent))}</div>
        </div>
      </section>

      {/* actions */}
      <h2 className="section-title">Account</h2>
      <div className="card list">
        <Link to="/orders" className="action-row">
          <span className="action-icon"><OrdersIcon /></span>
          <span className="action-text">
            <strong>My orders</strong>
            <span className="muted small">View, pay or cancel your orders</span>
          </span>
          <ChevronIcon className="chev" />
        </Link>

        <Link to="/cart" className="action-row">
          <span className="action-icon"><CartIcon /></span>
          <span className="action-text">
            <strong>Your cart</strong>
            <span className="muted small">
              {count === 0 ? 'Your cart is empty' : `${count} item${count > 1 ? 's' : ''} waiting`}
            </span>
          </span>
          <ChevronIcon className="chev" />
        </Link>

        {isAdmin && (
          <Link to="/admin" className="action-row">
            <span className="action-icon"><ShieldIcon /></span>
            <span className="action-text">
              <strong>Admin dashboard</strong>
              <span className="muted small">Manage products, orders and users</span>
            </span>
            <ChevronIcon className="chev" />
          </Link>
        )}

        <button className="action-row danger" onClick={handleLogout}>
          <span className="action-icon"><LogoutIcon /></span>
          <span className="action-text">
            <strong>Log out</strong>
            <span className="small">Sign out of this device</span>
          </span>
        </button>
      </div>

      {/* details */}
      <h2 className="section-title">Account details</h2>
      <div className="card list">
        <div className="kv"><span className="muted">Customer ID</span><strong>#{user?.id ?? '—'}</strong></div>
        <div className="kv"><span className="muted">Full name</span><strong>{user?.name ?? '—'}</strong></div>
        <div className="kv"><span className="muted">Email</span><strong>{user?.email ?? '—'}</strong></div>
        <div className="kv"><span className="muted">Member since</span><strong>{dateOnly(user?.createdAt) || '—'}</strong></div>
      </div>
    </div>
  )
}

export default ProfilePage;