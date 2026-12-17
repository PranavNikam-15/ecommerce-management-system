import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { productApi } from '../api/services'
import { errorMessage } from '../api/client'
import { normalizeProduct } from '../utils/normalize'
import { money } from '../utils/format'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import Spinner from '../components/Spinner'

function ProductDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isAuthenticated } = useAuth()
  const { add, busy } = useCart()
  const [product, setProduct] = useState(null)
  const [error, setError] = useState('')
  const [qty, setQty] = useState(1)

  useEffect(() => {
    async function load() {
      setError('')
      setProduct(null)
      try {
        const { data } = await productApi.get(id)
        setProduct(normalizeProduct(data))
      } catch (err) {
        setError(errorMessage(err))
      }
    }
    load()
  }, [id])

  function handleAdd() {
    if (!isAuthenticated) {
      navigate('/login', {
        state: { from: `/products/${id}`, message: 'Please log in to add items to your cart.' },
      })
      return
    }
    add(product.id, qty)
  }

  if (error) {
    return (
      <div>
        <div className="alert">{error}</div>
        <Link to="/">← Back to products</Link>
      </div>
    )
  }
  if (!product) return <Spinner />

  const soldOut = product.stock <= 0

  return (
    <div>
      <Link to="/">← Back to products</Link>
      <div className="detail">
        <div className="detail-img placeholder">{product.name[0]}</div>
        <div>
          <h1>{product.name}</h1>
          {product.category && <span className="chip">{product.category}</span>}
          <p className="price big">{money(product.price)}</p>
          <p>{product.description}</p>
          <p className={soldOut ? 'warn' : 'muted'}>
            {soldOut ? 'Out of stock' : `${product.stock} in stock`}
          </p>

          {!soldOut && (
            <div className="row">
              <div className="qty">
                <button onClick={() => setQty(qty - 1)} disabled={qty <= 1}>−</button>
                <span>{qty}</span>
                <button onClick={() => setQty(qty + 1)} disabled={qty >= product.stock}>+</button>
              </div>
              <button className="btn" disabled={busy} onClick={handleAdd}>Add to cart</button>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

export default ProductDetailPage;