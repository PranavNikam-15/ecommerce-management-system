import { useEffect, useState } from 'react'
import { userApi } from '../../api/services'
import { errorMessage } from '../../api/client'
import { toList } from '../../utils/normalize'
import { useToast } from '../../context/ToastContext'
import { dateTime } from '../../utils/format'
import Spinner from '../../components/Spinner'

function AdminUsers() {
  const toast = useToast()
  const [users, setUsers] = useState(null)
  const [selected, setSelected] = useState(null)

  useEffect(() => {
    async function load() {
      try {
        const { data } = await userApi.list()
        setUsers(toList(data))
      } catch (err) {
        toast.error(errorMessage(err))
      }
    }
    load()
  }, [])

  async function openUser(id) {
    try {
      const { data } = await userApi.get(id)
      setSelected(data)
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  if (!users) return <Spinner />

  return (
    <div>
      <div className="page-head">
        <h2>Users ({users.length})</h2>
      </div>

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Joined</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.name}</td>
                <td>{u.email}</td>
                <td>{dateTime(u.createdAt)}</td>
                <td className="right">
                  <button className="btn-ghost" onClick={() => openUser(u.id)}>View</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {selected && (
        <div className="modal-back" onClick={() => setSelected(null)}>
          <div className="card modal" onClick={(e) => e.stopPropagation()}>
            <h2>User #{selected.id}</h2>
            <p><strong>Name:</strong> {selected.name}</p>
            <p><strong>Email:</strong> {selected.email}</p>
            <p><strong>Joined:</strong> {dateTime(selected.createdAt)}</p>
            <div className="row end">
              <button className="btn" onClick={() => setSelected(null)}>Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default AdminUsers;