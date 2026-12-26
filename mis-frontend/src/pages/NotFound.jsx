import { Link } from 'react-router-dom'

function NotFound() {
  return (
    <main className="auth-page">
      <section className="auth-layout">
        <div className="auth-form-panel">
          <div className="auth-form">
            <header className="auth-form-heading">
              <p className="eyebrow text-primary">404</p>
              <h2>Page not found</h2>
              <p>The page you requested does not exist.</p>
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

export default NotFound
