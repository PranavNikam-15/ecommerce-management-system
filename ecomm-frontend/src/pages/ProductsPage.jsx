import { useEffect, useState } from 'react'
import { productApi } from '../api/services'
import { errorMessage } from '../api/client'
import { normalizeProduct, toList } from '../utils/normalize'
import ProductCard from '../components/ProductCard'
import Spinner from '../components/Spinner'

function ProductsPage() {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const { data } = await productApi.list()
        setProducts(toList(data).map(normalizeProduct))
      } catch (err) {
        setError(errorMessage(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  // unique, non-empty categories from the loaded products
  const categories = [...new Set(products.map((p) => p.category).filter(Boolean))]

  const visible = products.filter(
    (p) =>
      p.name.toLowerCase().includes(query.toLowerCase()) &&
      (category === '' || p.category === category)
  )

  return (
    <div>
      <h1>Products</h1>

      <div className="toolbar">
        <input
          className="search"
          type="search"
          placeholder="Search products"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <select value={category} onChange={(e) => setCategory(e.target.value)}>
          <option value="">All categories</option>
          {categories.map((c) => (
            <option key={c} value={c}>{c}</option>
          ))}
        </select>
      </div>

      {loading && <Spinner />}
      {error && <div className="alert">{error}</div>}
      {!loading && !error && visible.length === 0 && <p>No products found.</p>}

      <div className="grid">
        {visible.map((p) => (
          <ProductCard key={p.id} product={p} />
        ))}
      </div>
    </div>
  )
}

export default ProductsPage;