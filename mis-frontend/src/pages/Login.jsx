import { useCallback, useState } from 'react'
import { BriefcaseBusiness, Eye, EyeOff } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'

function Login() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [signedInUser, setSignedInUser] = useState(null)

  const clearErrorMessage = useCallback(() => setErrorMessage(''), [])
  const clearSignedInUser = useCallback(() => setSignedInUser(null), [])
  useAutoDismiss(errorMessage, clearErrorMessage, 5000)
  useAutoDismiss(signedInUser, clearSignedInUser, 5000)

  async function handleSubmit(event) {
    event.preventDefault()
    setErrorMessage('')
    setSignedInUser(null)
    setIsSubmitting(true)

    try {
      const result = await signIn({ email: email.trim(), password })
      setSignedInUser(result.user)
      setPassword('')
      navigate(
        result.user.role === 'ADMIN'
          ? '/admin/dashboard'
          : '/sales/dashboard',
        { replace: true },
      )
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message ||
          'Could not connect to the sign-in service. Please try again.',
      )
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-layout" aria-labelledby="login-heading">
        <aside className="auth-intro">
          <div className="brand-mark">
            <span className="brand-icon" aria-hidden="true">
              <BriefcaseBusiness size={22} />
            </span>
            <span>MIS and Invoicing System</span>
          </div>
          <div className="intro-copy">
            <p className="eyebrow">Management information system</p>
            <h1>Welcome back to your workspace.</h1>
            <p>Sign in securely to continue to the MIS and Invoicing System.</p>
          </div>
          <p className="auth-footer">Secure access for your organization.</p>
        </aside>

        <div className="auth-form-panel">
          <form className="auth-form" onSubmit={handleSubmit}>
            <header className="auth-form-heading">
              <h2 id="login-heading">Sign in</h2>
              <p>Enter the email and password for your account.</p>
            </header>

            {errorMessage && (
              <div className="alert alert-danger" role="alert">
                {errorMessage}
              </div>
            )}
            {signedInUser && (
              <div className="alert alert-success" role="status">
                Signed in as {signedInUser.fullName} (
                {signedInUser.role.replace('_', ' ')}). Dashboard navigation
                will be available with the role-based dashboard phase.
              </div>
            )}

            <div className="mb-3">
              <label className="form-label" htmlFor="loginEmail">
                Email address
              </label>
              <input
                autoComplete="username"
                className="form-control"
                id="loginEmail"
                onChange={(event) => setEmail(event.target.value)}
                required
                type="email"
                value={email}
              />
            </div>

            <div className="mb-3">
              <div className="d-flex align-items-center justify-content-between">
                <label className="form-label" htmlFor="loginPassword">
                  Password
                </label>
                <Link className="small fw-semibold mb-2" to="/forgot-password">
                  Forgot password?
                </Link>
              </div>
              <div className="password-input-wrap">
                <input
                  autoComplete="current-password"
                  className="form-control"
                  id="loginPassword"
                  onChange={(event) => setPassword(event.target.value)}
                  required
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                />
                <button
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                  className="password-toggle"
                  onClick={() => setShowPassword((visible) => !visible)}
                  type="button"
                >
                  {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <button
              className="btn btn-primary auth-submit w-100"
              disabled={isSubmitting}
              type="submit"
            >
              {isSubmitting ? (
                <>
                  <span
                    aria-hidden="true"
                    className="spinner-border spinner-border-sm me-2"
                  />
                  Signing in...
                </>
              ) : (
                'Sign in'
              )}
            </button>

            <p className="auth-alternate">
              New to the MIS and Invoicing System? <Link to="/register">Create an account</Link>
            </p>
          </form>
        </div>
      </section>
    </main>
  )
}

export default Login
