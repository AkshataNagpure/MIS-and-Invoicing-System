import { useCallback, useEffect, useState } from 'react'
import { Ban, Building2, CheckCircle2, FolderKanban, LogOut, Pencil, Plus, UserCircle2 } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import AdminSidebar from '../components/AdminSidebar.jsx'
import useAuth from '../auth/useAuth.js'
import useAutoDismiss from '../hooks/useAutoDismiss.js'
import {
  activateGroup,
  createGroup,
  deactivateGroup,
  getGroups,
  updateGroup,
} from '../api/authApi.js'

function extractErrorMessage(err, fallback) {
  return (
    err?.response?.data?.fieldErrors?.groupName ||
    err?.response?.data?.message ||
    fallback
  )
}

function ManageGroups() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()
  const [groups, setGroups] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [fieldError, setFieldError] = useState('')
  const [success, setSuccess] = useState('')
  const [formOpen, setFormOpen] = useState(false)
  const [editingGroup, setEditingGroup] = useState(null)
  const [groupName, setGroupName] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [groupToDeactivate, setGroupToDeactivate] = useState(null)
  const [deactivating, setDeactivating] = useState(false)
  const [groupToActivate, setGroupToActivate] = useState(null)
  const [activating, setActivating] = useState(false)

  const clearError = useCallback(() => setError(''), [])
  const clearSuccess = useCallback(() => setSuccess(''), [])
  useAutoDismiss(error, clearError, 5000)
  useAutoDismiss(success, clearSuccess, 5000)

  async function loadGroups() {
    setLoading(true)
    try {
      setGroups(await getGroups())
    } catch (loadError) {
      setError(extractErrorMessage(loadError, 'Could not load groups.'))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    let cancelled = false
    getGroups()
      .then((groupData) => {
        if (!cancelled) setGroups(groupData)
      })
      .catch((loadError) => {
        if (!cancelled) {
          setError(extractErrorMessage(loadError, 'Could not load groups.'))
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  function openAddForm() {
    setEditingGroup(null)
    setGroupName('')
    setError('')
    setFieldError('')
    setSuccess('')
    setFormOpen(true)
  }

  function openEditForm(group) {
    setEditingGroup(group)
    setGroupName(group.groupName)
    setError('')
    setFieldError('')
    setSuccess('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingGroup(null)
    setGroupName('')
    setFieldError('')
  }

  async function saveGroup(event) {
    event.preventDefault()
    setError('')
    setFieldError('')
    setSuccess('')
    const trimmedName = groupName.trim()
    if (!trimmedName) {
      setFieldError('Group name is required.')
      setError('Group name is required.')
      return
    }
    setSubmitting(true)
    try {
      if (editingGroup) {
        await updateGroup(editingGroup.groupId, trimmedName)
        setSuccess('Group updated successfully.')
      } else {
        await createGroup(trimmedName)
        setSuccess('Group created successfully.')
      }
      closeForm()
      await loadGroups()
      navigate('/admin/groups', { replace: true })
    } catch (saveError) {
      const message = extractErrorMessage(saveError, 'Could not save the group.')
      setFieldError(message)
      setError(message)
    } finally {
      setSubmitting(false)
    }
  }

  function requestDeactivate(group) {
    setError('')
    setSuccess('')
    setGroupToDeactivate(group)
  }

  function cancelDeactivate() {
    if (deactivating) return
    setGroupToDeactivate(null)
  }

  async function confirmDeactivate() {
    if (!groupToDeactivate) return
    setError('')
    setSuccess('')
    setDeactivating(true)
    try {
      await deactivateGroup(groupToDeactivate.groupId)
      setGroupToDeactivate(null)
      setSuccess('Group deactivated successfully.')
      await loadGroups()
      navigate('/admin/groups', { replace: true })
    } catch (deactivateError) {
      setGroupToDeactivate(null)
      setError(extractErrorMessage(deactivateError, 'Could not deactivate the group.'))
    } finally {
      setDeactivating(false)
    }
  }

  function requestActivate(group) {
    setError('')
    setSuccess('')
    setGroupToActivate(group)
  }

  function cancelActivate() {
    if (activating) return
    setGroupToActivate(null)
  }

  async function confirmActivate() {
    if (!groupToActivate) return
    setError('')
    setSuccess('')
    setActivating(true)
    try {
      await activateGroup(groupToActivate.groupId)
      setGroupToActivate(null)
      setSuccess('Group activated successfully.')
      await loadGroups()
      navigate('/admin/groups', { replace: true })
    } catch (activateError) {
      setGroupToActivate(null)
      setError(extractErrorMessage(activateError, 'Could not activate the group.'))
    } finally {
      setActivating(false)
    }
  }

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  const activeCount = groups.filter((group) => group.active).length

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
              <h1>Manage Groups</h1>
              <p className="text-secondary mb-0">Manage customer groups in the system.</p>
            </div>
            <button className="btn btn-primary" onClick={openAddForm} type="button">
              <Plus size={18} className="me-2" />Add Group
            </button>
          </div>
        </header>

        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        {success && <div className="alert alert-success" role="status">{success}</div>}

        <div className="stat-grid stat-grid-2">
          <article className="stat-card">
            <FolderKanban size={22} />
            <span>Total Groups</span>
            <strong>{loading ? '-' : groups.length}</strong>
          </article>
          <article className="stat-card">
            <FolderKanban size={22} />
            <span>Active Groups</span>
            <strong>{loading ? '-' : activeCount}</strong>
          </article>
        </div>

        {formOpen && (
          <section className="dashboard-section" aria-label="Group form">
            <h2>{editingGroup ? `Edit Group (ID: ${editingGroup.groupId})` : 'Add Group'}</h2>
            <form className="row g-3" noValidate onSubmit={saveGroup}>
              <div className="col-md-8">
                <label className="form-label" htmlFor="groupName">Group Name</label>
                <input
                  autoFocus
                  className={`form-control${fieldError ? ' is-invalid' : ''}`}
                  id="groupName"
                  maxLength={255}
                  onChange={(event) => {
                    setGroupName(event.target.value)
                    if (fieldError) setFieldError('')
                  }}
                  placeholder="Enter group name"
                  value={groupName}
                />
                {fieldError && <div className="invalid-feedback">{fieldError}</div>}
              </div>
              <div className="col-12 d-flex gap-2">
                <button className="btn btn-primary" disabled={submitting} type="submit">
                  {submitting ? 'Saving...' : editingGroup ? 'Update' : 'Save'}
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
          <h2>Customer Groups</h2>
          {loading ? (
            <div className="text-secondary py-3">Loading groups...</div>
          ) : groups.length === 0 ? (
            <div className="text-secondary py-3">No groups have been created.</div>
          ) : (
            <div className="table-responsive">
              <table className="table align-middle">
                <thead>
                  <tr>
                    <th>Sr. No.</th>
                    <th>Group ID</th>
                    <th>Group Name</th>
                    <th>Status</th>
                    <th>Edit</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {groups.map((group, index) => (
                    <tr key={group.groupId}>
                      <td>{index + 1}</td>
                      <td>{group.groupId}</td>
                      <td>{group.groupName}</td>
                      <td>
                        <span className={`status-badge ${group.active ? 'active' : 'inactive'}`}>
                          {group.active ? 'ACTIVE' : 'INACTIVE'}
                        </span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline-primary"
                          onClick={() => openEditForm(group)}
                          type="button"
                        >
                          <Pencil size={15} className="me-1" />Edit
                        </button>
                      </td>
                      <td>
                        {group.active ? (
                          <button
                            className="btn btn-sm btn-outline-danger"
                            onClick={() => requestDeactivate(group)}
                            type="button"
                          >
                            <Ban size={15} className="me-1" />Deactivate
                          </button>
                        ) : (
                          <button
                            className="btn btn-sm btn-outline-success"
                            onClick={() => requestActivate(group)}
                            type="button"
                          >
                            <CheckCircle2 size={15} className="me-1" />Activate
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
      </div>

      {groupToDeactivate && (
        <div
          aria-labelledby="deactivate-group-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="deactivate-group-title">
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
                  <strong>{groupToDeactivate.groupName}</strong> (ID:{' '}
                  {groupToDeactivate.groupId})?
                </p>
                <p className="text-secondary small mb-0">
                  The record will remain in the database with INACTIVE status. Deactivation is
                  allowed only when the group is not linked to any chain, and you can activate it
                  again later from the Action column.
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
      {groupToActivate && (
        <div
          aria-labelledby="activate-group-title"
          aria-modal="true"
          className="modal d-block group-modal-backdrop"
          role="dialog"
          tabIndex={-1}
        >
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h2 className="modal-title fs-5" id="activate-group-title">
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
                  <strong>{groupToActivate.groupName}</strong> (ID:{' '}
                  {groupToActivate.groupId})?
                </p>
                <p className="text-secondary small mb-0">
                  The record will be marked ACTIVE and will be included in the Active Groups count
                  again.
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

export default ManageGroups
