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
  Tags,
  UserCircle2,
} from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  activateBrand,
  createBrand,
  deactivateBrand,
  getBrandById,
  getBrandCompanyOptions,
  getBrandGroupOptions,
  getBrandSummary,
  getBrands,
  updateBrand,
} from '../api/authApi.js'

const EMPTY_FORM = {
  brandName: '',
  chainId: '',
}

function extractApiError(err, fallback) {
  return err?.response?.data?.message || fallback
}

function ManageBrands() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [brands, setBrands] = useState([])
  const [groups, setGroups] = useState([])
  const [companies, setCompanies] = useState([])
  const [summary, setSummary] = useState({ totalGroups: 0, totalChains: 0, totalBrands: 0 })

  const [selectedGroupId, setSelectedGroupId] = useState('ALL')
  const [selectedCompanyId, setSelectedCompanyId] = useState('ALL')
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [formOpen, setFormOpen] = useState(false)
  const [editingBrand, setEditingBrand] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  const [brandToDeactivate, setBrandToDeactivate] = useState(null)
  const [deactivating, setDeactivating] = useState(false)
  const [brandToActivate, setBrandToActivate] = useState(null)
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

  const buildFilterParams = (groupFilter, companyFilter) => ({
    groupId: groupFilter === 'ALL' ? undefined : Number(groupFilter),
    chainId: companyFilter === 'ALL' ? undefined : Number(companyFilter),
  })

  const loadData = useCallback(
    async (groupFilter = selectedGroupId, companyFilter = selectedCompanyId) => {
      setLoading(true)
      try {
        const [brandData, groupData, companyData, summaryData] = await Promise.all([
          getBrands(buildFilterParams(groupFilter, companyFilter)),
          getBrandGroupOptions(false),
          getBrandCompanyOptions(false),
          getBrandSummary(),
        ])
        setBrands(brandData)
        setGroups(groupData)
        setCompanies(companyData)
        setSummary(summaryData)
      } catch (loadError) {
        if (!handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load brand records.'))
        }
      } finally {
        setLoading(false)
      }
    },
    [handleAuthFailure, selectedCompanyId, selectedGroupId],
  )

  useEffect(() => {
    let cancelled = false
    Promise.all([
      getBrands(buildFilterParams(selectedGroupId, selectedCompanyId)),
      getBrandGroupOptions(false),
      getBrandCompanyOptions(false),
      getBrandSummary(),
    ])
      .then(([brandData, groupData, companyData, summaryData]) => {
        if (!cancelled) {
          setBrands(brandData)
          setGroups(groupData)
          setCompanies(companyData)
          setSummary(summaryData)
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load brand records.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [handleAuthFailure, selectedCompanyId, selectedGroupId])

  const selectableCompanies = useMemo(() => {
    const active = companies.filter((company) => company.active)
    if (
      editingBrand &&
      !editingBrand.companyActive &&
      !active.some((company) => company.chainId === editingBrand.chainId)
    ) {
      return [
        {
          chainId: editingBrand.chainId,
          companyName: `${editingBrand.companyName} (Inactive — current)`,
          groupName: editingBrand.groupName,
          active: false,
        },
        ...active,
      ]
    }
    return active
  }, [companies, editingBrand])

  const filterCompanies = useMemo(() => {
    if (selectedGroupId === 'ALL') {
      return companies
    }
    return companies.filter((company) => String(company.groupId) === String(selectedGroupId))
  }, [companies, selectedGroupId])

  function handleSelectGroupFilter(groupIdValue) {
    setLoading(true)
    setError('')
    setSelectedGroupId(groupIdValue)
    if (groupIdValue !== 'ALL' && selectedCompanyId !== 'ALL') {
      const stillInGroup = companies.some(
        (company) =>
          String(company.chainId) === String(selectedCompanyId) &&
          String(company.groupId) === String(groupIdValue),
      )
      if (!stillInGroup) {
        setSelectedCompanyId('ALL')
      }
    }
    setMobileFiltersOpen(false)
  }

  function handleSelectCompanyFilter(companyIdValue) {
    setLoading(true)
    setError('')
    setSelectedCompanyId(companyIdValue)
    setMobileFiltersOpen(false)
  }

  function handleClearFilters() {
    setLoading(true)
    setError('')
    setSelectedGroupId('ALL')
    setSelectedCompanyId('ALL')
    setMobileFiltersOpen(false)
  }

  const hasActiveFilters = selectedGroupId !== 'ALL' || selectedCompanyId !== 'ALL'

  function openAddForm() {
    setEditingBrand(null)
    setForm(EMPTY_FORM)
    setFieldErrors({})
    setError('')
    setSuccess('')
    setFormOpen(true)
  }

  async function openEditForm(brand) {
    setError('')
    setSuccess('')
    setFieldErrors({})
    try {
      const latest = await getBrandById(brand.brandId)
      setEditingBrand(latest)
      setForm({
        brandName: latest.brandName,
        chainId: String(latest.chainId),
      })
      setFormOpen(true)
    } catch (fetchError) {
      if (!handleAuthFailure(fetchError)) {
        setError(extractApiError(fetchError, 'Could not load brand details.'))
      }
    }
  }

  function closeForm() {
    if (submitting) return
    setFormOpen(false)
    setEditingBrand(null)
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
    const trimmedName = form.brandName.trim()

    if (!trimmedName) {
      nextErrors.brandName = 'Brand name is required.'
    } else if (trimmedName.length > 50) {
      nextErrors.brandName = 'Brand name must not exceed 50 characters.'
    }

    if (!form.chainId) {
      nextErrors.chainId = 'Please select an active company.'
    }

    return { nextErrors, trimmedName }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (submitting) return
    setError('')
    setSuccess('')

    const { nextErrors, trimmedName } = validateForm()
    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors)
      setError(Object.values(nextErrors)[0])
      return
    }

    const payload = {
      brandName: trimmedName,
      chainId: Number(form.chainId),
    }

    setSubmitting(true)
    try {
      if (editingBrand) {
        await updateBrand(editingBrand.brandId, payload)
        setSuccess('Brand updated successfully.')
      } else {
        await createBrand(payload)
        setSuccess('Brand added successfully.')
      }
      setFormOpen(false)
      setEditingBrand(null)
      setForm(EMPTY_FORM)
      setFieldErrors({})
      await loadData(selectedGroupId, selectedCompanyId)
      navigate('/admin/brands', { replace: true })
    } catch (saveError) {
      if (!handleAuthFailure(saveError)) {
        const responseData = saveError.response?.data
        if (responseData?.fieldErrors && Object.keys(responseData.fieldErrors).length > 0) {
          setFieldErrors(responseData.fieldErrors)
        }
        setError(extractApiError(saveError, 'Could not save brand details.'))
      }
    } finally {
      setSubmitting(false)
    }
  }

  function requestDeactivate(brand) {
    setError('')
    setSuccess('')
    setBrandToDeactivate(brand)
  }

  function cancelDeactivate() {
    if (deactivating) return
    setBrandToDeactivate(null)
  }

  async function confirmDeactivate() {
    if (!brandToDeactivate) return
    setError('')
    setSuccess('')
    setDeactivating(true)
    try {
      await deactivateBrand(brandToDeactivate.brandId)
      setBrandToDeactivate(null)
      setSuccess('Brand deactivated successfully.')
      await loadData(selectedGroupId, selectedCompanyId)
      navigate('/admin/brands', { replace: true })
    } catch (deactivateError) {
      setBrandToDeactivate(null)
      if (!handleAuthFailure(deactivateError)) {
        setError(extractApiError(deactivateError, 'Could not deactivate the brand.'))
      }
    } finally {
      setDeactivating(false)
    }
  }

  function requestActivate(brand) {
    setError('')
    setSuccess('')
    setBrandToActivate(brand)
  }

  function cancelActivate() {
    if (activating) return
    setBrandToActivate(null)
  }

  async function confirmActivate() {
    if (!brandToActivate) return
    setError('')
    setSuccess('')
    setActivating(true)
    try {
      await activateBrand(brandToActivate.brandId)
      setBrandToActivate(null)
      setSuccess('Brand activated successfully.')
      await loadData(selectedGroupId, selectedCompanyId)
      navigate('/admin/brands', { replace: true })
    } catch (activateError) {
      setBrandToActivate(null)
      if (!handleAuthFailure(activateError)) {
        setError(extractApiError(activateError, 'Could not activate the brand.'))
      }
    } finally {
      setActivating(false)
    }
  }

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  const activeFilterSummary = useMemo(() => {
    const parts = []
    if (selectedGroupId !== 'ALL') {
      const groupName =
        groups.find((group) => String(group.groupId) === String(selectedGroupId))?.groupName ||
        'Selected Group'
      parts.push(`Group: ${groupName}`)
    }
    if (selectedCompanyId !== 'ALL') {
      const companyName =
        companies.find((company) => String(company.chainId) === String(selectedCompanyId))
          ?.companyName || 'Selected Company'
      parts.push(`Company: ${companyName}`)
    }
    return parts.length > 0 ? parts.join(' • ') : 'All Brands'
  }, [companies, groups, selectedCompanyId, selectedGroupId])

  const hasActiveCompanies = companies.some((company) => company.active)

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
                <h1>Manage Brands</h1>
                <p className="text-secondary mb-0">
                  Manage customer brands linked to companies/chains and their parent groups.
                </p>
              </div>
              <button className="btn btn-primary" onClick={openAddForm} type="button">
                <Plus size={18} className="me-2" />Add Brand
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}

          <div className="stat-grid">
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
            <article className="stat-card">
              <Tags size={22} aria-hidden="true" />
              <span>Total Brands</span>
              <strong>{loading && summary.totalBrands === 0 ? '-' : summary.totalBrands}</strong>
            </article>
          </div>

          <div className="chain-content-grid">
            <div className="chain-primary-column">
              {formOpen && (
                <section className="dashboard-section" aria-label="Brand form">
                  <h2>
                    {editingBrand ? `Edit Brand (ID: ${editingBrand.brandId})` : 'Add Brand'}
                  </h2>
                  {!editingBrand && !hasActiveCompanies && (
                    <div className="alert alert-warning" role="alert">
                      No active companies are available. Please add or activate a company in{' '}
                      <button
                        className="btn btn-link p-0 align-baseline"
                        onClick={() => navigate('/admin/chains')}
                        type="button"
                      >
                        Manage Chain
                      </button>{' '}
                      before adding a brand.
                    </div>
                  )}
                  <form className="row g-3" noValidate onSubmit={handleSubmit}>
                    <div className="col-md-6">
                      <label className="form-label" htmlFor="brandName">
                        Brand Name <span className="text-danger">*</span>
                      </label>
                      <input
                        autoFocus
                        className={`form-control${fieldErrors.brandName ? ' is-invalid' : ''}`}
                        id="brandName"
                        maxLength={50}
                        onChange={(event) => handleFieldChange('brandName', event.target.value)}
                        placeholder="Enter Brand Name"
                        value={form.brandName}
                      />
                      {fieldErrors.brandName ? (
                        <div className="invalid-feedback">{fieldErrors.brandName}</div>
                      ) : (
                        <div className="form-text">Maximum 50 characters.</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="brandChainId">
                        Select Company <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.chainId ? ' is-invalid' : ''}`}
                        id="brandChainId"
                        onChange={(event) => handleFieldChange('chainId', event.target.value)}
                        value={form.chainId}
                      >
                        <option value="">-- Select an active company --</option>
                        {selectableCompanies.map((company) => (
                          <option key={company.chainId} value={String(company.chainId)}>
                            {company.companyName} ({company.groupName})
                          </option>
                        ))}
                      </select>
                      {fieldErrors.chainId && (
                        <div className="invalid-feedback">{fieldErrors.chainId}</div>
                      )}
                    </div>

                    <div className="col-12 d-flex gap-2">
                      <button
                        className="btn btn-primary"
                        disabled={submitting || (!editingBrand && !hasActiveCompanies)}
                        type="submit"
                      >
                        {submitting
                          ? 'Saving...'
                          : editingBrand
                            ? 'Update Brand'
                            : 'Save Brand'}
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
                  <h2 className="mb-0">Brands</h2>
                  <span className="text-secondary small">
                    Showing: <strong>{activeFilterSummary}</strong> ({brands.length})
                  </span>
                </div>

                {loading ? (
                  <div className="text-secondary py-3">Loading brands...</div>
                ) : brands.length === 0 ? (
                  <div className="text-secondary py-3">
                    {selectedGroupId === 'ALL' && selectedCompanyId === 'ALL'
                      ? 'No brands have been added yet.'
                      : 'No brands found for the selected filters.'}
                  </div>
                ) : (
                  <div className="table-responsive">
                    <table className="table align-middle">
                      <thead>
                        <tr>
                          <th>Sr. No.</th>
                          <th>Group</th>
                          <th>Company</th>
                          <th>Brand</th>
                          <th>Status</th>
                          <th>Edit</th>
                          <th>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {brands.map((brand, index) => (
                          <tr key={brand.brandId}>
                            <td>{index + 1}</td>
                            <td>{brand.groupName}</td>
                            <td>{brand.companyName}</td>
                            <td>{brand.brandName}</td>
                            <td>
                              <span
                                className={`status-badge ${brand.active ? 'active' : 'inactive'}`}
                              >
                                {brand.active ? 'ACTIVE' : 'INACTIVE'}
                              </span>
                            </td>
                            <td>
                              <button
                                className="btn btn-sm btn-outline-primary"
                                onClick={() => openEditForm(brand)}
                                type="button"
                              >
                                <Pencil size={14} className="me-1" />Edit
                              </button>
                            </td>
                            <td>
                              {brand.active ? (
                                <button
                                  className="btn btn-sm btn-outline-danger"
                                  onClick={() => requestDeactivate(brand)}
                                  type="button"
                                >
                                  <Ban size={14} className="me-1" />Deactivate
                                </button>
                              ) : (
                                <button
                                  className="btn btn-sm btn-outline-success"
                                  onClick={() => requestActivate(brand)}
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
                    aria-expanded={mobileFiltersOpen}
                    className="btn btn-sm btn-outline-secondary d-lg-none"
                    onClick={() => setMobileFiltersOpen((current) => !current)}
                    type="button"
                  >
                    {mobileFiltersOpen ? 'Hide' : 'Show'}
                  </button>
                </div>
                <div className={`chain-filter-list${mobileFiltersOpen ? ' open' : ''}`}>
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

              <aside className="chain-filter-panel" aria-label="Filter by Company">
                <div className="chain-filter-header">
                  <div className="d-flex align-items-center gap-2">
                    <Building2 size={17} aria-hidden="true" />
                    <h2 className="mb-0">Filter by Company</h2>
                  </div>
                </div>
                <div className={`chain-filter-list${mobileFiltersOpen ? ' open' : ''}`}>
                  <button
                    className={`chain-filter-item${selectedCompanyId === 'ALL' ? ' active' : ''}`}
                    onClick={() => handleSelectCompanyFilter('ALL')}
                    type="button"
                  >
                    All Companies
                  </button>
                  {filterCompanies.length === 0 ? (
                    <p className="text-secondary small px-2 py-1 mb-0">No companies available.</p>
                  ) : (
                    filterCompanies.map((company) => (
                      <button
                        className={`chain-filter-item${
                          String(selectedCompanyId) === String(company.chainId) ? ' active' : ''
                        }`}
                        key={company.chainId}
                        onClick={() => handleSelectCompanyFilter(String(company.chainId))}
                        type="button"
                      >
                        <span>{company.companyName}</span>
                        {!company.active && (
                          <small className="text-secondary ms-1">(Inactive)</small>
                        )}
                      </button>
                    ))
                  )}
                </div>
              </aside>
            </div>
          </div>
        </div>
      </div>

      {brandToDeactivate && (
        <div
          aria-labelledby="deactivate-brand-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="deactivate-brand-title">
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
                  <strong>{brandToDeactivate.brandName}</strong> under{' '}
                  <strong>{brandToDeactivate.companyName}</strong>?
                </p>
                <p className="text-secondary small mb-0">
                  The brand record will remain in the database with INACTIVE status and can be
                  activated again from the Action column.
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

      {brandToActivate && (
        <div
          aria-labelledby="activate-brand-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="activate-brand-title">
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
                  <strong>{brandToActivate.brandName}</strong> under{' '}
                  <strong>{brandToActivate.companyName}</strong>?
                </p>
                <p className="text-secondary small mb-0">
                  The brand record will be marked ACTIVE again.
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

export default ManageBrands
