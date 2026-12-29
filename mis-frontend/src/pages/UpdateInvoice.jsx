import { useCallback, useEffect, useState } from 'react'
import { ArrowLeft, Building2, Download, Eye, LogOut, Mail, Save, UserCircle2 } from 'lucide-react'
import { useNavigate, useParams } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  downloadInvoicePdf,
  getInvoiceById,
  resendInvoiceEmail,
  updateInvoiceEmail,
} from '../api/authApi.js'

const INR_FORMATTER = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
})

function formatInr(amount) {
  const numeric = Number(amount)
  if (!Number.isFinite(numeric)) return '₹0.00'
  return INR_FORMATTER.format(numeric)
}

function extractApiError(err, fallback) {
  return err?.response?.data?.message || fallback
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function UpdateInvoice() {
  const { id } = useParams()
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [invoice, setInvoice] = useState(null)
  const [emailId, setEmailId] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [sendingEmail, setSendingEmail] = useState(false)
  const [downloading, setDownloading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [warning, setWarning] = useState('')
  const [fieldError, setFieldError] = useState('')

  const clearError = useCallback(() => setError(''), [])
  const clearSuccess = useCallback(() => setSuccess(''), [])
  const clearWarning = useCallback(() => setWarning(''), [])
  useAutoDismiss(error, clearError, 5000)
  useAutoDismiss(success, clearSuccess, 5000)
  useAutoDismiss(warning, clearWarning, 5000)

  const handleAuthFailure = useCallback(
    (apiError) => {
      const status = apiError?.response?.status
      if (status === 401) {
        signOut()
        navigate('/login', { replace: true })
        return true
      }
      if (status === 403) {
        navigate('/unauthorized', { replace: true })
        return true
      }
      return false
    },
    [navigate, signOut],
  )

  useEffect(() => {
    let cancelled = false
    getInvoiceById(id)
      .then((data) => {
        if (!cancelled) {
          setInvoice(data)
          setEmailId(data.emailId || '')
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load invoice details.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [handleAuthFailure, id])

  async function handleSubmit(event) {
    event.preventDefault()
    if (saving || !invoice) return
    setError('')
    setSuccess('')
    setWarning('')
    setFieldError('')

    const trimmedEmail = emailId.trim()
    if (!trimmedEmail) {
      setFieldError('Email ID is required.')
      setError('Email ID is required.')
      return
    }
    if (!EMAIL_REGEX.test(trimmedEmail)) {
      setFieldError('Please enter a valid email address.')
      setError('Please enter a valid email address.')
      return
    }

    setSaving(true)
    try {
      const updated = await updateInvoiceEmail(invoice.id, trimmedEmail)
      setInvoice(updated)
      setEmailId(updated.emailId)
      setSuccess('Invoice email updated successfully.')
    } catch (updateError) {
      if (!handleAuthFailure(updateError)) {
        const message = extractApiError(updateError, 'Could not update invoice email.')
        if (updateError?.response?.data?.fieldErrors?.emailId) {
          setFieldError(updateError.response.data.fieldErrors.emailId)
        }
        setError(message)
      }
    } finally {
      setSaving(false)
    }
  }

  async function handlePreviewPdf() {
    if (!invoice) return
    setError('')
    setDownloading(true)
    try {
      const blob = await downloadInvoicePdf(invoice.id, true)
      const url = URL.createObjectURL(blob)
      window.open(url, '_blank', 'noopener,noreferrer')
      window.setTimeout(() => URL.revokeObjectURL(url), 60000)
    } catch (pdfError) {
      if (!handleAuthFailure(pdfError)) {
        setError(extractApiError(pdfError, 'Could not preview invoice PDF.'))
      }
    } finally {
      setDownloading(false)
    }
  }

  async function handleDownloadPdf() {
    if (!invoice) return
    setError('')
    setDownloading(true)
    try {
      const blob = await downloadInvoicePdf(invoice.id, false)
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `invoice-${invoice.invoiceNo}.pdf`
      document.body.appendChild(link)
      link.click()
      link.remove()
      URL.revokeObjectURL(url)
    } catch (pdfError) {
      if (!handleAuthFailure(pdfError)) {
        setError(extractApiError(pdfError, 'Could not download invoice PDF.'))
      }
    } finally {
      setDownloading(false)
    }
  }

  async function handleResendEmail() {
    if (!invoice) return
    setError('')
    setSuccess('')
    setWarning('')
    setSendingEmail(true)
    try {
      const result = await resendInvoiceEmail(invoice.id)
      if (result.emailSent) {
        setSuccess(result.emailMessage || `Invoice email sent to ${result.emailId}.`)
      } else {
        setWarning(result.emailMessage || 'Email delivery could not be completed.')
      }
    } catch (emailError) {
      if (!handleAuthFailure(emailError)) {
        setError(extractApiError(emailError, 'Could not send invoice email.'))
      }
    } finally {
      setSendingEmail(false)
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
            <p className="eyebrow">Administration</p>
            <div className="d-flex flex-wrap align-items-end justify-content-between gap-3">
              <div>
                <h1>Update Invoice</h1>
                <p className="text-secondary mb-0">
                  Only Email ID can be edited. To change other invoice details, update the associated estimate and regenerate the invoice.
                </p>
              </div>
              <button
                className="btn btn-outline-secondary"
                onClick={() => navigate('/admin/invoices')}
                type="button"
              >
                <ArrowLeft size={16} className="me-2" />Back to Invoices
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}
          {warning && <div className="alert alert-warning" role="status">{warning}</div>}

          <section className="dashboard-section">
            {loading ? (
              <div className="text-secondary py-3">Loading invoice...</div>
            ) : !invoice ? (
              <div className="text-secondary py-3">Invoice was not found.</div>
            ) : (
              <form className="row g-3" noValidate onSubmit={handleSubmit}>
                <div className="col-md-4">
                  <label className="form-label" htmlFor="updInvoiceNo">Invoice No</label>
                  <input
                    className="form-control bg-light fw-semibold"
                    id="updInvoiceNo"
                    readOnly
                    value={`#${invoice.invoiceNo}`}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updEstimateId">Estimate ID</label>
                  <input
                    className="form-control bg-light"
                    id="updEstimateId"
                    readOnly
                    value={`#${invoice.estimatedId}`}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updChainId">Chain ID</label>
                  <input
                    className="form-control bg-light"
                    id="updChainId"
                    readOnly
                    value={`#${invoice.chainId} — ${invoice.companyName}`}
                  />
                </div>

                <div className="col-md-6">
                  <label className="form-label" htmlFor="updService">Service Details</label>
                  <input
                    className="form-control bg-light"
                    id="updService"
                    readOnly
                    value={invoice.serviceDetails}
                  />
                </div>

                <div className="col-md-3">
                  <label className="form-label" htmlFor="updQty">Total Qty</label>
                  <input
                    className="form-control bg-light"
                    id="updQty"
                    readOnly
                    value={invoice.qty}
                  />
                </div>

                <div className="col-md-3">
                  <label className="form-label" htmlFor="updCostPerQty">Price Per Qty</label>
                  <input
                    className="form-control bg-light"
                    id="updCostPerQty"
                    readOnly
                    value={formatInr(invoice.costPerQty)}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updPayable">Amount Payable (Rs.)</label>
                  <input
                    className="form-control bg-light"
                    id="updPayable"
                    readOnly
                    value={formatInr(invoice.amountPayable)}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updPaid">Amount Paid (Rs.)</label>
                  <input
                    className="form-control bg-light"
                    id="updPaid"
                    readOnly
                    value={formatInr(invoice.amountPaid)}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updBalance">Balance (Rs.)</label>
                  <input
                    className="form-control bg-light"
                    id="updBalance"
                    readOnly
                    value={formatInr(invoice.balance)}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updGstin">GSTIN</label>
                  <input
                    className="form-control bg-light"
                    id="updGstin"
                    readOnly
                    value={invoice.gstin}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updServiceDate">Delivery Date</label>
                  <input
                    className="form-control bg-light"
                    id="updServiceDate"
                    readOnly
                    value={invoice.dateOfService}
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label" htmlFor="updDeliveryDetails">Delivery Details</label>
                  <input
                    className="form-control bg-light"
                    id="updDeliveryDetails"
                    readOnly
                    value={invoice.deliveryDetails || 'Not specified'}
                  />
                </div>

                <div className="col-md-6">
                  <label className="form-label" htmlFor="updEmailId">
                    Email ID <span className="text-danger">*</span>
                  </label>
                  <input
                    autoFocus
                    className={`form-control${fieldError ? ' is-invalid' : ''}`}
                    id="updEmailId"
                    maxLength={255}
                    onChange={(event) => {
                      setEmailId(event.target.value)
                      if (fieldError) setFieldError('')
                    }}
                    placeholder="recipient@company.com"
                    type="email"
                    value={emailId}
                  />
                  {fieldError && <div className="invalid-feedback">{fieldError}</div>}
                </div>

                <div className="col-12 d-flex flex-wrap gap-2">
                  <button className="btn btn-primary" disabled={saving} type="submit">
                    <Save size={16} className="me-2" />
                    {saving ? 'Updating...' : 'Update Email'}
                  </button>
                  <button
                    className="btn btn-outline-secondary"
                    disabled={downloading}
                    onClick={handlePreviewPdf}
                    type="button"
                  >
                    <Eye size={16} className="me-2" />Preview PDF
                  </button>
                  <button
                    className="btn btn-outline-secondary"
                    disabled={downloading}
                    onClick={handleDownloadPdf}
                    type="button"
                  >
                    <Download size={16} className="me-2" />
                    {downloading ? 'Downloading...' : 'Download PDF'}
                  </button>
                  <button
                    className="btn btn-outline-primary"
                    disabled={sendingEmail}
                    onClick={handleResendEmail}
                    type="button"
                  >
                    <Mail size={16} className="me-2" />
                    {sendingEmail ? 'Sending...' : 'Send Invoice Email'}
                  </button>
                </div>
              </form>
            )}
          </section>
        </div>
      </div>
    </main>
  )
}

export default UpdateInvoice
