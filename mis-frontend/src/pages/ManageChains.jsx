import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Ban,
  Building2,
  CheckCircle2,
  Filter,
  FolderKanban,
  LogOut,
  Pencil,
  Plus,
  RotateCcw,
  UserCircle2,
} from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  activateChain,
  createChain,
  deactivateChain,
  getChainById,
  getChainGroupOptions,
  getChainSummary,
  getChains,
  updateChain,
} from '../api/authApi.js'

const GSTIN_PATTERN = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$/

const EMPTY_FORM = {
  companyName: '',
  gstnNo: '',
  groupId: '',
}

function extractApiError(err, fallback) {
  return err?.response?.data?.message || fallback
}

function ManageChains() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [chains, setChains] = useState([])
  const [groups, setGroups] = useState([])
  const [summary, setSummary] = useState({ totalGroups: 0, totalChains: 0 })
  const [selectedGroupId, setSelectedGroupId] = useState('ALL')
  const [mobileFilterOpen, setMobileFilterOpen] = useState(false)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [formOpen, setFormOpen] = useState(false)
  const [editingChain, setEditingChain] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  const [chainToDeactivate, setChainToDeactivate] = useState(null)
  const [deactivating, setDeactivating] = useState(false)
  const [chainToActivate, setChainToActivate] = useState(null)
  const [activating, setActivating] = useState(false)

  const clearError = useCallback(() => setError(''), [])
  const clearSuccess = useCallback(() => setSuccess(''), [])
  useAutoDismiss(error, clearError, 5000)
  useAutoDismiss(success, clearSuccess, 5000)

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
    async (groupFilter = selectedGroupId) => {
      setLoading(true)
      try {
        const filterParam = groupFilter === 'ALL' ? null : Number(groupFilter)
        const [chainData, groupData, summaryData] = await Promise.all([
          getChains(filterParam),
          getChainGroupOptions(false),
          getChainSummary(),
        ])
        setChains(chainData)
        setGroups(groupData)
        setSummary(summaryData)
      } catch (loadError) {
        if (!handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load company records.'))
        }
      } finally {
        setLoading(false)
      }
    },
    [handleAuthFailure, selectedGroupId],
  )

  useEffect(() => {
    let cancelled = false
    const filterParam = selectedGroupId === 'ALL' ? null : Number(selectedGroupId)
    Promise.all([
      getChains(filterParam),
      getChainGroupOptions(false),
      getChainSummary(),
    ])
      .then(([chainData, groupData, summaryData]) => {
        if (!cancelled) {
          setChains(chainData)
          setGroups(groupData)
          setSummary(summaryData)
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load company records.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [handleAuthFailure, selectedGroupId])

  const selectableGroups = useMemo(() => {
    const active = groups.filter((group) => group.active)
    if (
      editingChain &&
      !editingChain.groupActive &&
      !active.some((group) => group.groupId === editingChain.groupId)
    ) {
      return [
        {
          groupId: editingChain.groupId,
          groupName: `${editingChain.groupName} (Inactive — current)`,
          active: false,
        },
        ...active,
      ]
    }
    return active
  }, [editingChain, groups])

  function handleSelectGroupFilter(groupIdValue) {
    setLoading(true)
    setError('')
    setSelectedGroupId(groupIdValue)
    setMobileFilterOpen(false)
  }

  function handleClearFilters() {
    setLoading(true)
    setError('')
    setSelectedGroupId('ALL')
    setMobileFilterOpen(false)
  }

  const hasActiveFilters = selectedGroupId !== 'ALL'

  function openAddForm() {
    setEditingChain(null)
    setForm(EMPTY_FORM)
    setFieldErrors({})
    setError('')
    setSuccess('')
    setFormOpen(true)
  }

  async function openEditForm(chain) {
    setError('')
    setSuccess('')
    setFieldErrors({})
    try {
      const latest = await getChainById(chain.chainId)
      setEditingChain(latest)
      setForm({
        companyName: latest.companyName,
        gstnNo: latest.gstnNo,
        groupId: String(latest.groupId),
      })
      setFormOpen(true)
    } catch (fetchError) {
      if (!handleAuthFailure(fetchError)) {
        setError(extractApiError(fetchError, 'Could not load company details.'))
      }
    }
  }

  function closeForm() {
    if (submitting) return
    setFormOpen(false)
    setEditingChain(null)
    setForm(EMPTY_FORM)
    setFieldErrors({})
  }

  function handleFieldChange(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
    if (fieldErrors[field]) {
      setFieldErrors((current) => ({ ...current, [field]: '' }))
    }
  }

  function validateForm() {
    const nextErrors = {}
    const trimmedName = form.companyName.trim()
    const normalizedGstn = form.gstnNo.trim().toUpperCase()

    if (!trimmedName) {
      nextErrors.companyName = 'Company name is required.'
    } else if (trimmedName.length > 255) {
      nextErrors.companyName = 'Company name must not exceed 255 characters.'
    }

    if (!normalizedGstn) {
      nextErrors.gstnNo = 'GSTN number is required.'
    } else if (normalizedGstn.length !== 15 || !GSTIN_PATTERN.test(normalizedGstn)) {
      nextErrors.gstnNo = 'Enter a valid 15-character GSTN number (e.g., 27AABCU9603R1ZM).'
    }

    if (!form.groupId) {
      nextErrors.groupId = 'Please select an active group.'
    }

    return { nextErrors, trimmedName, normalizedGstn }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (submitting) return
    setError('')
    setSuccess('')

    const { nextErrors, trimmedName, normalizedGstn } = validateForm()
    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors)
      setError(Object.values(nextErrors)[0])
      return
    }

    const payload = {
      companyName: trimmedName,
      gstnNo: normalizedGstn,
      groupId: Number(form.groupId),
    }

    setSubmitting(true)
    try {
      if (editingChain) {
        await updateChain(editingChain.chainId, payload)
        setSuccess('Company updated successfully.')
      } else {
        await createChain(payload)
        setSuccess('Company added successfully.')
      }
      setFormOpen(false)
      setEditingChain(null)
      setForm(EMPTY_FORM)
      setFieldErrors({})
      await loadData(selectedGroupId)
      navigate('/admin/chains', { replace: true })
    } catch (saveError) {
      if (!handleAuthFailure(saveError)) {
        const responseData = saveError.response?.data
        if (responseData?.fieldErrors && Object.keys(responseData.fieldErrors).length > 0) {
          setFieldErrors(responseData.fieldErrors)
        }
        setError(extractApiError(saveError, 'Could not save company details.'))
      }
    } finally {
      setSubmitting(false)
    }
  }

  function requestDeactivate(chain) {
    setError('')
    setSuccess('')
    setChainToDeactivate(chain)
  }

  function cancelDeactivate() {
    if (deactivating) return
    setChainToDeactivate(null)
  }

  async function confirmDeactivate() {
    if (!chainToDeactivate) return
    setError('')
    setSuccess('')
    setDeactivating(true)
    try {
      await deactivateChain(chainToDeactivate.chainId)
      setChainToDeactivate(null)
      setSuccess('Company deactivated successfully.')
      await loadData(selectedGroupId)
      navigate('/admin/chains', { replace: true })
    } catch (deactivateError) {
      setChainToDeactivate(null)
      if (!handleAuthFailure(deactivateError)) {
        setError(extractApiError(deactivateError, 'Could not deactivate the company.'))
      }
    } finally {
      setDeactivating(false)
    }
  }

  function requestActivate(chain) {
    setError('')
    setSuccess('')
    setChainToActivate(chain)
  }

  function cancelActivate() {
    if (activating) return
    setChainToActivate(null)
  }

  async function confirmActivate() {
    if (!chainToActivate) return
    setError('')
    setSuccess('')
    setActivating(true)
    try {
      await activateChain(chainToActivate.chainId)
      setChainToActivate(null)
      setSuccess('Company activated successfully.')
      await loadData(selectedGroupId)
      navigate('/admin/chains', { replace: true })
    } catch (activateError) {
      setChainToActivate(null)
      if (!handleAuthFailure(activateError)) {
        setError(extractApiError(activateError, 'Could not activate the company.'))
      }
    } finally {
      setActivating(false)
    }
  }

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  const activeGroupLabel =
    selectedGroupId === 'ALL'
      ? 'All Groups'
      : groups.find((group) => String(group.groupId) === String(selectedGroupId))?.groupName ||
        'Selected Group'

  const hasActiveGroups = groups.some((group) => group.active)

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
                <h1>Manage Chain</h1>
                <p className="text-secondary mb-0">
                  Manage customer companies/chains, GSTN details, and Group associations.
                </p>
              </div>
              <button className="btn btn-primary" onClick={openAddForm} type="button">
                <Plus size={18} className="me-2" />Add Company
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}

          <div className="stat-grid stat-grid-2">
            <article className="stat-card">
              <FolderKanban size={22} aria-hidden="true" />
              <span>Total Groups</span>
              <strong>{loading && summary.totalGroups === 0 ? '-' : summary.totalGroups}</strong>
            </article>
            <article className="stat-card">
              <Building2 size={22} aria-hidden="true" />
              <span>Total Chains</span>
              <strong>{loading && summary.totalChains === 0 ? '-' : summary.totalChains}</strong>
            </article>
          </div>

          <div className="chain-content-grid">
            <div className="chain-primary-column">
              {formOpen && (
                <section className="dashboard-section" aria-label="Company form">
                  <h2>
                    {editingChain
                      ? `Edit Company (ID: ${editingChain.chainId})`
                      : 'Add Company'}
                  </h2>
                  {!editingChain && !hasActiveGroups && (
                    <div className="alert alert-warning" role="alert">
                      No active groups are available. Please create or activate a group in{' '}
                      <button
                        className="btn btn-link p-0 align-baseline"
                        onClick={() => navigate('/admin/groups')}
                        type="button"
                      >
                        Manage Groups
                      </button>{' '}
                      before adding a company.
                    </div>
                  )}
                  <form className="row g-3" noValidate onSubmit={handleSubmit}>
                    <div className="col-md-6">
                      <label className="form-label" htmlFor="companyName">
                        Company Name <span className="text-danger">*</span>
                      </label>
                      <input
                        autoFocus
                        className={`form-control${fieldErrors.companyName ? ' is-invalid' : ''}`}
                        id="companyName"
                        maxLength={255}
                        onChange={(event) => handleFieldChange('companyName', event.target.value)}
                        placeholder="Enter company name"
                        value={form.companyName}
                      />
                      {fieldErrors.companyName && (
                        <div className="invalid-feedback">{fieldErrors.companyName}</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="gstnNo">
                        GSTN Number <span className="text-danger">*</span>
                      </label>
                      <input
                        className={`form-control text-uppercase${
                          fieldErrors.gstnNo ? ' is-invalid' : ''
                        }`}
                        id="gstnNo"
                        maxLength={15}
                        onChange={(event) =>
                          handleFieldChange('gstnNo', event.target.value.toUpperCase())
                        }
                        placeholder="e.g., 27AABCU9603R1ZM"
                        value={form.gstnNo}
                      />
                      {fieldErrors.gstnNo ? (
                        <div className="invalid-feedback">{fieldErrors.gstnNo}</div>
                      ) : (
                        <div className="form-text">15-character unique GSTIN.</div>
                      )}
                    </div>

                    <div className="col-md-8">
                      <label className="form-label" htmlFor="chainGroupId">
                        Select Group <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.groupId ? ' is-invalid' : ''}`}
                        id="chainGroupId"
                        onChange={(event) => handleFieldChange('groupId', event.target.value)}
                        value={form.groupId}
                      >
                        <option value="">-- Select an active group --</option>
                        {selectableGroups.map((group) => (
                          <option key={group.groupId} value={String(group.groupId)}>
                            {group.groupName}
                          </option>
                        ))}
                      </select>
                      {fieldErrors.groupId && (
                        <div className="invalid-feedback">{fieldErrors.groupId}</div>
                      )}
                    </div>

                    <div className="col-12 d-flex gap-2">
                      <button
                        className="btn btn-primary"
                        disabled={submitting || (!editingChain && !hasActiveGroups)}
                        type="submit"
                      >
                        {submitting
                          ? 'Saving...'
                          : editingChain
                            ? 'Update Company'
                            : 'Save Company'}
                      </button>
                      <button
                        className="btn btn-outline-secondary"
                        disabled={submitting}
                        onClick={closeForm}
                        type="button"
                      >
                        Cancel
                      </button>
                    </div>
                  </form>
                </section>
              )}

              <section className="dashboard-section">
                <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
                  <h2 className="mb-0">Companies / Chains</h2>
                  <span className="text-secondary small">
                    Showing: <strong>{activeGroupLabel}</strong> ({chains.length})
                  </span>
                </div>

                {loading ? (
                  <div className="text-secondary py-3">Loading companies...</div>
                ) : chains.length === 0 ? (
                  <div className="text-secondary py-3">
                    {selectedGroupId === 'ALL'
                      ? 'No companies have been added yet.'
                      : 'No companies found for the selected group.'}
                  </div>
                ) : (
                  <div className="table-responsive">
                    <table className="table align-middle">
                      <thead>
                        <tr>
                          <th>Sr. No.</th>
                          <th>Group Name</th>
                          <th>Company Name</th>
                          <th>GSTN</th>
                          <th>Status</th>
                          <th>Edit</th>
                          <th>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {chains.map((chain, index) => (
                          <tr key={chain.chainId}>
                            <td>{index + 1}</td>
                            <td>{chain.groupName}</td>
                            <td>{chain.companyName}</td>
                            <td><code>{chain.gstnNo}</code></td>
                            <td>
                              <span
                                className={`status-badge ${chain.active ? 'active' : 'inactive'}`}
                              >
                                {chain.active ? 'ACTIVE' : 'INACTIVE'}
                              </span>
                            </td>
                            <td>
                              <button
                                className="btn btn-sm btn-outline-primary"
                                onClick={() => openEditForm(chain)}
                                type="button"
                              >
                                <Pencil size={14} className="me-1" />Edit
                              </button>
                            </td>
                            <td>
                              {chain.active ? (
                                <button
                                  className="btn btn-sm btn-outline-danger"
                                  onClick={() => requestDeactivate(chain)}
                                  type="button"
                                >
                                  <Ban size={14} className="me-1" />Deactivate
                                </button>
                              ) : (
                                <button
                                  className="btn btn-sm btn-outline-success"
                                  onClick={() => requestActivate(chain)}
                                  type="button"
                                >
                                  <CheckCircle2 size={14} className="me-1" />Activate
                                </button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>
            </div>

            <div className="filter-panel-stack">
              {hasActiveFilters && (
                <button
                  className="btn btn-sm btn-outline-secondary w-100"
                  onClick={handleClearFilters}
                  type="button"
                >
                  <RotateCcw size={14} className="me-1" />Clear Filters
                </button>
              )}

              <aside className="chain-filter-panel" aria-label="Filter by Group">
              <div className="chain-filter-header">
                <div className="d-flex align-items-center gap-2">
                  <Filter size={17} aria-hidden="true" />
                  <h2 className="mb-0">Filter by Group</h2>
                </div>
                <button
                  aria-expanded={mobileFilterOpen}
                  className="btn btn-sm btn-outline-secondary d-lg-none"
                  onClick={() => setMobileFilterOpen((current) => !current)}
                  type="button"
                >
                  {mobileFilterOpen ? 'Hide' : 'Show'}
                </button>
              </div>
              <div className={`chain-filter-list${mobileFilterOpen ? ' open' : ''}`}>
                <button
                  className={`chain-filter-item${selectedGroupId === 'ALL' ? ' active' : ''}`}
                  onClick={() => handleSelectGroupFilter('ALL')}
                  type="button"
                >
                  All Groups
                </button>
                {groups.length === 0 ? (
                  <p className="text-secondary small px-2 py-1 mb-0">No groups available.</p>
                ) : (
                  groups.map((group) => (
                    <button
                      className={`chain-filter-item${
                        String(selectedGroupId) === String(group.groupId) ? ' active' : ''
                      }`}
                      key={group.groupId}
                      onClick={() => handleSelectGroupFilter(String(group.groupId))}
                      type="button"
                    >
                      <span>{group.groupName}</span>
                      {!group.active && <small className="text-secondary ms-1">(Inactive)</small>}
                    </button>
                  ))
                )}
              </div>
            </aside>
            </div>
          </div>
        </div>
      </div>

      {chainToDeactivate && (
        <div
          aria-labelledby="deactivate-chain-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="deactivate-chain-title">
                  Confirm Deactivation
                </h2>
                <button
                  aria-label="Close"
                  className="btn-close"
                  disabled={deactivating}
                  onClick={cancelDeactivate}
                  type="button"
                />
              </div>
              <div className="modal-body">
                <p className="mb-2">
                  Are you sure you want to deactivate{' '}
                  <strong>{chainToDeactivate.companyName}</strong> (GSTN:{' '}
                  <code>{chainToDeactivate.gstnNo}</code>)?
                </p>
                <p className="text-secondary small mb-0">
                  The company record will remain in the database with INACTIVE status and its GSTN
                  number will remain reserved.
                </p>
              </div>
              <div className="modal-footer">
                <button
                  className="btn btn-outline-secondary"
                  disabled={deactivating}
                  onClick={cancelDeactivate}
                  type="button"
                >
                  Cancel
                </button>
                <button
                  className="btn btn-danger"
                  disabled={deactivating}
                  onClick={confirmDeactivate}
                  type="button"
                >
                  {deactivating ? 'Deactivating...' : 'Confirm Deactivate'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
      {chainToActivate && (
        <div
          aria-labelledby="activate-chain-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="activate-chain-title">
                  Confirm Activation
                </h2>
                <button
                  aria-label="Close"
                  className="btn-close"
                  disabled={activating}
                  onClick={cancelActivate}
                  type="button"
                />
              </div>
              <div className="modal-body">
                <p className="mb-2">
                  Are you sure you want to activate{' '}
                  <strong>{chainToActivate.companyName}</strong> (GSTN:{' '}
                  <code>{chainToActivate.gstnNo}</code>)?
                </p>
                <p className="text-secondary small mb-0">
                  The company record will be marked ACTIVE again.
                </p>
              </div>
              <div className="modal-footer">
                <button
                  className="btn btn-outline-secondary"
                  disabled={activating}
                  onClick={cancelActivate}
                  type="button"
                >
                  Cancel
                </button>
                <button
                  className="btn btn-success"
                  disabled={activating}
                  onClick={confirmActivate}
                  type="button"
                >
                  {activating ? 'Activating...' : 'Confirm Activate'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </main>
  )
}

export default ManageChains
