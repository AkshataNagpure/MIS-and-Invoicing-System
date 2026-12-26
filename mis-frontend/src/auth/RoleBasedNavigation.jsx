import { NavLink } from 'react-router-dom'
import useAuth from './useAuth.js'

function RoleBasedNavigation() {
  const { user } = useAuth()
  if (!user) {
    return null
  }

  const links = user.role === 'ADMIN'
    ? [
        { label: 'Admin dashboard', to: '/admin/dashboard' },
        { label: 'Sales workspace', to: '/sales/dashboard' },
        { label: 'User management', to: '/admin/users' },
      ]
    : [{ label: 'Sales dashboard', to: '/sales/dashboard' }]

  return (
    <nav aria-label="Role-based navigation" className="d-flex flex-wrap gap-3">
      {links.map((link) => (
        <NavLink key={link.to} to={link.to}>
          {link.label}
        </NavLink>
      ))}
    </nav>
  )
}

export default RoleBasedNavigation
