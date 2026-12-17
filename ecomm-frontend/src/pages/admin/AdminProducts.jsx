import { useEffect, useState } from 'react'
import { productApi } from '../../api/services'
import { errorMessage } from '../../api/client'
import { normalizeProduct, toList } from '../../utils/normalize'
import { useToast } from '../../context/ToastContext'
import { money } from '../../utils/format'
import Spinner from '../../components/Spinner'

const EMPTY_FORM = { name: '', category: '', description: '', price: '', stock: '' }

function AdminProducts() {
  const toast = useToast()
  const [products, setProducts] = useState(null)
  const [editing, setEditing] = useState(null) // null = closed, {} = new product, {id...} = edit
  const [form, setForm] = useState(EMPTY_FORM)
  const [busy, setBusy] = useState(false)

  async function load() {
    try {
      const { data } = await productApi.list()
      setProducts(toList(data).map(normalizeProduct))
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  useEffect(() => {
    load()
  }, [])

  function openNew() {
    setForm(EMPTY_FORM)
    setEditing({})
  }

  function openEdit(p) {
    setForm({
      name: p.name,
      category: p.category,
      description: p.description,
      price: p.price,
      stock: p.stock,
    })
    setEditing(p)
  }

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  async function save(e) {
    e.preventDefault()
    const body = {
      name: form.name.trim(),
      category: form.category.trim(),
      description: form.description.trim(),
      price: Number(form.price),
      stock: Number(form.stock),
    }
    if (body.price < 0 || body.stock < 0 || !Number.isInteger(body.stock)) {
      toast.error('Price cannot be negative, and stock must be a whole number (0 or more).')
      return
    }

    setBusy(true)
    try {
      if (editing.id) {
        await productApi.update(editing.id, body)
        toast.success('Product updated')
      } else {
        await productApi.create(body)
        toast.success('Product created')
      }
      setEditing(null)
      await load()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  if (!products) return <Spinner />

  return (
    <div>
      <div className="page-head">
        <h2>Products ({products.length})</h2>
        <button className="btn" onClick={openNew}>Add product</button>
      </div>

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Category</th>
              <th>Price</th>
              <th>Stock</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {products.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td>{p.name}</td>
                <td>{p.category || '—'}</td>
                <td>{money(p.price)}</td>
                <td className={p.stock <= 0 ? 'warn' : ''}>{p.stock}</td>
                <td className="right">
                  <button className="btn-ghost" onClick={() => openEdit(p)}>Edit</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {editing && (
        <div className="modal-back" onClick={() => setEditing(null)}>
          {/* stopPropagation: clicking inside the form must not close the modal */}
          <form className="card modal" onClick={(e) => e.stopPropagation()} onSubmit={save}>
            <h2>{editing.id ? `Edit product #${editing.id}` : 'New product'}</h2>

            <label>
              Name
              <input name="name" required value={form.name} onChange={handleChange} />
            </label>

            <label>
              Category
              <input name="category" value={form.category} onChange={handleChange} />
            </label>

            <label>
              Description
              <textarea
                name="description"
                rows={3}
                value={form.description}
                onChange={handleChange}
              />
            </label>

            <div className="two">
              <label>
                Price (₹)
                <input
                  name="price"
                  type="number"
                  min="0"
                  step="0.01"
                  required
                  value={form.price}
                  onChange={handleChange}
                />
              </label>
              <label>
                Stock
                <input
                  name="stock"
                  type="number"
                  min="0"
                  step="1"
                  required
                  value={form.stock}
                  onChange={handleChange}
                />
              </label>
            </div>

            <div className="row end">
              <button type="button" className="btn-ghost" onClick={() => setEditing(null)}>
                Cancel
              </button>
              <button className="btn" disabled={busy}>
                {busy ? 'Saving…' : 'Save product'}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  )
}

export default AdminProducts;