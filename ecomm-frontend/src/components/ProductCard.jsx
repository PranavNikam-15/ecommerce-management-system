import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { money } from '../utils/format'

function ProductCard({ product }) {
  const { id, name, category, description, price, stock } = product
  const { isAuthenticated } = useAuth()
  const { add } = useCart()
  const navigate = useNavigate()
  const [adding, setAdding] = useState(false) // only THIS card's button
  const soldOut = stock <= 0

  async function handleAdd() {
    if (!isAuthenticated) {
      navigate('/login', {
        state: { from: '/', message: 'Please log in to add items to your cart.' },
      })
      return
    }
    setAdding(true)
    await add(id, 1)
    setAdding(false)
  }

  return (
    <article className="card product-card">
      <Link to={`/products/${id}`}>
        <div className="card-img"></div>
      </Link>
      {category && <span className="chip">{category}</span>}
      <h3>
        <Link to={`/products/${id}`} className="plain-link">{name}</Link>
      </h3>
      <p className="muted clamp">{description}</p>
      <p className="price">{money(price)}</p>
      {stock > 0 && stock <= 5 && <small className="warn">Only {stock} left</small>}
      <button className="btn block" disabled={soldOut || adding} onClick={handleAdd}>
        {soldOut ? 'Sold out' : adding ? 'Adding…' : 'Add to cart'}
      </button>
    </article>
  )
}

export default ProductCard;