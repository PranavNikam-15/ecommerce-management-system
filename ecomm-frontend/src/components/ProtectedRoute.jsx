import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import Spinner from './Spinner'

// <ProtectedRoute />           -> any logged-in user
// <ProtectedRoute adminOnly /> -> ROLE_ADMIN only (used in Stage 9)
function ProtectedRoute({ adminOnly = false }) {
  const { isAuthenticated, isAdmin, loading } = useAuth()
  const location = useLocation()

  if (loading) return <Spinner />

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }

  if (adminOnly && !isAdmin) {
    return (
      <div className="empty">
        <h2>403 — Admins only</h2>
        <p className="muted">Your account does not have permission to view this page.</p>
      </div>
    )
  }

  return <Outlet />
}

export default ProtectedRoute;