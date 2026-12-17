import { NavLink, Outlet } from 'react-router-dom'

function AdminLayout() {
  return (
    <div>
      <h1>Admin</h1>
      <div className="tabs">
        <NavLink to="/admin" end>Products</NavLink>
        <NavLink to="/admin/orders">Orders</NavLink>
        <NavLink to="/admin/users">Users</NavLink>
      </div>
      {/* the selected tab's page is drawn here */}
      <Outlet />
    </div>
  )
}

export default AdminLayout;