import { useCallback, useState } from 'react'
import { BriefcaseBusiness, Eye, EyeOff } from 'lucide-react'
import { Link } from 'react-router-dom'
import { registerUser } from '../api/authApi.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'

const initialFields = {
  fullName: '',
  email: '',
  password: '',
  confirmPassword: '',
}

const passwordPattern =
  /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9\s])\S{8,72}$/

function Register() {
  const [fields, setFields] = useState(initialFields)
  const [fieldErrors, setFieldErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)

  const clearFormError = useCallback(() => setFormError(''), [])
  const clearSuccessMessage = useCallback(() => setSuccessMessage(''), [])
  useAutoDismiss(formError, clearFormError, 5000)
  useAutoDismiss(successMessage, clearSuccessMessage, 5000)

  function handleChange(event) {
    const { name, value } = event.target
    setFields((currentFields) => ({ ...currentFields, [name]: value }))
    setFieldErrors((currentErrors) => ({ ...currentErrors, [name]: '' }))
    setFormError('')
    setSuccessMessage('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setFieldErrors({})
    setFormError('')
    setSuccessMessage('')

    if (!passwordPattern.test(fields.password)) {
      setFieldErrors({
        password:
          'Use 8-72 characters with uppercase, lowercase, a number, and a symbol.',
      })
      return
    }

    if (new TextEncoder().encode(fields.password).length > 72) {
      setFieldErrors({
        password: 'Password is too long when encoded. Use a shorter password.',
      })
      return
    }

    if (fields.password !== fields.confirmPassword) {
      setFieldErrors({ confirmPassword: 'Passwords do not match.' })
      return
    }

    setIsSubmitting(true)
    try {
      const result = await registerUser({
        fullName: fields.fullName.trim(),
        email: fields.email.trim(),
        password: fields.password,
        confirmPassword: fields.confirmPassword,
      })
      setSuccessMessage(result.message)
      setFields(initialFields)
    } catch (error) {
      const response = error.response?.data
      setFormError(
        response?.message ||
          'Could not connect to the registration service. Please try again.',
      )
      setFieldErrors(response?.fieldErrors || {})
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-layout" aria-labelledby="register-heading">
        <aside className="auth-intro">
          <div className="brand-mark">
            <span className="brand-icon" aria-hidden="true">
              <BriefcaseBusiness size={22} />
            </span>
            <span>MIS and Invoicing System</span>
          </div>
          <div className="intro-copy">
            <p className="eyebrow">Management information system</p>
            <h1>One workspace for your business operations.</h1>
            <p>
              Create your account to get started with the MIS and Invoicing System.
            </p>
          </div>
          <p className="auth-footer">Secure access for your organization.</p>
        </aside>

        <div className="auth-form-panel">
          <form className="auth-form" onSubmit={handleSubmit} noValidate>
            <header className="auth-form-heading">
              <h2 id="register-heading">Create your account</h2>
              <p>Enter your details to register as a Sales Person.</p>
            </header>

            {formError && (
              <div className="alert alert-danger" role="alert">
                {formError}
              </div>
            )}
            {successMessage && (
              <div className="alert alert-success" role="status">
                {successMessage} Check your email for the verification link before{' '}
                <Link to="/login">signing in</Link>.
              </div>
            )}

            <div className="mb-3">
              <label className="form-label" htmlFor="fullName">
                Full name
              </label>
              <input
                autoComplete="name"
                className={`form-control${fieldErrors.fullName ? ' is-invalid' : ''}`}
                id="fullName"
                maxLength={100}
                name="fullName"
                onChange={handleChange}
                required
                value={fields.fullName}
              />
              {fieldErrors.fullName && (
                <div className="invalid-feedback">{fieldErrors.fullName}</div>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="email">
                Email address
              </label>
              <input
                autoComplete="email"
                className={`form-control${fieldErrors.email ? ' is-invalid' : ''}`}
                id="email"
                maxLength={100}
                name="email"
                onChange={handleChange}
                required
                type="email"
                value={fields.email}
              />
              {fieldErrors.email && (
                <div className="invalid-feedback">{fieldErrors.email}</div>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="password">
                Password
              </label>
              <div className="password-input-wrap">
                <input
                  autoComplete="new-password"
                  className={`form-control${fieldErrors.password ? ' is-invalid' : ''}`}
                  id="password"
                  maxLength={72}
                  name="password"
                  onChange={handleChange}
                  required
                  type={showPassword ? 'text' : 'password'}
                  value={fields.password}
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
              {fieldErrors.password ? (
                <div className="text-danger small mt-1">{fieldErrors.password}</div>
              ) : (
                <p className="password-hint">
                  8-72 characters, including uppercase, lowercase, a number, and
                  a symbol.
                </p>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="confirmPassword">
                Confirm password
              </label>
              <div className="password-input-wrap">
                <input
                  autoComplete="new-password"
                  className={`form-control${fieldErrors.confirmPassword ? ' is-invalid' : ''}`}
                  id="confirmPassword"
                  maxLength={72}
                  name="confirmPassword"
                  onChange={handleChange}
                  required
                  type={showConfirmPassword ? 'text' : 'password'}
                  value={fields.confirmPassword}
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
              {fieldErrors.confirmPassword && (
                <div className="text-danger small mt-1">
                  {fieldErrors.confirmPassword}
                </div>
              )}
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
                  Creating account...
                </>
              ) : (
                'Create account'
              )}
            </button>

            <p className="auth-alternate">
              Already registered? <Link to="/login">Log in</Link>
            </p>
          </form>
        </div>
      </section>
    </main>
  )
}

export default Register
