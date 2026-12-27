import { useCallback, useState } from 'react'
import { BriefcaseBusiness } from 'lucide-react'
import { Link } from 'react-router-dom'
import { requestPasswordReset } from '../api/authApi.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'

function ForgotPassword() {
  const [email, setEmail] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [message, setMessage] = useState('')
  const [errorMessage, setErrorMessage] = useState('')

  const clearMessage = useCallback(() => setMessage(''), [])
  const clearErrorMessage = useCallback(() => setErrorMessage(''), [])
  useAutoDismiss(message, clearMessage, 5000)
  useAutoDismiss(errorMessage, clearErrorMessage, 5000)

  async function handleSubmit(event) {
    event.preventDefault()
    setMessage('')
    setErrorMessage('')
    setIsSubmitting(true)

    try {
      const result = await requestPasswordReset(email.trim())
      setMessage(result.message)
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message ||
          'Could not contact the password reset service. Please try again.',
      )
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-layout" aria-labelledby="forgot-heading">
        <aside className="auth-intro">
          <div className="brand-mark">
            <span className="brand-icon" aria-hidden="true">
              <BriefcaseBusiness size={22} />
            </span>
            <span>MIS and Invoicing System</span>
          </div>
          <div className="intro-copy">
            <p className="eyebrow">Account recovery</p>
            <h1>Get back into your account.</h1>
            <p>We will send a secure password reset link if the account exists.</p>
          </div>
          <p className="auth-footer">Reset links expire and can be used once.</p>
        </aside>

        <div className="auth-form-panel">
          <form className="auth-form" onSubmit={handleSubmit}>
            <header className="auth-form-heading">
              <h2 id="forgot-heading">Forgot password?</h2>
              <p>Enter the email address associated with your account.</p>
            </header>

            {errorMessage && (
              <div className="alert alert-danger" role="alert">
                {errorMessage}
              </div>
            )}
            {message && (
              <div className="alert alert-success" role="status">
                {message}
              </div>
            )}

            <div className="mb-3">
              <label className="form-label" htmlFor="recoveryEmail">
                Email address
              </label>
              <input
                autoComplete="email"
                className="form-control"
                id="recoveryEmail"
                maxLength={100}
                onChange={(event) => setEmail(event.target.value)}
                required
                type="email"
                value={email}
              />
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
                  Sending request...
                </>
              ) : (
                'Send reset link'
              )}
            </button>

            <p className="auth-alternate">
              Remembered your password? <Link to="/login">Return to sign in</Link>
            </p>
          </form>
        </div>
      </section>
    </main>
  )
}

export default ForgotPassword
