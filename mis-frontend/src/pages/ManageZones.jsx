import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Ban,
  Building2,
  CheckCircle2,
  Filter,
  FolderKanban,
  LogOut,
  MapPin,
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
  activateZone,
  createZone,
  deactivateZone,
  getZoneBrandOptions,
  getZoneById,
  getZoneChainOptions,
  getZoneGroupOptions,
  getZoneSummary,
  getZones,
  updateZone,
} from '../api/authApi.js'

const EMPTY_FORM = {
  zoneName: '',
  brandId: '',
}

function extractApiError(err, fallback) {
  return err?.response?.data?.message || fallback
}

function ManageZones() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [zones, setZones] = useState([])
  const [groups, setGroups] = useState([])
  const [chains, setChains] = useState([])
  const [brands, setBrands] = useState([])
  const [summary, setSummary] = useState({
    totalGroups: 0,
    totalChains: 0,
    totalBrands: 0,
    totalZones: 0,
  })

  const [selectedGroupId, setSelectedGroupId] = useState('ALL')
  const [selectedChainId, setSelectedChainId] = useState('ALL')
  const [selectedBrandId, setSelectedBrandId] = useState('ALL')
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [formOpen, setFormOpen] = useState(false)
  const [editingZone, setEditingZone] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  const [zoneToDeactivate, setZoneToDeactivate] = useState(null)
  const [deactivating, setDeactivating] = useState(false)
  const [zoneToActivate, setZoneToActivate] = useState(null)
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

  const buildFilterParams = (groupFilter, chainFilter, brandFilter) => ({
    groupId: groupFilter === 'ALL' ? undefined : Number(groupFilter),
    chainId: chainFilter === 'ALL' ? undefined : Number(chainFilter),
    brandId: brandFilter === 'ALL' ? undefined : Number(brandFilter),
  })

  const loadData = useCallback(
    async (
      groupFilter = selectedGroupId,
      chainFilter = selectedChainId,
      brandFilter = selectedBrandId,
    ) => {
      setLoading(true)
      try {
        const [zoneData, groupData, chainData, brandData, summaryData] = await Promise.all([
          getZones(buildFilterParams(groupFilter, chainFilter, brandFilter)),
          getZoneGroupOptions(false),
          getZoneChainOptions(false),
          getZoneBrandOptions(false),
          getZoneSummary(),
        ])
        setZones(zoneData)
        setGroups(groupData)
        setChains(chainData)
        setBrands(brandData)
        setSummary(summaryData)
      } catch (loadError) {
        if (!handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load zone records.'))
        }
      } finally {
        setLoading(false)
      }
    },
    [handleAuthFailure, selectedBrandId, selectedChainId, selectedGroupId],
  )

  useEffect(() => {
    let cancelled = false
    Promise.all([
      getZones(buildFilterParams(selectedGroupId, selectedChainId, selectedBrandId)),
      getZoneGroupOptions(false),
      getZoneChainOptions(false),
      getZoneBrandOptions(false),
      getZoneSummary(),
    ])
      .then(([zoneData, groupData, chainData, brandData, summaryData]) => {
        if (!cancelled) {
          setZones(zoneData)
          setGroups(groupData)
          setChains(chainData)
          setBrands(brandData)
          setSummary(summaryData)
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load zone records.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [handleAuthFailure, selectedBrandId, selectedChainId, selectedGroupId])

  const selectableBrands = useMemo(() => {
    const active = brands.filter((brand) => brand.active)
    if (
      editingZone &&
      !editingZone.brandActive &&
      !active.some((brand) => brand.brandId === editingZone.brandId)
    ) {
      return [
        {
          brandId: editingZone.brandId,
          brandName: `${editingZone.brandName} (Inactive — current)`,
          companyName: editingZone.companyName,
          groupName: editingZone.groupName,
          active: false,
        },
        ...active,
      ]
    }
    return active
  }, [brands, editingZone])

  const filterChains = useMemo(() => {
    if (selectedGroupId === 'ALL') {
      return chains
    }
    return chains.filter((chain) => String(chain.groupId) === String(selectedGroupId))
  }, [chains, selectedGroupId])

  const filterBrands = useMemo(() => {
    return brands.filter((brand) => {
      if (selectedGroupId !== 'ALL' && String(brand.groupId) !== String(selectedGroupId)) {
        return false
      }
      if (selectedChainId !== 'ALL' && String(brand.chainId) !== String(selectedChainId)) {
        return false
      }
      return true
    })
  }, [brands, selectedChainId, selectedGroupId])

  function handleSelectGroupFilter(groupIdValue) {
    setLoading(true)
    setError('')
    setSelectedGroupId(groupIdValue)

    if (groupIdValue !== 'ALL' && selectedChainId !== 'ALL') {
      const chainStillValid = chains.some(
        (chain) =>
          String(chain.chainId) === String(selectedChainId) &&
          String(chain.groupId) === String(groupIdValue),
      )
      if (!chainStillValid) {
        setSelectedChainId('ALL')
      }
    }

    if (groupIdValue !== 'ALL' && selectedBrandId !== 'ALL') {
      const brandStillValid = brands.some(
        (brand) =>
          String(brand.brandId) === String(selectedBrandId) &&
          String(brand.groupId) === String(groupIdValue),
      )
      if (!brandStillValid) {
        setSelectedBrandId('ALL')
      }
    }

    setMobileFiltersOpen(false)
  }

  function handleSelectChainFilter(chainIdValue) {
    setLoading(true)
    setError('')
    setSelectedChainId(chainIdValue)

    if (chainIdValue !== 'ALL' && selectedBrandId !== 'ALL') {
      const brandStillValid = brands.some(
        (brand) =>
          String(brand.brandId) === String(selectedBrandId) &&
          String(brand.chainId) === String(chainIdValue),
      )
      if (!brandStillValid) {
        setSelectedBrandId('ALL')
      }
    }

    setMobileFiltersOpen(false)
  }

  function handleSelectBrandFilter(brandIdValue) {
    setLoading(true)
    setError('')
    setSelectedBrandId(brandIdValue)
    setMobileFiltersOpen(false)
  }

  function handleClearFilters() {
    setLoading(true)
    setError('')
    setSelectedGroupId('ALL')
    setSelectedChainId('ALL')
    setSelectedBrandId('ALL')
    setMobileFiltersOpen(false)
  }

  function openAddForm() {
    setEditingZone(null)
    setForm(EMPTY_FORM)
    setFieldErrors({})
    setError('')
    setSuccess('')
    setFormOpen(true)
  }

  async function openEditForm(zone) {
    setError('')
    setSuccess('')
    setFieldErrors({})
    try {
      const latest = await getZoneById(zone.zoneId)
      setEditingZone(latest)
      setForm({
        zoneName: latest.zoneName,
        brandId: String(latest.brandId),
      })
      setFormOpen(true)
    } catch (fetchError) {
      if (!handleAuthFailure(fetchError)) {
        setError(extractApiError(fetchError, 'Could not load zone details.'))
      }
    }
  }

  function closeForm() {
    if (submitting) return
    setFormOpen(false)
    setEditingZone(null)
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
    const trimmedName = form.zoneName.trim()

    if (!trimmedName) {
      nextErrors.zoneName = 'Zone name is required.'
    } else if (trimmedName.length > 50) {
      nextErrors.zoneName = 'Zone name must not exceed 50 characters.'
    }

    if (!form.brandId) {
      nextErrors.brandId = 'Please select an active brand.'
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
      zoneName: trimmedName,
      brandId: Number(form.brandId),
    }

    setSubmitting(true)
    try {
      if (editingZone) {
        await updateZone(editingZone.zoneId, payload)
        setSuccess('Zone updated successfully.')
      } else {
        await createZone(payload)
        setSuccess('Zone added successfully.')
      }
      setFormOpen(false)
      setEditingZone(null)
      setForm(EMPTY_FORM)
      setFieldErrors({})
      await loadData(selectedGroupId, selectedChainId, selectedBrandId)
      navigate('/admin/zones', { replace: true })
    } catch (saveError) {
      if (!handleAuthFailure(saveError)) {
        const responseData = saveError.response?.data
        if (responseData?.fieldErrors && Object.keys(responseData.fieldErrors).length > 0) {
          setFieldErrors(responseData.fieldErrors)
        }
        setError(extractApiError(saveError, 'Could not save zone details.'))
      }
    } finally {
      setSubmitting(false)
    }
  }

  function requestDeactivate(zone) {
    setError('')
    setSuccess('')
    setZoneToDeactivate(zone)
  }

  function cancelDeactivate() {
    if (deactivating) return
    setZoneToDeactivate(null)
  }

  async function confirmDeactivate() {
    if (!zoneToDeactivate) return
    setError('')
    setSuccess('')
    setDeactivating(true)
    try {
      await deactivateZone(zoneToDeactivate.zoneId)
      setZoneToDeactivate(null)
      setSuccess('Zone deactivated successfully.')
      await loadData(selectedGroupId, selectedChainId, selectedBrandId)
      navigate('/admin/zones', { replace: true })
    } catch (deactivateError) {
      setZoneToDeactivate(null)
      if (!handleAuthFailure(deactivateError)) {
        setError(extractApiError(deactivateError, 'Could not deactivate the zone.'))
      }
    } finally {
      setDeactivating(false)
    }
  }

  function requestActivate(zone) {
    setError('')
    setSuccess('')
    setZoneToActivate(zone)
  }

  function cancelActivate() {
    if (activating) return
    setZoneToActivate(null)
  }

  async function confirmActivate() {
    if (!zoneToActivate) return
    setError('')
    setSuccess('')
    setActivating(true)
    try {
      await activateZone(zoneToActivate.zoneId)
      setZoneToActivate(null)
      setSuccess('Zone activated successfully.')
      await loadData(selectedGroupId, selectedChainId, selectedBrandId)
      navigate('/admin/zones', { replace: true })
    } catch (activateError) {
      setZoneToActivate(null)
      if (!handleAuthFailure(activateError)) {
        setError(extractApiError(activateError, 'Could not activate the zone.'))
      }
    } finally {
      setActivating(false)
    }
  }

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  const hasActiveFilters =
    selectedGroupId !== 'ALL' || selectedChainId !== 'ALL' || selectedBrandId !== 'ALL'

  const activeFilterSummary = useMemo(() => {
    const parts = []
    if (selectedGroupId !== 'ALL') {
      const groupName =
        groups.find((group) => String(group.groupId) === String(selectedGroupId))?.groupName ||
        'Selected Group'
      parts.push(`Group: ${groupName}`)
    }
    if (selectedChainId !== 'ALL') {
      const companyName =
        chains.find((chain) => String(chain.chainId) === String(selectedChainId))?.companyName ||
        'Selected Chain'
      parts.push(`Chain: ${companyName}`)
    }
    if (selectedBrandId !== 'ALL') {
      const brandName =
        brands.find((brand) => String(brand.brandId) === String(selectedBrandId))?.brandName ||
        'Selected Brand'
      parts.push(`Brand: ${brandName}`)
    }
    return parts.length > 0 ? parts.join(' • ') : 'All Zones'
  }, [brands, chains, groups, selectedBrandId, selectedChainId, selectedGroupId])

  const hasActiveBrands = brands.some((brand) => brand.active)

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
                <h1>Manage Zones</h1>
                <p className="text-secondary mb-0">
                  Manage zones associated with brands, chains/companies, and customer groups.
                </p>
              </div>
              <button className="btn btn-primary" onClick={openAddForm} type="button">
                <Plus size={18} className="me-2" />Add Zone
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}

          <div className="stat-grid stat-grid-4">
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
            <article className="stat-card">
              <MapPin size={22} aria-hidden="true" />
              <span>Total Zones</span>
              <strong>{loading && summary.totalZones === 0 ? '-' : summary.totalZones}</strong>
            </article>
          </div>

          <div className="chain-content-grid">
            <div className="chain-primary-column">
              {formOpen && (
                <section className="dashboard-section" aria-label="Zone form">
                  <h2>{editingZone ? `Edit Zone (ID: ${editingZone.zoneId})` : 'Add Zone'}</h2>
                  {!editingZone && !hasActiveBrands && (
                    <div className="alert alert-warning" role="alert">
                      No active brands are available. Please add or activate a brand in{' '}
                      <button
                        className="btn btn-link p-0 align-baseline"
                        onClick={() => navigate('/admin/brands')}
                        type="button"
                      >
                        Manage Brands
                      </button>{' '}
                      before adding a zone.
                    </div>
                  )}
                  <form className="row g-3" noValidate onSubmit={handleSubmit}>
                    <div className="col-md-6">
                      <label className="form-label" htmlFor="zoneName">
                        Zone Name <span className="text-danger">*</span>
                      </label>
                      <input
                        autoFocus
                        className={`form-control${fieldErrors.zoneName ? ' is-invalid' : ''}`}
                        id="zoneName"
                        maxLength={50}
                        onChange={(event) => handleFieldChange('zoneName', event.target.value)}
                        placeholder="Enter Zone Name"
                        value={form.zoneName}
                      />
                      {fieldErrors.zoneName ? (
                        <div className="invalid-feedback">{fieldErrors.zoneName}</div>
                      ) : (
                        <div className="form-text">Maximum 50 characters.</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="zoneBrandId">
                        Select Brand <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.brandId ? ' is-invalid' : ''}`}
                        id="zoneBrandId"
                        onChange={(event) => handleFieldChange('brandId', event.target.value)}
                        value={form.brandId}
                      >
                        <option value="">-- Select an active brand --</option>
                        {selectableBrands.map((brand) => (
                          <option key={brand.brandId} value={String(brand.brandId)}>
                            {brand.brandName} — {brand.companyName} ({brand.groupName})
                          </option>
                        ))}
                      </select>
                      {fieldErrors.brandId && (
                        <div className="invalid-feedback">{fieldErrors.brandId}</div>
                      )}
                    </div>

                    <div className="col-12 d-flex gap-2">
                      <button
                        className="btn btn-primary"
                        disabled={submitting || (!editingZone && !hasActiveBrands)}
                        type="submit"
                      >
                        {submitting
                          ? 'Saving...'
                          : editingZone
                            ? 'Update Zone'
                            : 'Add Zone'}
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
                  <h2 className="mb-0">Zones</h2>
                  <span className="text-secondary small">
                    Showing: <strong>{activeFilterSummary}</strong> ({zones.length})
                  </span>
                </div>

                {loading ? (
                  <div className="text-secondary py-3">Loading zones...</div>
                ) : zones.length === 0 ? (
                  <div className="text-secondary py-3">
                    {!hasActiveFilters
                      ? 'No zones have been added yet.'
                      : 'No zones found for the selected filters.'}
                  </div>
                ) : (
                  <div className="table-responsive">
                    <table className="table align-middle">
                      <thead>
                        <tr>
                          <th>Sr. No.</th>
                          <th>Zone</th>
                          <th>Brand</th>
                          <th>Company</th>
                          <th>Group</th>
                          <th>Status</th>
                          <th>Edit</th>
                          <th>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {zones.map((zone, index) => (
                          <tr key={zone.zoneId}>
                            <td>{index + 1}</td>
                            <td>{zone.zoneName}</td>
                            <td>{zone.brandName}</td>
                            <td>{zone.companyName}</td>
                            <td>{zone.groupName}</td>
                            <td>
                              <span
                                className={`status-badge ${zone.active ? 'active' : 'inactive'}`}
                              >
                                {zone.active ? 'ACTIVE' : 'INACTIVE'}
                              </span>
                            </td>
                            <td>
                              <button
                                className="btn btn-sm btn-outline-primary"
                                onClick={() => openEditForm(zone)}
                                type="button"
                              >
                                <Pencil size={14} className="me-1" />Edit
                              </button>
                            </td>
                            <td>
                              {zone.active ? (
                                <button
                                  className="btn btn-sm btn-outline-danger"
                                  onClick={() => requestDeactivate(zone)}
                                  type="button"
                                >
                                  <Ban size={14} className="me-1" />Deactivate
                                </button>
                              ) : (
                                <button
                                  className="btn btn-sm btn-outline-success"
                                  onClick={() => requestActivate(zone)}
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

              <aside className="chain-filter-panel" aria-label="Filter by Chain/Company">
                <div className="chain-filter-header">
                  <div className="d-flex align-items-center gap-2">
                    <Building2 size={17} aria-hidden="true" />
                    <h2 className="mb-0">Filter by Company</h2>
                  </div>
                </div>
                <div className={`chain-filter-list${mobileFiltersOpen ? ' open' : ''}`}>
                  <button
                    className={`chain-filter-item${selectedChainId === 'ALL' ? ' active' : ''}`}
                    onClick={() => handleSelectChainFilter('ALL')}
                    type="button"
                  >
                    All Chains
                  </button>
                  {filterChains.length === 0 ? (
                    <p className="text-secondary small px-2 py-1 mb-0">No chains available.</p>
                  ) : (
                    filterChains.map((chain) => (
                      <button
                        className={`chain-filter-item${
                          String(selectedChainId) === String(chain.chainId) ? ' active' : ''
                        }`}
                        key={chain.chainId}
                        onClick={() => handleSelectChainFilter(String(chain.chainId))}
                        type="button"
                      >
                        <span>{chain.companyName}</span>
                        {!chain.active && <small className="text-secondary ms-1">(Inactive)</small>}
                      </button>
                    ))
                  )}
                </div>
              </aside>

              <aside className="chain-filter-panel" aria-label="Filter by Brand">
                <div className="chain-filter-header">
                  <div className="d-flex align-items-center gap-2">
                    <Tags size={17} aria-hidden="true" />
                    <h2 className="mb-0">Filter by Brand</h2>
                  </div>
                </div>
                <div className={`chain-filter-list${mobileFiltersOpen ? ' open' : ''}`}>
                  <button
                    className={`chain-filter-item${selectedBrandId === 'ALL' ? ' active' : ''}`}
                    onClick={() => handleSelectBrandFilter('ALL')}
                    type="button"
                  >
                    All Brands
                  </button>
                  {filterBrands.length === 0 ? (
                    <p className="text-secondary small px-2 py-1 mb-0">No brands available.</p>
                  ) : (
                    filterBrands.map((brand) => (
                      <button
                        className={`chain-filter-item${
                          String(selectedBrandId) === String(brand.brandId) ? ' active' : ''
                        }`}
                        key={brand.brandId}
                        onClick={() => handleSelectBrandFilter(String(brand.brandId))}
                        type="button"
                      >
                        <span>{brand.brandName}</span>
                        {!brand.active && <small className="text-secondary ms-1">(Inactive)</small>}
                      </button>
                    ))
                  )}
                </div>
              </aside>
            </div>
          </div>
        </div>
      </div>

      {zoneToDeactivate && (
        <div
          aria-labelledby="deactivate-zone-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="deactivate-zone-title">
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
                  <strong>{zoneToDeactivate.zoneName}</strong> under{' '}
                  <strong>{zoneToDeactivate.brandName}</strong>?
                </p>
                <p className="text-secondary small mb-0">
                  The zone record will remain in the database with INACTIVE status and can be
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

      {zoneToActivate && (
        <div
          aria-labelledby="activate-zone-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="activate-zone-title">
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
                  <strong>{zoneToActivate.zoneName}</strong> under{' '}
                  <strong>{zoneToActivate.brandName}</strong>?
                </p>
                <p className="text-secondary small mb-0">
                  The zone record will be marked ACTIVE again.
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

export default ManageZones
