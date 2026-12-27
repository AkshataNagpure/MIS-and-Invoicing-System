import { useCallback, useEffect, useState } from 'react'
import { BarChart3, LogOut, ShoppingBag } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import { getSalesProfile } from '../api/authApi.js'

function SalesDashboard() {
  const { signOut } = useAuth()
  const navigate = useNavigate()
  const [profile, setProfile] = useState(null)
  const [error, setError] = useState('')

  const clearError = useCallback(() => setError(''), [])
  useAutoDismiss(error, clearError, 5000)

  useEffect(() => {
    getSalesProfile()
      .then(setProfile)
      .catch((loadError) =>
        setError(loadError.response?.data?.message || 'Could not load profile.'),
      )
  }, [])

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  return (
    <main className="dashboard-page">
      <header className="dashboard-header">
        <div className="brand-mark dashboard-brand">
          <span className="brand-icon"><ShoppingBag size={22} /></span>
          <span>MIS and Invoicing System</span>
        </div>
        <button className="btn btn-outline-secondary" onClick={handleLogout} type="button">
          <LogOut size={17} className="me-2" />Logout
        </button>
      </header>

      <section className="dashboard-content">
        <header className="dashboard-heading">
          <p className="eyebrow">Sales workspace</p>
          <h1>Welcome{profile ? `, ${profile.fullName}` : ''}</h1>
        </header>
        {error && <div className="alert alert-danger">{error}</div>}

        {profile && (
          <section className="profile-card">
            <h2>Profile information</h2>
            <dl>
              <div><dt>Name</dt><dd>{profile.fullName}</dd></div>
              <div><dt>Email</dt><dd>{profile.email}</dd></div>
              <div><dt>Role</dt><dd>{profile.role.replace('_', ' ')}</dd></div>
              <div><dt>Status</dt><dd>{profile.status}</dd></div>
            </dl>
          </section>
        )}

        <section className="dashboard-section">
          <h2>Sales module overview</h2>
          <div className="module-grid">
            <article className="module-card">
              <BarChart3 size={24} />
              <h3>Sales management</h3>
              <p>Future invoicing and sales workflows will be available here.</p>
            </article>
            <article className="module-card">
              <ShoppingBag size={24} />
              <h3>Customer activity</h3>
              <p>Customer and transaction modules are reserved for later phases.</p>
            </article>
          </div>
        </section>
      </section>
    </main>
  )
}

export default SalesDashboard
