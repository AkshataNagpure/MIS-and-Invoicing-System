import { Link } from 'react-router-dom'

function Unauthorized() {
  return (
    <main className="auth-page">
      <section className="auth-layout" aria-labelledby="unauthorized-heading">
        <div className="auth-form-panel">
          <div className="auth-form">
            <header className="auth-form-heading">
              <h2 id="unauthorized-heading">Access denied</h2>
              <p>Your account does not have permission to view this page.</p>
            </header>
            <Link className="btn btn-primary auth-submit" to="/login">
              Return to sign in
            </Link>
          </div>
        </div>
      </section>
    </main>
  )
}

export default Unauthorized
