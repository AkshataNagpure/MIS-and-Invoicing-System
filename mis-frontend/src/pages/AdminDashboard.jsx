import { useEffect, useState } from 'react'
import { LogOut, ShieldCheck, Users, FolderKanban } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import useAuth from '../auth/useAuth.js'
import {
  getAdminDashboard,
  getAdminUsers,
  updateUserStatus,
} from '../api/authApi.js'

function AdminDashboard() {
  const { signOut } = useAuth()
  const navigate = useNavigate()
  const [dashboard, setDashboard] = useState(null)
  const [users, setUsers] = useState([])
  const [error, setError] = useState('')

  async function loadData() {
    setError('')
    try {
      const [dashboardData, userData] = await Promise.all([
        getAdminDashboard(),
        getAdminUsers(),
      ])
      setDashboard(dashboardData)
      setUsers(userData)
    } catch (loadError) {
      setError(loadError.response?.data?.message || 'Could not load dashboard data.')
    }
  }

  useEffect(() => {
    let cancelled = false
    Promise.all([getAdminDashboard(), getAdminUsers()])
      .then(([dashboardData, userData]) => {
        if (!cancelled) {
          setDashboard(dashboardData)
          setUsers(userData)
        }
      })
      .catch((loadError) => {
        if (!cancelled) {
          setError(loadError.response?.data?.message || 'Could not load dashboard data.')
        }
      })
    return () => {
      cancelled = true
    }
  }, [])

  async function changeStatus(userId, status) {
    try {
      await updateUserStatus(userId, status)
      await loadData()
    } catch (updateError) {
      setError(updateError.response?.data?.message || 'Could not update user status.')
    }
  }

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  return (
    <main className="dashboard-page">
      <header className="dashboard-header">
        <div className="brand-mark dashboard-brand">
          <span className="brand-icon"><ShieldCheck size={22} /></span>
          <span>MIS and Invoicing System</span>
        </div>
        <button className="btn btn-outline-secondary" onClick={handleLogout} type="button">
          <LogOut size={17} className="me-2" />Logout
        </button>
      </header>

      <section className="dashboard-content">
        <header className="dashboard-heading">
          <p className="eyebrow">Administration</p>
          <h1>Admin dashboard</h1>
          <button
            className="btn btn-primary mt-3"
            onClick={() => navigate('/admin/groups')}
            type="button"
          >
            <FolderKanban size={18} className="me-2" />
            Manage Groups
          </button>
        </header>
        {error && <div className="alert alert-danger">{error}</div>}

        <div className="stat-grid">
          <article className="stat-card">
            <Users size={22} />
            <span>Total users</span>
            <strong>{dashboard?.totalUsers ?? '-'}</strong>
          </article>
          <article className="stat-card">
            <ShieldCheck size={22} />
            <span>Active users</span>
            <strong>{dashboard?.activeUsers ?? '-'}</strong>
          </article>
          <article className="stat-card">
            <Users size={22} />
            <span>Inactive users</span>
            <strong>{dashboard?.inactiveUsers ?? '-'}</strong>
          </article>
        </div>

        <section className="dashboard-section">
          <h2>User management — Sales Persons</h2>
          <div className="table-responsive">
            <table className="table align-middle">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Status</th>
                  <th>Verified</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {users.map((user) => (
                  <tr key={user.userId}>
                    <td>{user.fullName}</td>
                    <td>{user.email}</td>
                    <td><span className={`status-badge ${user.status.toLowerCase()}`}>{user.status}</span></td>
                    <td>{user.emailVerified ? 'Yes' : 'No'}</td>
                    <td>
                      <button
                        className="btn btn-sm btn-outline-primary"
                        onClick={() =>
                          changeStatus(
                            user.userId,
                            user.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE',
                          )}
                        type="button"
                      >
                        {user.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        <section className="dashboard-section">
          <h2>Recently registered users</h2>
          <div className="recent-grid">
            {(dashboard?.recentUsers || []).map((user) => (
              <article className="recent-card" key={user.userId}>
                <strong>{user.fullName}</strong>
                <span>{user.email}</span>
                <small>{user.role.replace('_', ' ')}</small>
              </article>
            ))}
          </div>
        </section>
      </section>
    </main>
  )
}

export default AdminDashboard
