import { useCallback, useEffect, useState } from 'react'
import {
  Building2,
  Download,
  Eye,
  LogOut,
  Pencil,
  Receipt,
  Search,
  Trash2,
  UserCircle2,
  X,
} from 'lucide-react'
import { useLocation, useNavigate } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  deleteInvoice,
  downloadInvoicePdf,
  getInvoiceSummary,
  getInvoices,
  searchInvoices,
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

function ManageInvoices() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [invoices, setInvoices] = useState([])
  const [totalInvoices, setTotalInvoices] = useState(0)
  const [searchQuery, setSearchQuery] = useState('')
  const [appliedQuery, setAppliedQuery] = useState('')

  const [loading, setLoading] = useState(true)
  const [downloadingId, setDownloadingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(location.state?.success || '')
  const [warning, setWarning] = useState(location.state?.warning || '')

  const [invoiceToDelete, setInvoiceToDelete] = useState(null)
  const [deleting, setDeleting] = useState(false)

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

  const loadData = useCallback(
    async (query = appliedQuery) => {
      setLoading(true)
      try {
        const [invoiceData, summaryData] = await Promise.all([
          query.trim() ? searchInvoices(query.trim()) : getInvoices(),
          getInvoiceSummary(),
        ])
        setInvoices(invoiceData)
        setTotalInvoices(summaryData.totalInvoices)
      } catch (loadError) {
        if (!handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load invoices.'))
        }
      } finally {
        setLoading(false)
      }
    },
    [appliedQuery, handleAuthFailure],
  )

  useEffect(() => {
    let cancelled = false
    Promise.all([
      appliedQuery.trim() ? searchInvoices(appliedQuery.trim()) : getInvoices(),
      getInvoiceSummary(),
    ])
      .then(([invoiceData, summaryData]) => {
        if (!cancelled) {
          setInvoices(invoiceData)
          setTotalInvoices(summaryData.totalInvoices)
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load invoices.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [appliedQuery, handleAuthFailure])

  function handleSearchSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    setAppliedQuery(searchQuery.trim())
  }

  function handleClearSearch() {
    setSearchQuery('')
    setError('')
    setLoading(true)
    setAppliedQuery('')
  }

  async function handleDownloadPdf(invoice) {
    setError('')
    setDownloadingId(invoice.id)
    try {
      const blob = await downloadInvoicePdf(invoice.id, false)
      triggerBlobDownload(blob, `invoice-${invoice.invoiceNo}.pdf`)
    } catch (pdfError) {
      if (!handleAuthFailure(pdfError)) {
        setError(extractApiError(pdfError, 'Could not download invoice PDF.'))
      }
    } finally {
      setDownloadingId(null)
    }
  }

  async function handlePreviewPdf(invoice) {
    setError('')
    setDownloadingId(invoice.id)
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
      setDownloadingId(null)
    }
  }

  function requestDelete(invoice) {
    setError('')
    setSuccess('')
    setInvoiceToDelete(invoice)
  }

  function cancelDelete() {
    if (deleting) return
    setInvoiceToDelete(null)
  }

  async function confirmDelete() {
    if (!invoiceToDelete) return
    setError('')
    setSuccess('')
    setDeleting(true)
    try {
      await deleteInvoice(invoiceToDelete.id)
      const removedInvoiceNo = invoiceToDelete.invoiceNo
      setInvoiceToDelete(null)
      setSuccess(`Invoice #${removedInvoiceNo} deleted successfully.`)
      await loadData(appliedQuery)
    } catch (deleteError) {
      setInvoiceToDelete(null)
      if (!handleAuthFailure(deleteError)) {
        setError(extractApiError(deleteError, 'Could not delete the invoice.'))
      }
    } finally {
      setDeleting(false)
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
                <h1>Manage Invoices</h1>
                <p className="text-secondary mb-0">
                  View, search, download, update email, and delete generated invoices.
                </p>
              </div>
              <button
                className="btn btn-primary"
                onClick={() => navigate('/admin/estimates')}
                type="button"
              >
                <Receipt size={18} className="me-2" />Generate from Estimate
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}
          {warning && <div className="alert alert-warning" role="status">{warning}</div>}

          <div className="stat-grid stat-grid-2">
            <article className="stat-card">
              <Receipt size={22} aria-hidden="true" />
              <span>Total Invoices</span>
              <strong>{loading && totalInvoices === 0 ? '-' : totalInvoices}</strong>
            </article>
            <article className="stat-card">
              <Search size={22} aria-hidden="true" />
              <span>Matching Results</span>
              <strong>{loading ? '-' : invoices.length}</strong>
            </article>
          </div>

          <section className="dashboard-section" aria-label="Search invoices">
            <form className="row g-2 align-items-end" onSubmit={handleSearchSubmit}>
              <div className="col-md-8 col-lg-6">
                <label className="form-label" htmlFor="invoiceSearch">
                  Search Invoices
                </label>
                <div className="input-group">
                  <span className="input-group-text bg-white">
                    <Search size={16} aria-hidden="true" />
                  </span>
                  <input
                    className="form-control"
                    id="invoiceSearch"
                    onChange={(event) => setSearchQuery(event.target.value)}
                    placeholder="Invoice No., Estimate ID, Chain ID, or Company Name"
                    type="text"
                    value={searchQuery}
                  />
                  {(searchQuery || appliedQuery) && (
                    <button
                      aria-label="Clear search"
                      className="btn btn-outline-secondary"
                      onClick={handleClearSearch}
                      type="button"
                    >
                      <X size={16} />
                    </button>
                  )}
                </div>
              </div>
              <div className="col-auto">
                <button className="btn btn-primary" type="submit">
                  Search
                </button>
              </div>
            </form>
          </section>

          <section className="dashboard-section">
            <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
              <h2 className="mb-0">Invoices</h2>
              <span className="text-secondary small">
                Showing:{' '}
                <strong>{appliedQuery ? `Search "${appliedQuery}"` : 'All Invoices'}</strong> (
                {invoices.length})
              </span>
            </div>

            {loading ? (
              <div className="text-secondary py-3">Loading invoices...</div>
            ) : invoices.length === 0 ? (
              <div className="text-secondary py-3">
                {appliedQuery
                  ? 'No invoices matched your search.'
                  : 'No invoices have been generated yet. Open Manage Estimate to generate an invoice.'}
              </div>
            ) : (
              <div className="table-responsive">
                <table className="table align-middle">
                  <thead>
                    <tr>
                      <th>Sr. No.</th>
                      <th>Invoice No.</th>
                      <th>Estimate ID</th>
                      <th>Chain ID</th>
                      <th>Company Name</th>
                      <th>Service Details</th>
                      <th>Total Qty</th>
                      <th>Price Per Qty</th>
                      <th>Total</th>
                      <th>PDF</th>
                      <th>Edit</th>
                      <th>Delete</th>
                    </tr>
                  </thead>
                  <tbody>
                    {invoices.map((invoice, index) => (
                      <tr key={invoice.id}>
                        <td>{index + 1}</td>
                        <td className="fw-semibold">#{invoice.invoiceNo}</td>
                        <td>#{invoice.estimatedId}</td>
                        <td>#{invoice.chainId}</td>
                        <td>{invoice.companyName}</td>
                        <td>{invoice.serviceDetails}</td>
                        <td>{invoice.qty}</td>
                        <td className="text-nowrap">{formatInr(invoice.costPerQty)}</td>
                        <td className="text-nowrap fw-semibold">
                          {formatInr(invoice.amountPayable)}
                          {Number(invoice.balance) > 0 && (
                            <div className="small text-secondary fw-normal">
                              Bal: {formatInr(invoice.balance)}
                            </div>
                          )}
                        </td>
                        <td>
                          <div className="d-flex gap-1">
                            <button
                              className="btn btn-sm btn-outline-secondary text-nowrap"
                              disabled={downloadingId === invoice.id}
                              onClick={() => handlePreviewPdf(invoice)}
                              title="Preview PDF"
                              type="button"
                            >
                              <Eye size={14} className="me-1" />View
                            </button>
                            <button
                              className="btn btn-sm btn-outline-secondary text-nowrap"
                              disabled={downloadingId === invoice.id}
                              onClick={() => handleDownloadPdf(invoice)}
                              title="Download PDF"
                              type="button"
                            >
                              <Download size={14} className="me-1" />
                              {downloadingId === invoice.id ? '...' : 'PDF'}
                            </button>
                          </div>
                        </td>
                        <td>
                          <button
                            className="btn btn-sm btn-outline-primary text-nowrap"
                            onClick={() => navigate(`/admin/invoices/${invoice.id}/edit`)}
                            type="button"
                          >
                            <Pencil size={14} className="me-1" />Edit
                          </button>
                        </td>
                        <td>
                          <button
                            className="btn btn-sm btn-outline-danger text-nowrap"
                            onClick={() => requestDelete(invoice)}
                            type="button"
                          >
                            <Trash2 size={14} className="me-1" />Delete
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </div>
      </div>

      {invoiceToDelete && (
        <div
          aria-labelledby="delete-invoice-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="delete-invoice-title">
                  Confirm Delete
                </h2>
                <button
                  aria-label="Close"
                  className="btn-close"
                  disabled={deleting}
                  onClick={cancelDelete}
                  type="button"
                />
              </div>
              <div className="modal-body">
                <p className="mb-2">
                  Are you sure you want to delete Invoice{' '}
                  <strong>#{invoiceToDelete.invoiceNo}</strong> for{' '}
                  <strong>{invoiceToDelete.companyName}</strong> (
                  {formatInr(invoiceToDelete.amountPayable)})?
                </p>
                <p className="text-secondary small mb-0">
                  The associated estimate, chain, and payment history will be preserved. You can
                  regenerate the invoice from Manage Estimate if needed.
                </p>
              </div>
              <div className="modal-footer">
                <button
                  className="btn btn-outline-secondary"
                  disabled={deleting}
                  onClick={cancelDelete}
                  type="button"
                >
                  Cancel
                </button>
                <button
                  className="btn btn-danger"
                  disabled={deleting}
                  onClick={confirmDelete}
                  type="button"
                >
                  {deleting ? 'Deleting...' : 'Confirm Delete'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </main>
  )
}

export default ManageInvoices
