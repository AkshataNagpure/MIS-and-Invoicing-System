import { useCallback, useEffect, useState } from 'react'
import { Building2, LogOut, ShieldCheck, UserCircle2, Users } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  getAdminDashboard,
  getAdminUsers,
  updateUserStatus,
} from '../api/authApi.js'

function AdminDashboard() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()
  const [dashboard, setDashboard] = useState(null)
  const [users, setUsers] = useState([])
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [pendingUserAction, setPendingUserAction] = useState(null)
  const [updatingStatus, setUpdatingStatus] = useState(false)

  const clearError = useCallback(() => setError(''), [])
  const clearSuccess = useCallback(() => setSuccess(''), [])
  useAutoDismiss(error, clearError, 5000)
  useAutoDismiss(success, clearSuccess, 5000)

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

  function requestStatusChange(user, nextStatus) {
    setError('')
    setSuccess('')
    setPendingUserAction({ user, nextStatus })
  }

  function cancelStatusChange() {
    if (updatingStatus) return
    setPendingUserAction(null)
  }

  async function confirmStatusChange() {
    if (!pendingUserAction) return
    const { user, nextStatus } = pendingUserAction
    setError('')
    setSuccess('')
    setUpdatingStatus(true)
    try {
      await updateUserStatus(user.userId, nextStatus)
      setPendingUserAction(null)
      setSuccess(
        nextStatus === 'ACTIVE'
          ? 'User activated successfully.'
          : 'User deactivated successfully.',
      )
      await loadData()
    } catch (updateError) {
      setPendingUserAction(null)
      setError(updateError.response?.data?.message || 'Could not update user status.')
    } finally {
      setUpdatingStatus(false)
    }
  }

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  return (
    <main className="dashboard-page">
      <header className="dashboard-header">
        <button
          className="btn btn-link dashboard-brand p-0 text-decoration-none"
          onClick={() => navigate('/admin/dashboard')}
          type="button"
        >
          <span className="brand-icon"><Building2 size={22} /></span>
          <span>MIS and Invoicing System</span>
        </button>
        <div className="d-flex align-items-center gap-3">
          {user && (
            <div className="dashboard-user-info d-none d-md-flex align-items-center gap-2">
              <UserCircle2 size={18} aria-hidden="true" />
              <span>{user.fullName || user.email}</span>
            </div>
          )}
          <button className="btn btn-outline-secondary" onClick={handleLogout} type="button">
            <LogOut size={17} className="me-2" />Logout
          </button>
        </div>
      </header>

      <div className="admin-shell">
        <AdminSidebar />

        <div className="admin-shell-main">
        <header className="dashboard-heading">
          <h1>Admin dashboard</h1>
        </header>
        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        {success && <div className="alert alert-success" role="status">{success}</div>}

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
                        className={`btn btn-sm ${
                          user.status === 'ACTIVE' ? 'btn-outline-danger' : 'btn-outline-success'
                        }`}
                        onClick={() =>
                          requestStatusChange(
                            user,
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
        </div>
      </div>
      {pendingUserAction && (
        <div
          aria-labelledby="user-status-modal-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="user-status-modal-title">
                  {pendingUserAction.nextStatus === 'ACTIVE'
                    ? 'Confirm Activation'
                    : 'Confirm Deactivation'}
                </h2>
                <button
                  aria-label="Close"
                  className="btn-close"
                  disabled={updatingStatus}
                  onClick={cancelStatusChange}
                  type="button"
                />
              </div>
              <div className="modal-body">
                <p className="mb-2">
                  Are you sure you want to{' '}
                  {pendingUserAction.nextStatus === 'ACTIVE' ? 'activate' : 'deactivate'}{' '}
                  <strong>{pendingUserAction.user.fullName}</strong> (
                  {pendingUserAction.user.email})?
                </p>
                <p className="text-secondary small mb-0">
                  {pendingUserAction.nextStatus === 'ACTIVE'
                    ? 'This Sales Person account will be marked ACTIVE and will be able to sign in again.'
                    : 'This Sales Person account will be marked INACTIVE and will not be able to sign in until activated again.'}
                </p>
              </div>
              <div className="modal-footer">
                <button
                  className="btn btn-outline-secondary"
                  disabled={updatingStatus}
                  onClick={cancelStatusChange}
                  type="button"
                >
                  Cancel
                </button>
                <button
                  className={`btn ${
                    pendingUserAction.nextStatus === 'ACTIVE' ? 'btn-success' : 'btn-danger'
                  }`}
                  disabled={updatingStatus}
                  onClick={confirmStatusChange}
                  type="button"
                >
                  {updatingStatus
                    ? pendingUserAction.nextStatus === 'ACTIVE'
                      ? 'Activating...'
                      : 'Deactivating...'
                    : pendingUserAction.nextStatus === 'ACTIVE'
                      ? 'Confirm Activate'
                      : 'Confirm Deactivate'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </main>
  )
}

export default AdminDashboard
