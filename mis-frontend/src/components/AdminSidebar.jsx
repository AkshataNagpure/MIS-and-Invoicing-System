import { useState } from 'react'
import {
  Building2,
  FileSpreadsheet,
  FolderKanban,
  LayoutDashboard,
  MapPin,
  Menu,
  Receipt,
  Tags,
  X,
} from 'lucide-react'
import { NavLink } from 'react-router-dom'

const NAV_ITEMS = [
  { label: 'Dashboard', to: '/admin/dashboard', icon: LayoutDashboard, enabled: true },
  { label: 'Manage Groups', to: '/admin/groups', icon: FolderKanban, enabled: true },
  { label: 'Manage Chain', to: '/admin/chains', icon: Building2, enabled: true },
  { label: 'Manage Brands', to: '/admin/brands', icon: Tags, enabled: true },
  { label: 'Manage SubZones', to: '/admin/zones', icon: MapPin, enabled: true },
  { label: 'Manage Estimate', to: '/admin/estimates', icon: FileSpreadsheet, enabled: true },
  { label: 'Manage Invoices', to: '/admin/invoices', icon: Receipt, enabled: true },
]

function AdminSidebar() {
  const [mobileOpen, setMobileOpen] = useState(false)

  return (
    <aside className="admin-sidebar" aria-label="Administration navigation">
      <div className="admin-sidebar-mobile-bar">
        <span className="admin-sidebar-title">Navigation</span>
        <button
          aria-expanded={mobileOpen}
          aria-label="Toggle navigation menu"
          className="btn btn-sm btn-outline-secondary"
          onClick={() => setMobileOpen((current) => !current)}
          type="button"
        >
          {mobileOpen ? <X size={16} /> : <Menu size={16} />}
        </button>
      </div>
      <nav className={`admin-sidebar-nav${mobileOpen ? ' open' : ''}`}>
        <p className="admin-sidebar-section-label">Administration</p>
        {NAV_ITEMS.map((item) => {
          const Icon = item.icon
          if (!item.enabled) {
            return (
              <span
                aria-disabled="true"
                className="admin-sidebar-item disabled"
                key={item.label}
                title="Planned in a future assignment"
              >
                <Icon size={18} aria-hidden="true" />
                <span>{item.label}</span>
                <small className="admin-sidebar-soon">Soon</small>
              </span>
            )
          }
          return (
            <NavLink
              className={({ isActive }) =>
                `admin-sidebar-item${isActive ? ' active' : ''}`
              }
              key={item.label}
              onClick={() => setMobileOpen(false)}
              to={item.to}
            >
              <Icon size={18} aria-hidden="true" />
              <span>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>
    </aside>
  )
}

export default AdminSidebar
