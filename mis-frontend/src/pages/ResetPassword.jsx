import { useCallback, useState } from 'react'
import { BriefcaseBusiness, Eye, EyeOff } from 'lucide-react'
import { Link, useSearchParams } from 'react-router-dom'
import { resetPassword } from '../api/authApi.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'

const passwordPattern =
  /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9\s])\S{8,72}$/

function ResetPassword() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token') || ''
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState(
    token ? '' : 'This reset link is missing its token. Request a new link.',
  )
  const [successMessage, setSuccessMessage] = useState('')

  const clearErrorMessage = useCallback(() => setErrorMessage(''), [])
  const clearSuccessMessage = useCallback(() => setSuccessMessage(''), [])
  useAutoDismiss(errorMessage, clearErrorMessage, 5000)
  useAutoDismiss(successMessage, clearSuccessMessage, 5000)

  async function handleSubmit(event) {
    event.preventDefault()
    setErrorMessage('')
    setSuccessMessage('')

    if (!passwordPattern.test(password)) {
      setErrorMessage(
        'Use 8-72 characters with uppercase, lowercase, a number, and a symbol.',
      )
      return
    }
    if (new TextEncoder().encode(password).length > 72) {
      setErrorMessage('Password is too long when encoded. Use a shorter password.')
      return
    }
    if (password !== confirmPassword) {
      setErrorMessage('Passwords do not match.')
      return
    }

    setIsSubmitting(true)
    try {
      const result = await resetPassword({ token, password, confirmPassword })
      setSuccessMessage(result.message)
      setPassword('')
      setConfirmPassword('')
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message ||
          'Could not reset your password. Request a new reset link and try again.',
      )
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-layout" aria-labelledby="reset-heading">
        <aside className="auth-intro">
          <div className="brand-mark">
            <span className="brand-icon" aria-hidden="true">
              <BriefcaseBusiness size={22} />
            </span>
            <span>MIS and Invoicing System</span>
          </div>
          <div className="intro-copy">
            <p className="eyebrow">Secure account recovery</p>
            <h1>Choose a new password.</h1>
            <p>Your new password will replace the password on this account.</p>
          </div>
          <p className="auth-footer">Use a unique password you have not reused.</p>
        </aside>

        <div className="auth-form-panel">
          <form className="auth-form" onSubmit={handleSubmit}>
            <header className="auth-form-heading">
              <h2 id="reset-heading">Reset password</h2>
              <p>Create and confirm your new password.</p>
            </header>

            {errorMessage && (
              <div className="alert alert-danger" role="alert">
                {errorMessage}
              </div>
            )}
            {successMessage && (
              <div className="alert alert-success" role="status">
                {successMessage} <Link to="/login">Sign in</Link>.
              </div>
            )}

            <div className="mb-3">
              <label className="form-label" htmlFor="newPassword">
                New password
              </label>
              <div className="password-input-wrap">
                <input
                  autoComplete="new-password"
                  className="form-control"
                  id="newPassword"
                  maxLength={72}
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
              <p className="password-hint">
                8-72 characters, including uppercase, lowercase, a number, and a
                symbol.
              </p>
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="confirmNewPassword">
                Confirm new password
              </label>
              <div className="password-input-wrap">
                <input
                  autoComplete="new-password"
                  className="form-control"
                  id="confirmNewPassword"
                  maxLength={72}
                  onChange={(event) => setConfirmPassword(event.target.value)}
                  required
                  type={showConfirmPassword ? 'text' : 'password'}
                  value={confirmPassword}
                />
                <button
                  aria-label={
                    showConfirmPassword
                      ? 'Hide confirm password'
                      : 'Show confirm password'
                  }
                  className="password-toggle"
                  onClick={() =>
                    setShowConfirmPassword((visible) => !visible)
                  }
                  type="button"
                >
                  {showConfirmPassword ? (
                    <EyeOff size={18} />
                  ) : (
                    <Eye size={18} />
                  )}
                </button>
              </div>
            </div>

            <button
              className="btn btn-primary auth-submit w-100"
              disabled={isSubmitting || !token}
              type="submit"
            >
              {isSubmitting ? (
                <>
                  <span
                    aria-hidden="true"
                    className="spinner-border spinner-border-sm me-2"
                  />
                  Updating password...
                </>
              ) : (
                'Reset password'
              )}
            </button>
          </form>
        </div>
      </section>
    </main>
  )
}

export default ResetPassword
