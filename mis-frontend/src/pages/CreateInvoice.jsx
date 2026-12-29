import { useCallback, useEffect, useMemo, useState } from 'react'
import { ArrowLeft, Building2, LogOut, Receipt, UserCircle2 } from 'lucide-react'
import { useNavigate, useParams } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import { createInvoice, getInvoiceEstimateDetails } from '../api/authApi.js'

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

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function CreateInvoice() {
  const { estimatedId } = useParams()
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [details, setDetails] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  const [paymentMode, setPaymentMode] = useState('NEW')
  const [selectedPaymentId, setSelectedPaymentId] = useState('')
  const [amountPaidInput, setAmountPaidInput] = useState('')
  const [emailId, setEmailId] = useState('')

  const clearError = useCallback(() => setError(''), [])
  useAutoDismiss(error, clearError, 5000)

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
        if (cancelled) return
        setDetails(data)
        const uninvoicedPayments = (data.payments || []).filter((p) => !p.invoiced)
        if (uninvoicedPayments.length > 0 && Number(data.currentBalance) <= 0) {
          setPaymentMode('EXISTING')
          setSelectedPaymentId(String(uninvoicedPayments[uninvoicedPayments.length - 1].paymentId))
        } else {
          setPaymentMode('NEW')
          setAmountPaidInput('')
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

  const uninvoicedPayments = useMemo(
    () => (details?.payments || []).filter((payment) => !payment.invoiced),
    [details],
  )

  const calculatedBalance = useMemo(() => {
    if (!details) return 0
    const payable = Number(details.amountPayable) || 0
    if (paymentMode === 'EXISTING') {
      const match = uninvoicedPayments.find(
        (payment) => String(payment.paymentId) === String(selectedPaymentId),
      )
      return match ? Number(match.balanceAfter) : Number(details.currentBalance)
    }
    const alreadyPaid = Number(details.totalAmountPaid) || 0
    const newPayment = Number(amountPaidInput)
    if (!Number.isFinite(newPayment) || newPayment <= 0) {
      return Math.max(0, Math.round((payable - alreadyPaid) * 100) / 100)
    }
    return Math.max(0, Math.round((payable - alreadyPaid - newPayment) * 100) / 100)
  }, [amountPaidInput, details, paymentMode, selectedPaymentId, uninvoicedPayments])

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

    if (paymentMode === 'EXISTING') {
      if (!selectedPaymentId) {
        nextErrors.paymentId = 'Please select an uninvoiced payment.'
      }
    } else {
      const parsedAmount = Number(amountPaidInput)
      const remaining = Number(details?.currentBalance) || 0
      if (remaining <= 0) {
        nextErrors.amountPaid =
          'This estimate is already fully paid. Select an uninvoiced payment if available.'
      } else if (!amountPaidInput || !Number.isFinite(parsedAmount) || parsedAmount <= 0) {
        nextErrors.amountPaid = 'Please enter a valid payment amount greater than zero.'
      } else if (parsedAmount > remaining) {
        nextErrors.amountPaid = `Payment amount cannot exceed remaining balance (${formatInr(remaining)}).`
      }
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
    setFieldErrors({})

    const { nextErrors, trimmedEmail } = validateForm()
    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors)
      setError(Object.values(nextErrors)[0])
      return
    }

    const payload =
      paymentMode === 'EXISTING'
        ? {
            estimatedId: details.estimatedId,
            paymentId: Number(selectedPaymentId),
            amountPaid: null,
            emailId: trimmedEmail,
          }
        : {
            estimatedId: details.estimatedId,
            paymentId: null,
            amountPaid: Number(amountPaidInput),
            emailId: trimmedEmail,
          }

    setSubmitting(true)
    try {
      const created = await createInvoice(payload)
      const navState =
        created.emailSent === false
          ? {
              success: `Invoice #${created.invoiceNo} generated successfully.`,
              warning: created.emailMessage,
            }
          : {
              success: created.emailMessage
                ? `Invoice #${created.invoiceNo} generated. ${created.emailMessage}`
                : `Invoice #${created.invoiceNo} generated successfully.`,
            }
      navigate('/admin/invoices', { replace: true, state: navState })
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
                  Review estimate details, record or select a valid payment, and generate the invoice PDF.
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

              <section className="dashboard-section">
                <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
                  <h2 className="mb-0">Invoice Details</h2>
                  <span className="text-secondary small">
                    Chain GSTN: <strong>{details.gstnNo}</strong>
                  </span>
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
                      value={`#${details.chainId} — ${details.companyName}`}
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
                      Amount Payable (Rs.)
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
                      Amount Paid (Rs.)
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
                      Balance (Rs.)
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
                    <h3 className="fs-6 fw-bold mb-2">Payment Details</h3>
                    <div className="d-flex flex-wrap gap-3 mb-2">
                      <div className="form-check">
                        <input
                          checked={paymentMode === 'NEW'}
                          className="form-check-input"
                          disabled={Number(details.currentBalance) <= 0}
                          id="paymentModeNew"
                          name="paymentMode"
                          onChange={() => {
                            setPaymentMode('NEW')
                            setFieldErrors({})
                          }}
                          type="radio"
                        />
                        <label className="form-check-label" htmlFor="paymentModeNew">
                          Record new partial / full payment
                        </label>
                      </div>
                      <div className="form-check">
                        <input
                          checked={paymentMode === 'EXISTING'}
                          className="form-check-input"
                          disabled={uninvoicedPayments.length === 0}
                          id="paymentModeExisting"
                          name="paymentMode"
                          onChange={() => {
                            setPaymentMode('EXISTING')
                            if (uninvoicedPayments.length > 0 && !selectedPaymentId) {
                              setSelectedPaymentId(String(uninvoicedPayments[0].paymentId))
                            }
                            setFieldErrors({})
                          }}
                          type="radio"
                        />
                        <label className="form-check-label" htmlFor="paymentModeExisting">
                          Use existing uninvoiced payment ({uninvoicedPayments.length})
                        </label>
                      </div>
                    </div>
                  </div>

                  {paymentMode === 'NEW' ? (
                    <div className="col-md-6">
                      <label className="form-label" htmlFor="paymentAmountInput">
                        New Payment Received (Rs.) <span className="text-danger">*</span>
                      </label>
                      <input
                        className={`form-control${fieldErrors.amountPaid ? ' is-invalid' : ''}`}
                        disabled={Number(details.currentBalance) <= 0}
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
                          Remaining balance before this payment:{' '}
                          <strong>{formatInr(details.currentBalance)}</strong>
                        </div>
                      )}
                    </div>
                  ) : (
                    <div className="col-md-6">
                      <label className="form-label" htmlFor="existingPaymentSelect">
                        Select Uninvoiced Payment <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.paymentId ? ' is-invalid' : ''}`}
                        id="existingPaymentSelect"
                        onChange={(event) => {
                          setSelectedPaymentId(event.target.value)
                          if (fieldErrors.paymentId) {
                            setFieldErrors((current) => ({ ...current, paymentId: '' }))
                          }
                        }}
                        value={selectedPaymentId}
                      >
                        <option value="">-- Select Payment --</option>
                        {uninvoicedPayments.map((payment) => (
                          <option key={payment.paymentId} value={String(payment.paymentId)}>
                            #{payment.paymentId} — {formatInr(payment.amountPaid)} paid (Bal:{' '}
                            {formatInr(payment.balanceAfter)}) —{' '}
                            {formatDateTime(payment.paymentDate)}
                          </option>
                        ))}
                      </select>
                      {fieldErrors.paymentId && (
                        <div className="invalid-feedback">{fieldErrors.paymentId}</div>
                      )}
                    </div>
                  )}

                  <div className="col-md-6">
                    <label className="form-label" htmlFor="invoiceEmailId">
                      Email ID <span className="text-danger">*</span>
                    </label>
                    <input
                      className={`form-control${fieldErrors.emailId ? ' is-invalid' : ''}`}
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
                        (paymentMode === 'NEW' && Number(details.currentBalance) <= 0) ||
                        (paymentMode === 'EXISTING' && uninvoicedPayments.length === 0)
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
                          <th>Invoice Status</th>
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
                              <span
                                className={`status-badge ${payment.invoiced ? 'active' : 'inactive'}`}
                              >
                                {payment.invoiced ? 'INVOICED' : 'PENDING'}
                              </span>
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
