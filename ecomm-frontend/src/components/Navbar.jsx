import { Link, NavLink } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { CartIcon, UserIcon } from './Icons'

function Navbar() {
  const { isAuthenticated, isAdmin } = useAuth()
  const { count } = useCart()

  return (
    <header className="navbar">
      <Link to="/" className="brand">shop.</Link>

      <nav>
        <NavLink to="/" end>Products</NavLink>

        {isAuthenticated ? (
          <>
            {isAdmin && <NavLink to="/admin">Admin</NavLink>}

            <NavLink
              to="/cart"
              className="icon-link"
              title="Cart"
              aria-label={`Cart, ${count} items`}
            >
              <CartIcon />
              {count > 0 && <span className="badge">{count > 99 ? '99+' : count}</span>}
            </NavLink>

            <NavLink to="/profile" className="icon-link" title="Profile" aria-label="Profile">
              <UserIcon />
            </NavLink>
          </>
        ) : (
          <>
            <NavLink to="/login">Log in</NavLink>
            <NavLink to="/register">Register</NavLink>
          </>
        )}
      </nav>
    </header>
  )
}

export default Navbar;