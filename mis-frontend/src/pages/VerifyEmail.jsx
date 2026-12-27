import { useCallback, useEffect, useState } from 'react'
import { BriefcaseBusiness } from 'lucide-react'
import { Link, useSearchParams } from 'react-router-dom'
import { resendEmailVerification, verifyEmail } from '../api/authApi.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'

function VerifyEmail() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token') || ''
  const [email, setEmail] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [successMessage, setSuccessMessage] = useState('')
  const [isVerified, setIsVerified] = useState(false)

  const clearErrorMessage = useCallback(() => setErrorMessage(''), [])
  const clearSuccessMessage = useCallback(() => setSuccessMessage(''), [])
  useAutoDismiss(errorMessage, clearErrorMessage, 5000)
  useAutoDismiss(successMessage, clearSuccessMessage, 5000)

  useEffect(() => {
    if (!token) {
      return
    }
    let cancelled = false
    verifyEmail(token)
      .then((result) => {
        if (!cancelled) {
          setSuccessMessage(result.message)
          if (result.message?.includes('verified successfully')) {
            setIsVerified(true)
          }
        }
      })
      .catch((error) => {
        if (!cancelled) {
          setErrorMessage(
            error.response?.data?.message ||
              'This verification link is invalid or expired.',
          )
        }
      })
    return () => {
      cancelled = true
    }
  }, [token])

  async function handleResend(event) {
    event.preventDefault()
    setErrorMessage('')
    setSuccessMessage('')
    setIsSubmitting(true)
    try {
      const result = await resendEmailVerification(email.trim())
      setSuccessMessage(result.message)
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message ||
          'Could not request another verification link.',
      )
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-layout" aria-labelledby="verify-heading">
        <aside className="auth-intro">
          <div className="brand-mark">
            <span className="brand-icon" aria-hidden="true">
              <BriefcaseBusiness size={22} />
            </span>
            <span>MIS and Invoicing System</span>
          </div>
          <div className="intro-copy">
            <p className="eyebrow">Account verification</p>
            <h1>Verify your email address.</h1>
            <p>Complete verification before signing in to the MIS and Invoicing System.</p>
          </div>
          <p className="auth-footer">Verification links expire and can be used once.</p>
        </aside>

        <div className="auth-form-panel">
          <div className="auth-form">
            <header className="auth-form-heading">
              <h2 id="verify-heading">Email verification</h2>
              <p>
                {token
                  ? 'Checking the verification link.'
                  : 'Request another verification link for an unverified account.'}
              </p>
            </header>

            {errorMessage && (
              <div className="alert alert-danger" role="alert">
                {errorMessage}
              </div>
            )}
            {successMessage && (
              <div className="alert alert-success" role="status">
                {successMessage}
              </div>
            )}

            {isVerified && (
              <p className="auth-alternate">
                <Link to="/login">Continue to sign in</Link>
              </p>
            )}

            {!token && (
              <form onSubmit={handleResend}>
                <div className="mb-3">
                  <label className="form-label" htmlFor="verificationEmail">
                    Email address
                  </label>
                  <input
                    autoComplete="email"
                    className="form-control"
                    id="verificationEmail"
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
                  {isSubmitting ? 'Requesting...' : 'Request verification link'}
                </button>
              </form>
            )}
          </div>
        </div>
      </section>
    </main>
  )
}

export default VerifyEmail
