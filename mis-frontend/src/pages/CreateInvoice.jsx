import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  ArrowLeft,
  Building2,
  CheckCircle2,
  Download,
  Eye,
  LogOut,
  Receipt,
  UserCircle2,
} from 'lucide-react'
import { useNavigate, useParams } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  createInvoice,
  downloadInvoicePdf,
  getInvoiceEstimateDetails,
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

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return date.toLocaleString('en-IN')
}

function extractApiError(err, fallback) {
  return err?.response?.data?.message || fallback
}

function triggerBlobDownload(blob, filename) {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

function openBlobPreview(blob) {
  const url = URL.createObjectURL(blob)
  window.open(url, '_blank', 'noopener,noreferrer')
  window.setTimeout(() => URL.revokeObjectURL(url), 60000)
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function CreateInvoice() {
  const { estimatedId } = useParams()
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [details, setDetails] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [warning, setWarning] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  const [amountPaidInput, setAmountPaidInput] = useState('')
  const [emailId, setEmailId] = useState('')
  const [createdInvoice, setCreatedInvoice] = useState(null)
  const [pdfBusy, setPdfBusy] = useState(false)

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
    getInvoiceEstimateDetails(estimatedId)
      .then((data) => {
        if (!cancelled) {
          setDetails(data)
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load estimate details for invoicing.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [estimatedId, handleAuthFailure])

  const calculatedBalance = useMemo(() => {
    if (!details) return 0
    const payable = Number(details.amountPayable) || 0
    const alreadyPaid = Number(details.totalAmountPaid) || 0
    const newPayment = Number(amountPaidInput)
    if (!Number.isFinite(newPayment) || newPayment <= 0) {
      return Math.max(0, Math.round((payable - alreadyPaid) * 100) / 100)
    }
    return Math.max(0, Math.round((payable - alreadyPaid - newPayment) * 100) / 100)
  }, [amountPaidInput, details])

  const displayedAmountPaid = useMemo(() => {
    if (!details) return 0
    const payable = Number(details.amountPayable) || 0
    return Math.max(0, Math.round((payable - calculatedBalance) * 100) / 100)
  }, [calculatedBalance, details])

  function validateForm() {
    const nextErrors = {}
    const trimmedEmail = emailId.trim()

    if (!details?.estimateActive) {
      nextErrors.general = 'Cannot generate an invoice for an inactive estimate.'
    }

    const parsedAmount = Number(amountPaidInput)
    const remaining = Number(details?.currentBalance) || 0
    if (remaining <= 0) {
      nextErrors.amountPaid = 'This estimate is already fully paid.'
    } else if (!amountPaidInput || !Number.isFinite(parsedAmount) || parsedAmount <= 0) {
      nextErrors.amountPaid = 'Please enter a valid payment amount greater than zero.'
    } else if (parsedAmount > remaining) {
      nextErrors.amountPaid = `Payment amount cannot exceed remaining balance (${formatInr(remaining)}).`
    }

    if (!trimmedEmail) {
      nextErrors.emailId = 'Email ID is required.'
    } else if (!EMAIL_REGEX.test(trimmedEmail)) {
      nextErrors.emailId = 'Please enter a valid email address.'
    } else if (trimmedEmail.length > 255) {
      nextErrors.emailId = 'Email ID must not exceed 255 characters.'
    }

    return { nextErrors, trimmedEmail }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (submitting || !details) return
    setError('')
    setSuccess('')
    setWarning('')
    setFieldErrors({})

    const { nextErrors, trimmedEmail } = validateForm()
    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors)
      setError(Object.values(nextErrors)[0])
      return
    }

    const payload = {
      estimatedId: details.estimatedId,
      amountPaid: Number(amountPaidInput),
      emailId: trimmedEmail,
    }

    setSubmitting(true)
    try {
      const created = await createInvoice(payload)
      setCreatedInvoice(created)
      setAmountPaidInput('')
      if (created.emailSent === false) {
        setSuccess(`Invoice #${created.invoiceNo} generated successfully.`)
        setWarning(created.emailMessage)
      } else {
        setSuccess(
          created.emailMessage
            ? `Invoice #${created.invoiceNo} generated. ${created.emailMessage}`
            : `Invoice #${created.invoiceNo} generated successfully.`,
        )
      }
      const refreshed = await getInvoiceEstimateDetails(estimatedId)
      setDetails(refreshed)
    } catch (saveError) {
      if (!handleAuthFailure(saveError)) {
        const responseData = saveError.response?.data
        if (responseData?.fieldErrors && Object.keys(responseData.fieldErrors).length > 0) {
          setFieldErrors(responseData.fieldErrors)
        }
        setError(extractApiError(saveError, 'Could not generate invoice.'))
      }
    } finally {
      setSubmitting(false)
    }
  }

  async function handlePreviewPdf(invoice) {
    setError('')
    setPdfBusy(true)
    try {
      const blob = await downloadInvoicePdf(invoice.id, true)
      openBlobPreview(blob)
    } catch (pdfError) {
      if (!handleAuthFailure(pdfError)) {
        setError(extractApiError(pdfError, 'Could not preview invoice PDF.'))
      }
    } finally {
      setPdfBusy(false)
    }
  }

  async function handleDownloadPdf(invoice) {
    setError('')
    setPdfBusy(true)
    try {
      const blob = await downloadInvoicePdf(invoice.id, false)
      triggerBlobDownload(blob, `invoice-${invoice.invoiceNo}.pdf`)
    } catch (pdfError) {
      if (!handleAuthFailure(pdfError)) {
        setError(extractApiError(pdfError, 'Could not download invoice PDF.'))
      }
    } finally {
      setPdfBusy(false)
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
                <h1>Create Invoice</h1>
                <p className="text-secondary mb-0">
                  Enter the newly received payment amount and recipient email to generate the invoice PDF.
                </p>
              </div>
              <button
                className="btn btn-outline-secondary"
                onClick={() => navigate('/admin/estimates')}
                type="button"
              >
                <ArrowLeft size={16} className="me-2" />Back to Estimates
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}
          {warning && <div className="alert alert-warning" role="status">{warning}</div>}

          {createdInvoice && (
            <section className="dashboard-section border-success" aria-label="Generated invoice actions">
              <div className="d-flex flex-wrap align-items-center justify-content-between gap-3">
                <div className="d-flex align-items-center gap-2">
                  <CheckCircle2 className="text-success" size={22} aria-hidden="true" />
                  <div>
                    <h2 className="mb-0">Invoice #{createdInvoice.invoiceNo} Generated</h2>
                    <p className="text-secondary small mb-0">
                      Amount Paid (Cumulative): <strong>{formatInr(createdInvoice.amountPaid)}</strong>{' '}
                      | Remaining Balance: <strong>{formatInr(createdInvoice.balance)}</strong>
                    </p>
                  </div>
                </div>
                <div className="d-flex flex-wrap gap-2">
                  <button
                    className="btn btn-outline-secondary"
                    disabled={pdfBusy}
                    onClick={() => handlePreviewPdf(createdInvoice)}
                    type="button"
                  >
                    <Eye size={16} className="me-1" />Preview PDF
                  </button>
                  <button
                    className="btn btn-outline-primary"
                    disabled={pdfBusy}
                    onClick={() => handleDownloadPdf(createdInvoice)}
                    type="button"
                  >
                    <Download size={16} className="me-1" />Download PDF
                  </button>
                  <button
                    className="btn btn-primary"
                    onClick={() => navigate('/admin/invoices')}
                    type="button"
                  >
                    <Receipt size={16} className="me-1" />Go to Manage Invoices
                  </button>
                </div>
              </div>
            </section>
          )}

          {loading ? (
            <section className="dashboard-section">
              <div className="text-secondary py-3">Loading estimate details...</div>
            </section>
          ) : !details ? (
            <section className="dashboard-section">
              <div className="text-secondary py-3">Estimate details could not be loaded.</div>
            </section>
          ) : (
            <>
              {!details.estimateActive && (
                <div className="alert alert-warning" role="alert">
                  This estimate is inactive. Activate it in Manage Estimate before generating an invoice.
                </div>
              )}
              {details.estimateActive && Number(details.currentBalance) <= 0 && !createdInvoice && (
                <div className="alert alert-info" role="status">
                  This estimate is already fully paid. No additional payments can be recorded.
                </div>
              )}

              <section className="dashboard-section">
                <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
                  <h2 className="mb-0">Invoice Details</h2>
                  <div className="text-secondary small">
                    Group: <strong>{details.groupName}</strong> | Brand:{' '}
                    <strong>{details.brandName}</strong> | Zone:{' '}
                    <strong>{details.zoneName}</strong>
                  </div>
                </div>

                <form className="row g-3" noValidate onSubmit={handleSubmit}>
                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invoiceNoPreview">
                      Invoice No
                    </label>
                    <input
                      className="form-control bg-light fw-semibold"
                      id="invoiceNoPreview"
                      readOnly
                      value={`#${details.nextInvoiceNo}`}
                    />
                  </div>

                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invEstimateId">
                      Estimate ID
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invEstimateId"
                      readOnly
                      value={`#${details.estimatedId}`}
                    />
                  </div>

                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invChainId">
                      Chain ID
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invChainId"
                      readOnly
                      value={`#${details.chainId}`}
                    />
                  </div>

                  <div className="col-md-6">
                    <label className="form-label" htmlFor="invCompanyName">
                      Company Name
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invCompanyName"
                      readOnly
                      value={details.companyName}
                    />
                  </div>

                  <div className="col-md-6">
                    <label className="form-label" htmlFor="invGstin">
                      Chain GSTIN
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invGstin"
                      readOnly
                      value={details.gstin}
                    />
                  </div>

                  <div className="col-md-6">
                    <label className="form-label" htmlFor="invService">
                      Service Provided
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invService"
                      readOnly
                      value={details.serviceDetails}
                    />
                  </div>

                  <div className="col-md-3">
                    <label className="form-label" htmlFor="invQty">
                      Quantity
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invQty"
                      readOnly
                      value={details.qty}
                    />
                  </div>

                  <div className="col-md-3">
                    <label className="form-label" htmlFor="invCostPerQty">
                      Cost per Quantity
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invCostPerQty"
                      readOnly
                      value={formatInr(details.costPerQty)}
                    />
                  </div>

                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invPayable">
                      Amount Payable
                    </label>
                    <input
                      className="form-control bg-light fw-semibold"
                      id="invPayable"
                      readOnly
                      value={formatInr(details.amountPayable)}
                    />
                  </div>

                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invAmountPaidCalculated">
                      Amount Paid (Cumulative)
                    </label>
                    <input
                      className="form-control bg-light fw-semibold text-success"
                      id="invAmountPaidCalculated"
                      readOnly
                      value={formatInr(displayedAmountPaid)}
                    />
                    <div className="form-text">Calculated as Amount Payable − Balance.</div>
                  </div>

                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invBalance">
                      Balance
                    </label>
                    <input
                      className="form-control bg-light fw-semibold"
                      id="invBalance"
                      readOnly
                      value={formatInr(calculatedBalance)}
                    />
                  </div>

                  <div className="col-md-4">
                    <label className="form-label" htmlFor="invDeliveryDate">
                      Delivery Date
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invDeliveryDate"
                      readOnly
                      value={details.deliveryDate}
                    />
                  </div>

                  <div className="col-md-8">
                    <label className="form-label" htmlFor="invDeliveryDetails">
                      Other Delivery Details
                    </label>
                    <input
                      className="form-control bg-light"
                      id="invDeliveryDetails"
                      readOnly
                      value={details.deliveryDetails || 'Not specified'}
                    />
                  </div>

                  <div className="col-12">
                    <hr className="my-2" />
                    <h3 className="fs-6 fw-bold mb-0">Record New Partial / Full Payment</h3>
                  </div>

                  <div className="col-md-6">
                    <label className="form-label" htmlFor="paymentAmountInput">
                      New Payment Amount (Rs.) <span className="text-danger">*</span>
                    </label>
                    <input
                      className={`form-control${fieldErrors.amountPaid ? ' is-invalid' : ''}`}
                      disabled={!details.estimateActive || Number(details.currentBalance) <= 0}
                      id="paymentAmountInput"
                      max={details.currentBalance}
                      min="0.01"
                      onChange={(event) => {
                        setAmountPaidInput(event.target.value)
                        if (fieldErrors.amountPaid) {
                          setFieldErrors((current) => ({ ...current, amountPaid: '' }))
                        }
                      }}
                      placeholder={`Up to ${formatInr(details.currentBalance)}`}
                      step="0.01"
                      type="number"
                      value={amountPaidInput}
                    />
                    {fieldErrors.amountPaid ? (
                      <div className="invalid-feedback">{fieldErrors.amountPaid}</div>
                    ) : (
                      <div className="form-text">
                        Already paid: <strong>{formatInr(details.totalAmountPaid)}</strong> |
                        Remaining balance: <strong>{formatInr(details.currentBalance)}</strong>
                      </div>
                    )}
                  </div>

                  <div className="col-md-6">
                    <label className="form-label" htmlFor="invoiceEmailId">
                      Email ID <span className="text-danger">*</span>
                    </label>
                    <input
                      className={`form-control${fieldErrors.emailId ? ' is-invalid' : ''}`}
                      disabled={!details.estimateActive || Number(details.currentBalance) <= 0}
                      id="invoiceEmailId"
                      maxLength={255}
                      onChange={(event) => {
                        setEmailId(event.target.value)
                        if (fieldErrors.emailId) {
                          setFieldErrors((current) => ({ ...current, emailId: '' }))
                        }
                      }}
                      placeholder="recipient@company.com"
                      type="email"
                      value={emailId}
                    />
                    {fieldErrors.emailId ? (
                      <div className="invalid-feedback">{fieldErrors.emailId}</div>
                    ) : (
                      <div className="form-text">
                        The generated invoice PDF will be sent to this email address.
                      </div>
                    )}
                  </div>

                  <div className="col-12 d-flex gap-2">
                    <button
                      className="btn btn-primary"
                      disabled={
                        submitting ||
                        !details.estimateActive ||
                        Number(details.currentBalance) <= 0
                      }
                      type="submit"
                    >
                      <Receipt size={16} className="me-2" />
                      {submitting ? 'Generating...' : 'Generate Invoice'}
                    </button>
                    <button
                      className="btn btn-outline-secondary"
                      disabled={submitting}
                      onClick={() => navigate('/admin/estimates')}
                      type="button"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              </section>

              <section className="dashboard-section">
                <h2>Payment History</h2>
                {details.payments.length === 0 ? (
                  <p className="text-secondary mb-0">
                    No payments recorded yet for this estimate.
                  </p>
                ) : (
                  <div className="table-responsive">
                    <table className="table align-middle mb-0">
                      <thead>
                        <tr>
                          <th>Payment ID</th>
                          <th>Payment Date</th>
                          <th>Amount Paid</th>
                          <th>Balance After</th>
                          <th>Linked Invoice</th>
                        </tr>
                      </thead>
                      <tbody>
                        {details.payments.map((payment) => (
                          <tr key={payment.paymentId}>
                            <td>#{payment.paymentId}</td>
                            <td>{formatDateTime(payment.paymentDate)}</td>
                            <td>{formatInr(payment.amountPaid)}</td>
                            <td>{formatInr(payment.balanceAfter)}</td>
                            <td>
                              {payment.invoiced ? (
                                <span className="status-badge active">
                                  INVOICE #{payment.invoiceNo}
                                </span>
                              ) : (
                                <span className="status-badge inactive">NO INVOICE</span>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>
            </>
          )}
        </div>
      </div>
    </main>
  )
}

export default CreateInvoice
