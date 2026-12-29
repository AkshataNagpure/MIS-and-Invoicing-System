import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Ban,
  Building2,
  CheckCircle2,
  FileSpreadsheet,
  Filter,
  LogOut,
  Pencil,
  Plus,
  Receipt,
  RotateCcw,
  Tags,
  UserCircle2,
} from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  activateEstimate,
  createEstimate,
  deactivateEstimate,
  getEstimateBrandOptions,
  getEstimateById,
  getEstimateChainOptions,
  getEstimateGroupOptions,
  getEstimateSummary,
  getEstimateZoneOptions,
  getEstimates,
  updateEstimate,
} from '../api/authApi.js'

const EMPTY_FORM = {
  groupId: '',
  chainId: '',
  brandId: '',
  zoneId: '',
  service: '',
  qty: '',
  costPerUnit: '',
  deliveryDate: '',
  deliveryDetails: '',
}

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

function ManageEstimates() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const [estimates, setEstimates] = useState([])
  const [groups, setGroups] = useState([])
  const [chains, setChains] = useState([])
  const [brands, setBrands] = useState([])
  const [zones, setZones] = useState([])
  const [summary, setSummary] = useState({
    totalEstimates: 0,
    activeEstimates: 0,
    inactiveEstimates: 0,
  })

  const [selectedGroupId, setSelectedGroupId] = useState('ALL')
  const [selectedBrandName, setSelectedBrandName] = useState('ALL')
  const [selectedStatus, setSelectedStatus] = useState('ALL')
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [formOpen, setFormOpen] = useState(false)
  const [editingEstimate, setEditingEstimate] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  const [estimateToDeactivate, setEstimateToDeactivate] = useState(null)
  const [deactivating, setDeactivating] = useState(false)
  const [estimateToActivate, setEstimateToActivate] = useState(null)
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

  const buildFilterParams = (groupFilter, brandFilter, statusFilter) => ({
    groupId: groupFilter === 'ALL' ? undefined : Number(groupFilter),
    brandName: brandFilter === 'ALL' ? undefined : brandFilter,
    status: statusFilter === 'ALL' ? undefined : statusFilter,
  })

  const loadData = useCallback(
    async (
      groupFilter = selectedGroupId,
      brandFilter = selectedBrandName,
      statusFilter = selectedStatus,
    ) => {
      setLoading(true)
      try {
        const [estimateData, groupData, chainData, brandData, zoneData, summaryData] =
          await Promise.all([
            getEstimates(buildFilterParams(groupFilter, brandFilter, statusFilter)),
            getEstimateGroupOptions(false),
            getEstimateChainOptions(false),
            getEstimateBrandOptions(false),
            getEstimateZoneOptions(false),
            getEstimateSummary(),
          ])
        setEstimates(estimateData)
        setGroups(groupData)
        setChains(chainData)
        setBrands(brandData)
        setZones(zoneData)
        setSummary(summaryData)
      } catch (loadError) {
        if (!handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load estimate records.'))
        }
      } finally {
        setLoading(false)
      }
    },
    [handleAuthFailure, selectedBrandName, selectedGroupId, selectedStatus],
  )

  useEffect(() => {
    let cancelled = false
    Promise.all([
      getEstimates(buildFilterParams(selectedGroupId, selectedBrandName, selectedStatus)),
      getEstimateGroupOptions(false),
      getEstimateChainOptions(false),
      getEstimateBrandOptions(false),
      getEstimateZoneOptions(false),
      getEstimateSummary(),
    ])
      .then(([estimateData, groupData, chainData, brandData, zoneData, summaryData]) => {
        if (!cancelled) {
          setEstimates(estimateData)
          setGroups(groupData)
          setChains(chainData)
          setBrands(brandData)
          setZones(zoneData)
          setSummary(summaryData)
        }
      })
      .catch((loadError) => {
        if (!cancelled && !handleAuthFailure(loadError)) {
          setError(extractApiError(loadError, 'Could not load estimate records.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [handleAuthFailure, selectedBrandName, selectedGroupId, selectedStatus])

  const selectableGroups = useMemo(() => {
    return groups.filter(
      (group) =>
        group.active ||
        (editingEstimate && String(group.groupId) === String(editingEstimate.groupId)),
    )
  }, [editingEstimate, groups])

  const selectableChains = useMemo(() => {
    if (!form.groupId) return []
    return chains.filter(
      (chain) =>
        String(chain.groupId) === String(form.groupId) &&
        (chain.active ||
          (editingEstimate && String(chain.chainId) === String(editingEstimate.chainId))),
    )
  }, [chains, editingEstimate, form.groupId])

  const selectableBrands = useMemo(() => {
    if (!form.chainId) return []
    return brands.filter(
      (brand) =>
        String(brand.chainId) === String(form.chainId) &&
        (brand.active ||
          (editingEstimate &&
            editingEstimate.brandId != null &&
            String(brand.brandId) === String(editingEstimate.brandId))),
    )
  }, [brands, editingEstimate, form.chainId])

  const selectableZones = useMemo(() => {
    if (!form.brandId) return []
    return zones.filter(
      (zone) =>
        String(zone.brandId) === String(form.brandId) &&
        (zone.active ||
          (editingEstimate &&
            editingEstimate.zoneId != null &&
            String(zone.zoneId) === String(editingEstimate.zoneId))),
    )
  }, [editingEstimate, form.brandId, zones])

  const filterBrandNames = useMemo(() => {
    const namesByKey = new Map()
    brands.forEach((brand) => {
      if (selectedGroupId !== 'ALL' && String(brand.groupId) !== String(selectedGroupId)) {
        return
      }
      const key = brand.brandName.toLowerCase()
      if (!namesByKey.has(key)) {
        namesByKey.set(key, brand.brandName)
      }
    })
    return Array.from(namesByKey.values()).sort((a, b) => a.localeCompare(b))
  }, [brands, selectedGroupId])

  const computedTotalAmount = useMemo(() => {
    const quantity = Number(form.qty)
    const unitCost = Number(form.costPerUnit)
    if (!Number.isFinite(quantity) || quantity <= 0 || !Number.isFinite(unitCost) || unitCost <= 0) {
      return 0
    }
    return Math.round(quantity * unitCost * 100) / 100
  }, [form.costPerUnit, form.qty])

  function handleSelectGroupFilter(groupIdValue) {
    setLoading(true)
    setError('')
    setSelectedGroupId(groupIdValue)
    if (groupIdValue !== 'ALL' && selectedBrandName !== 'ALL') {
      const stillValid = brands.some(
        (brand) =>
          String(brand.groupId) === String(groupIdValue) &&
          brand.brandName.toLowerCase() === selectedBrandName.toLowerCase(),
      )
      if (!stillValid) {
        setSelectedBrandName('ALL')
      }
    }
    setMobileFiltersOpen(false)
  }

  function handleSelectBrandFilter(brandNameValue) {
    setLoading(true)
    setError('')
    setSelectedBrandName(brandNameValue)
    setMobileFiltersOpen(false)
  }

  function handleSelectStatusFilter(statusValue) {
    setLoading(true)
    setError('')
    setSelectedStatus(statusValue)
    setMobileFiltersOpen(false)
  }

  function handleClearFilters() {
    setLoading(true)
    setError('')
    setSelectedGroupId('ALL')
    setSelectedBrandName('ALL')
    setSelectedStatus('ALL')
    setMobileFiltersOpen(false)
  }

  function openAddForm() {
    setEditingEstimate(null)
    setForm(EMPTY_FORM)
    setFieldErrors({})
    setError('')
    setSuccess('')
    setFormOpen(true)
  }

  async function openEditForm(estimate) {
    setError('')
    setSuccess('')
    setFieldErrors({})
    try {
      const latest = await getEstimateById(estimate.estimatedId)
      setEditingEstimate(latest)
      setForm({
        groupId: latest.groupId != null ? String(latest.groupId) : '',
        chainId: latest.chainId != null ? String(latest.chainId) : '',
        brandId: latest.brandId != null ? String(latest.brandId) : '',
        zoneId: latest.zoneId != null ? String(latest.zoneId) : '',
        service: latest.service || '',
        qty: latest.qty != null ? String(latest.qty) : '',
        costPerUnit: latest.costPerUnit != null ? String(latest.costPerUnit) : '',
        deliveryDate: latest.deliveryDate || '',
        deliveryDetails: latest.deliveryDetails || '',
      })
      setFormOpen(true)
    } catch (fetchError) {
      if (!handleAuthFailure(fetchError)) {
        setError(extractApiError(fetchError, 'Could not load estimate details.'))
      }
    }
  }

  function closeForm() {
    if (submitting) return
    setFormOpen(false)
    setEditingEstimate(null)
    setForm(EMPTY_FORM)
    setFieldErrors({})
  }

  function clearFieldError(field) {
    if (fieldErrors[field]) {
      setFieldErrors((current) => ({ ...current, [field]: '' }))
    }
  }

  function handleGroupChange(groupIdValue) {
    setForm((current) => ({
      ...current,
      groupId: groupIdValue,
      chainId: '',
      brandId: '',
      zoneId: '',
    }))
    setFieldErrors((current) => ({
      ...current,
      groupId: '',
      chainId: '',
      brandId: '',
      zoneId: '',
    }))
  }

  function handleChainChange(chainIdValue) {
    setForm((current) => ({
      ...current,
      chainId: chainIdValue,
      brandId: '',
      zoneId: '',
    }))
    setFieldErrors((current) => ({
      ...current,
      chainId: '',
      brandId: '',
      zoneId: '',
    }))
  }

  function handleBrandChange(brandIdValue) {
    setForm((current) => ({
      ...current,
      brandId: brandIdValue,
      zoneId: '',
    }))
    setFieldErrors((current) => ({
      ...current,
      brandId: '',
      zoneId: '',
    }))
  }

  function handleFieldChange(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
    clearFieldError(field)
  }

  function validateForm() {
    const nextErrors = {}
    const trimmedService = form.service.trim()
    const trimmedDetails = form.deliveryDetails.trim()
    const parsedQty = Number(form.qty)
    const parsedCost = Number(form.costPerUnit)

    if (!form.groupId) {
      nextErrors.groupId = 'Please select a group.'
    }
    if (!form.chainId) {
      nextErrors.chainId = 'Please select a chain/company.'
    }
    if (!form.brandId) {
      nextErrors.brandId = 'Please select a brand.'
    }
    if (!form.zoneId) {
      nextErrors.zoneId = 'Please select a zone.'
    }
    if (!trimmedService) {
      nextErrors.service = 'Service provided is required.'
    } else if (trimmedService.length > 100) {
      nextErrors.service = 'Service provided must not exceed 100 characters.'
    }
    if (!form.qty || !Number.isInteger(parsedQty) || parsedQty < 1) {
      nextErrors.qty = 'Total quantity must be a positive whole number.'
    }
    if (!form.costPerUnit || !Number.isFinite(parsedCost) || parsedCost <= 0) {
      nextErrors.costPerUnit = 'Cost per quantity must be greater than zero.'
    }
    if (!form.deliveryDate) {
      nextErrors.deliveryDate = 'Expected delivery date is required.'
    }
    if (trimmedDetails.length > 500) {
      nextErrors.deliveryDetails = 'Other delivery details must not exceed 500 characters.'
    }

    return { nextErrors, trimmedService, trimmedDetails, parsedQty, parsedCost }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (submitting) return
    setError('')
    setSuccess('')

    const { nextErrors, trimmedService, trimmedDetails, parsedQty, parsedCost } = validateForm()
    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors)
      setError(Object.values(nextErrors)[0])
      return
    }

    const payload = {
      groupId: Number(form.groupId),
      chainId: Number(form.chainId),
      brandId: Number(form.brandId),
      zoneId: Number(form.zoneId),
      service: trimmedService,
      qty: parsedQty,
      costPerUnit: parsedCost,
      deliveryDate: form.deliveryDate,
      deliveryDetails: trimmedDetails || null,
    }

    setSubmitting(true)
    try {
      if (editingEstimate) {
        await updateEstimate(editingEstimate.estimatedId, payload)
        setSuccess('Estimate updated successfully.')
      } else {
        await createEstimate(payload)
        setSuccess('Estimate created and saved successfully.')
      }
      setFormOpen(false)
      setEditingEstimate(null)
      setForm(EMPTY_FORM)
      setFieldErrors({})
      await loadData(selectedGroupId, selectedBrandName, selectedStatus)
      navigate('/admin/estimates', { replace: true })
    } catch (saveError) {
      if (!handleAuthFailure(saveError)) {
        const responseData = saveError.response?.data
        if (responseData?.fieldErrors && Object.keys(responseData.fieldErrors).length > 0) {
          setFieldErrors(responseData.fieldErrors)
        }
        setError(extractApiError(saveError, 'Could not save estimate details.'))
      }
    } finally {
      setSubmitting(false)
    }
  }

  function requestDeactivate(estimate) {
    setError('')
    setSuccess('')
    setEstimateToDeactivate(estimate)
  }

  function cancelDeactivate() {
    if (deactivating) return
    setEstimateToDeactivate(null)
  }

  async function confirmDeactivate() {
    if (!estimateToDeactivate) return
    setError('')
    setSuccess('')
    setDeactivating(true)
    try {
      await deactivateEstimate(estimateToDeactivate.estimatedId)
      setEstimateToDeactivate(null)
      setSuccess('Estimate deactivated successfully.')
      await loadData(selectedGroupId, selectedBrandName, selectedStatus)
      navigate('/admin/estimates', { replace: true })
    } catch (deactivateError) {
      setEstimateToDeactivate(null)
      if (!handleAuthFailure(deactivateError)) {
        setError(extractApiError(deactivateError, 'Could not deactivate the estimate.'))
      }
    } finally {
      setDeactivating(false)
    }
  }

  function requestActivate(estimate) {
    setError('')
    setSuccess('')
    setEstimateToActivate(estimate)
  }

  function cancelActivate() {
    if (activating) return
    setEstimateToActivate(null)
  }

  async function confirmActivate() {
    if (!estimateToActivate) return
    setError('')
    setSuccess('')
    setActivating(true)
    try {
      await activateEstimate(estimateToActivate.estimatedId)
      setEstimateToActivate(null)
      setSuccess('Estimate activated successfully.')
      await loadData(selectedGroupId, selectedBrandName, selectedStatus)
      navigate('/admin/estimates', { replace: true })
    } catch (activateError) {
      setEstimateToActivate(null)
      if (!handleAuthFailure(activateError)) {
        setError(extractApiError(activateError, 'Could not activate the estimate.'))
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
    selectedGroupId !== 'ALL' || selectedBrandName !== 'ALL' || selectedStatus !== 'ALL'

  const activeFilterSummary = useMemo(() => {
    const parts = []
    if (selectedGroupId !== 'ALL') {
      const groupName =
        groups.find((group) => String(group.groupId) === String(selectedGroupId))?.groupName ||
        'Selected Group'
      parts.push(`Group: ${groupName}`)
    }
    if (selectedBrandName !== 'ALL') {
      parts.push(`Brand: ${selectedBrandName}`)
    }
    if (selectedStatus !== 'ALL') {
      parts.push(`Status: ${selectedStatus}`)
    }
    return parts.length > 0 ? parts.join(' • ') : 'All Estimates'
  }, [groups, selectedBrandName, selectedGroupId, selectedStatus])

  const hasActiveZones = zones.some((zone) => zone.active)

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
                <h1>Manage Estimate</h1>
                <p className="text-secondary mb-0">
                  Create and manage estimates linked to groups, chains, brands, and zones.
                </p>
              </div>
              <button className="btn btn-primary" onClick={openAddForm} type="button">
                <Plus size={18} className="me-2" />Create Estimate
              </button>
            </div>
          </header>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}

          <div className="stat-grid">
            <article className="stat-card">
              <FileSpreadsheet size={22} aria-hidden="true" />
              <span>Total Estimates</span>
              <strong>{loading && summary.totalEstimates === 0 ? '-' : summary.totalEstimates}</strong>
            </article>
            <article className="stat-card">
              <CheckCircle2 size={22} aria-hidden="true" />
              <span>Active Estimates</span>
              <strong>{loading && summary.activeEstimates === 0 ? '-' : summary.activeEstimates}</strong>
            </article>
            <article className="stat-card">
              <Ban size={22} aria-hidden="true" />
              <span>Inactive Estimates</span>
              <strong>{loading && summary.inactiveEstimates === 0 ? '-' : summary.inactiveEstimates}</strong>
            </article>
          </div>

          <div className="chain-content-grid">
            <div className="chain-primary-column">
              {formOpen && (
                <section className="dashboard-section" aria-label="Estimate form">
                  <h2>
                    {editingEstimate
                      ? `Edit Estimate (ID: ${editingEstimate.estimatedId})`
                      : 'Create Estimate'}
                  </h2>
                  {!editingEstimate && !hasActiveZones && (
                    <div className="alert alert-warning" role="alert">
                      No active zones are available. Please ensure an active Group, Chain, Brand,
                      and Zone exist in{' '}
                      <button
                        className="btn btn-link p-0 align-baseline"
                        onClick={() => navigate('/admin/zones')}
                        type="button"
                      >
                        Manage SubZones
                      </button>{' '}
                      before creating an estimate.
                    </div>
                  )}
                  <form className="row g-3" noValidate onSubmit={handleSubmit}>
                    <div className="col-md-6">
                      <label className="form-label" htmlFor="estimateGroupId">
                        Select Group <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.groupId ? ' is-invalid' : ''}`}
                        id="estimateGroupId"
                        onChange={(event) => handleGroupChange(event.target.value)}
                        value={form.groupId}
                      >
                        <option value="">-- Select Group --</option>
                        {selectableGroups.map((group) => (
                          <option key={group.groupId} value={String(group.groupId)}>
                            {group.groupName}
                            {!group.active ? ' (Inactive — current)' : ''}
                          </option>
                        ))}
                      </select>
                      {fieldErrors.groupId && (
                        <div className="invalid-feedback">{fieldErrors.groupId}</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="estimateChainId">
                        Select Chain ID or Company Name <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.chainId ? ' is-invalid' : ''}`}
                        disabled={!form.groupId}
                        id="estimateChainId"
                        onChange={(event) => handleChainChange(event.target.value)}
                        value={form.chainId}
                      >
                        <option value="">
                          {form.groupId ? '-- Select Chain / Company --' : '-- Select Group first --'}
                        </option>
                        {selectableChains.map((chain) => (
                          <option key={chain.chainId} value={String(chain.chainId)}>
                            #{chain.chainId} — {chain.companyName}
                            {!chain.active ? ' (Inactive — current)' : ''}
                          </option>
                        ))}
                      </select>
                      {fieldErrors.chainId && (
                        <div className="invalid-feedback">{fieldErrors.chainId}</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="estimateBrandId">
                        Select Brand <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.brandId ? ' is-invalid' : ''}`}
                        disabled={!form.chainId}
                        id="estimateBrandId"
                        onChange={(event) => handleBrandChange(event.target.value)}
                        value={form.brandId}
                      >
                        <option value="">
                          {form.chainId ? '-- Select Brand --' : '-- Select Chain first --'}
                        </option>
                        {selectableBrands.map((brand) => (
                          <option key={brand.brandId} value={String(brand.brandId)}>
                            {brand.brandName}
                            {!brand.active ? ' (Inactive — current)' : ''}
                          </option>
                        ))}
                      </select>
                      {fieldErrors.brandId && (
                        <div className="invalid-feedback">{fieldErrors.brandId}</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="estimateZoneId">
                        Select Zone <span className="text-danger">*</span>
                      </label>
                      <select
                        className={`form-select${fieldErrors.zoneId ? ' is-invalid' : ''}`}
                        disabled={!form.brandId}
                        id="estimateZoneId"
                        onChange={(event) => handleFieldChange('zoneId', event.target.value)}
                        value={form.zoneId}
                      >
                        <option value="">
                          {form.brandId ? '-- Select Zone --' : '-- Select Brand first --'}
                        </option>
                        {selectableZones.map((zone) => (
                          <option key={zone.zoneId} value={String(zone.zoneId)}>
                            {zone.zoneName}
                            {!zone.active ? ' (Inactive — current)' : ''}
                          </option>
                        ))}
                      </select>
                      {fieldErrors.zoneId && (
                        <div className="invalid-feedback">{fieldErrors.zoneId}</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="estimateService">
                        Service Provided <span className="text-danger">*</span>
                      </label>
                      <input
                        className={`form-control${fieldErrors.service ? ' is-invalid' : ''}`}
                        id="estimateService"
                        maxLength={100}
                        onChange={(event) => handleFieldChange('service', event.target.value)}
                        placeholder="Enter service provided"
                        value={form.service}
                      />
                      {fieldErrors.service && (
                        <div className="invalid-feedback">{fieldErrors.service}</div>
                      )}
                    </div>

                    <div className="col-md-6">
                      <label className="form-label" htmlFor="estimateDeliveryDate">
                        Expected Delivery Date <span className="text-danger">*</span>
                      </label>
                      <input
                        className={`form-control${fieldErrors.deliveryDate ? ' is-invalid' : ''}`}
                        id="estimateDeliveryDate"
                        onChange={(event) => handleFieldChange('deliveryDate', event.target.value)}
                        type="date"
                        value={form.deliveryDate}
                      />
                      {fieldErrors.deliveryDate && (
                        <div className="invalid-feedback">{fieldErrors.deliveryDate}</div>
                      )}
                    </div>

                    <div className="col-md-4">
                      <label className="form-label" htmlFor="estimateQty">
                        Total Quantity <span className="text-danger">*</span>
                      </label>
                      <input
                        className={`form-control${fieldErrors.qty ? ' is-invalid' : ''}`}
                        id="estimateQty"
                        min={1}
                        onChange={(event) => handleFieldChange('qty', event.target.value)}
                        placeholder="e.g. 10"
                        step={1}
                        type="number"
                        value={form.qty}
                      />
                      {fieldErrors.qty && (
                        <div className="invalid-feedback">{fieldErrors.qty}</div>
                      )}
                    </div>

                    <div className="col-md-4">
                      <label className="form-label" htmlFor="estimateCostPerUnit">
                        Cost Per Quantity (Rs) <span className="text-danger">*</span>
                      </label>
                      <input
                        className={`form-control${fieldErrors.costPerUnit ? ' is-invalid' : ''}`}
                        id="estimateCostPerUnit"
                        min="0.01"
                        onChange={(event) => handleFieldChange('costPerUnit', event.target.value)}
                        placeholder="e.g. 500"
                        step="0.01"
                        type="number"
                        value={form.costPerUnit}
                      />
                      {fieldErrors.costPerUnit && (
                        <div className="invalid-feedback">{fieldErrors.costPerUnit}</div>
                      )}
                    </div>

                    <div className="col-md-4">
                      <label className="form-label" htmlFor="estimateTotalAmount">
                        Estimated Amount in Rs
                      </label>
                      <input
                        className="form-control bg-light fw-semibold"
                        id="estimateTotalAmount"
                        readOnly
                        tabIndex={-1}
                        type="text"
                        value={formatInr(computedTotalAmount)}
                      />
                      <div className="form-text">Calculated automatically as Quantity × Cost.</div>
                    </div>

                    <div className="col-12">
                      <label className="form-label" htmlFor="estimateDeliveryDetails">
                        Other Delivery Details
                      </label>
                      <textarea
                        className={`form-control${fieldErrors.deliveryDetails ? ' is-invalid' : ''}`}
                        id="estimateDeliveryDetails"
                        maxLength={500}
                        onChange={(event) =>
                          handleFieldChange('deliveryDetails', event.target.value)
                        }
                        placeholder="Optional delivery instructions or notes"
                        rows={3}
                        value={form.deliveryDetails}
                      />
                      {fieldErrors.deliveryDetails ? (
                        <div className="invalid-feedback">{fieldErrors.deliveryDetails}</div>
                      ) : (
                        <div className="form-text">
                          {form.deliveryDetails.length}/500 characters.
                        </div>
                      )}
                    </div>

                    <div className="col-12 d-flex gap-2">
                      <button
                        className="btn btn-primary"
                        disabled={submitting || (!editingEstimate && !hasActiveZones)}
                        type="submit"
                      >
                        {submitting
                          ? 'Saving...'
                          : editingEstimate
                            ? 'Update Estimate'
                            : 'Create and Save Estimate'}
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
                  <h2 className="mb-0">Estimates</h2>
                  <span className="text-secondary small">
                    Showing: <strong>{activeFilterSummary}</strong> ({estimates.length})
                  </span>
                </div>

                {loading ? (
                  <div className="text-secondary py-3">Loading estimates...</div>
                ) : estimates.length === 0 ? (
                  <div className="text-secondary py-3">
                    {!hasActiveFilters
                      ? 'No estimates have been created yet.'
                      : 'No estimates found for the selected filters.'}
                  </div>
                ) : (
                  <div className="table-responsive">
                    <table className="table align-middle">
                      <thead>
                        <tr>
                          <th>Sr. No.</th>
                          <th>Group</th>
                          <th>Chain ID</th>
                          <th>Brand</th>
                          <th>Zone</th>
                          <th>Service Details</th>
                          <th>Total Units</th>
                          <th>Price Per Unit</th>
                          <th>Total</th>
                          <th>Status</th>
                          <th>Edit</th>
                          <th>Invoice</th>
                          <th>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {estimates.map((estimate, index) => (
                          <tr key={estimate.estimatedId}>
                            <td>{index + 1}</td>
                            <td>{estimate.groupName}</td>
                            <td>{estimate.chainId}</td>
                            <td>{estimate.brandName}</td>
                            <td>{estimate.zoneName}</td>
                            <td>{estimate.service}</td>
                            <td>{estimate.qty}</td>
                            <td className="text-nowrap">{formatInr(estimate.costPerUnit)}</td>
                            <td className="text-nowrap fw-semibold">
                              {formatInr(estimate.totalCost)}
                            </td>
                            <td>
                              <span
                                className={`status-badge ${estimate.active ? 'active' : 'inactive'}`}
                              >
                                {estimate.active ? 'ACTIVE' : 'INACTIVE'}
                              </span>
                            </td>
                            <td>
                              <button
                                className="btn btn-sm btn-outline-primary"
                                onClick={() => openEditForm(estimate)}
                                type="button"
                              >
                                <Pencil size={14} className="me-1" />Edit
                              </button>
                            </td>
                            <td>
                              <button
                                className="btn btn-sm btn-outline-secondary text-nowrap"
                                disabled={!estimate.active}
                                onClick={() =>
                                  navigate(`/admin/invoices/create/${estimate.estimatedId}`)
                                }
                                title={
                                  estimate.active
                                    ? 'Generate invoice for this estimate'
                                    : 'Inactive estimates cannot be invoiced'
                                }
                                type="button"
                              >
                                <Receipt size={14} className="me-1" />Generate Invoice
                              </button>
                            </td>
                            <td>
                              {estimate.active ? (
                                <button
                                  className="btn btn-sm btn-outline-danger"
                                  onClick={() => requestDeactivate(estimate)}
                                  type="button"
                                >
                                  <Ban size={14} className="me-1" />Deactivate
                                </button>
                              ) : (
                                <button
                                  className="btn btn-sm btn-outline-success"
                                  onClick={() => requestActivate(estimate)}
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

              <aside className="chain-filter-panel" aria-label="Filter by Brand">
                <div className="chain-filter-header">
                  <div className="d-flex align-items-center gap-2">
                    <Tags size={17} aria-hidden="true" />
                    <h2 className="mb-0">Filter by Brand</h2>
                  </div>
                </div>
                <div className={`chain-filter-list${mobileFiltersOpen ? ' open' : ''}`}>
                  <button
                    className={`chain-filter-item${selectedBrandName === 'ALL' ? ' active' : ''}`}
                    onClick={() => handleSelectBrandFilter('ALL')}
                    type="button"
                  >
                    All Brands
                  </button>
                  {filterBrandNames.length === 0 ? (
                    <p className="text-secondary small px-2 py-1 mb-0">No brands available.</p>
                  ) : (
                    filterBrandNames.map((brandName) => (
                      <button
                        className={`chain-filter-item${
                          selectedBrandName.toLowerCase() === brandName.toLowerCase()
                            ? ' active'
                            : ''
                        }`}
                        key={brandName}
                        onClick={() => handleSelectBrandFilter(brandName)}
                        type="button"
                      >
                        {brandName}
                      </button>
                    ))
                  )}
                </div>
              </aside>

              <aside className="chain-filter-panel" aria-label="Filter by Status">
                <div className="chain-filter-header">
                  <div className="d-flex align-items-center gap-2">
                    <CheckCircle2 size={17} aria-hidden="true" />
                    <h2 className="mb-0">Filter by Status</h2>
                  </div>
                </div>
                <div className={`chain-filter-list${mobileFiltersOpen ? ' open' : ''}`}>
                  {['ALL', 'ACTIVE', 'INACTIVE'].map((statusOption) => (
                    <button
                      className={`chain-filter-item${
                        selectedStatus === statusOption ? ' active' : ''
                      }`}
                      key={statusOption}
                      onClick={() => handleSelectStatusFilter(statusOption)}
                      type="button"
                    >
                      {statusOption === 'ALL'
                        ? 'All Statuses'
                        : statusOption === 'ACTIVE'
                          ? 'Active'
                          : 'Inactive'}
                    </button>
                  ))}
                </div>
              </aside>
            </div>
          </div>
        </div>
      </div>

      {estimateToDeactivate && (
        <div
          aria-labelledby="deactivate-estimate-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="deactivate-estimate-title">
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
                  Are you sure you want to deactivate estimate{' '}
                  <strong>#{estimateToDeactivate.estimatedId}</strong> for{' '}
                  <strong>{estimateToDeactivate.service}</strong> (
                  {formatInr(estimateToDeactivate.totalCost)})?
                </p>
                <p className="text-secondary small mb-0">
                  The estimate record will be retained in the database with INACTIVE status and can
                  be activated again later.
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

      {estimateToActivate && (
        <div
          aria-labelledby="activate-estimate-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="activate-estimate-title">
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
                  Are you sure you want to activate estimate{' '}
                  <strong>#{estimateToActivate.estimatedId}</strong> for{' '}
                  <strong>{estimateToActivate.service}</strong> (
                  {formatInr(estimateToActivate.totalCost)})?
                </p>
                <p className="text-secondary small mb-0">
                  The existing estimate record will be marked ACTIVE again without creating a new
                  record.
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

export default ManageEstimates
