import { useEffect, useState } from 'react'
import { FolderKanban, LogOut, Pencil, Plus, Trash2 } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import useAuth from '../auth/useAuth.js'
import {
  createGroup,
  deactivateGroup,
  getGroups,
  updateGroup,
} from '../api/authApi.js'

function ManageGroups() {
  const { signOut } = useAuth()
  const navigate = useNavigate()
  const [groups, setGroups] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [formOpen, setFormOpen] = useState(false)
  const [editingGroup, setEditingGroup] = useState(null)
  const [groupName, setGroupName] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function loadGroups() {
    setLoading(true)
    setError('')
    try {
      setGroups(await getGroups())
    } catch (loadError) {
      setError(loadError.response?.data?.message || 'Could not load groups.')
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
          setError(loadError.response?.data?.message || 'Could not load groups.')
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
    setSuccess('')
    setFormOpen(true)
  }

  function openEditForm(group) {
    setEditingGroup(group)
    setGroupName(group.groupName)
    setError('')
    setSuccess('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingGroup(null)
    setGroupName('')
  }

  async function saveGroup(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    if (!groupName.trim()) {
      setError('Group name is required.')
      return
    }
    setSubmitting(true)
    try {
      if (editingGroup) {
        await updateGroup(editingGroup.groupId, groupName.trim())
        setSuccess('Group updated successfully.')
      } else {
        await createGroup(groupName.trim())
        setSuccess('Group created successfully.')
      }
      closeForm()
      await loadGroups()
    } catch (saveError) {
      setError(saveError.response?.data?.message || 'Could not save the group.')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleDeactivate(group) {
    if (!window.confirm(`Deactivate "${group.groupName}"?`)) {
      return
    }
    setError('')
    setSuccess('')
    try {
      await deactivateGroup(group.groupId)
      setSuccess('Group deactivated successfully.')
      await loadGroups()
    } catch (deactivateError) {
      setError(deactivateError.response?.data?.message || 'Could not deactivate the group.')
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
          <span className="brand-icon"><FolderKanban size={22} /></span>
          <span>MIS and Invoicing System</span>
        </button>
        <button className="btn btn-outline-secondary" onClick={handleLogout} type="button">
          <LogOut size={17} className="me-2" />Logout
        </button>
      </header>

      <section className="dashboard-content">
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

        <div className="stat-grid">
          <article className="stat-card">
            <FolderKanban size={22} />
            <span>Total groups</span>
            <strong>{loading ? '-' : groups.length}</strong>
          </article>
          <article className="stat-card">
            <FolderKanban size={22} />
            <span>Active groups</span>
            <strong>{loading ? '-' : activeCount}</strong>
          </article>
        </div>

        {formOpen && (
          <section className="dashboard-section" aria-label="Group form">
            <h2>{editingGroup ? 'Edit Group' : 'Add Group'}</h2>
            <form className="row g-3" onSubmit={saveGroup}>
              <div className="col-md-8">
                <label className="form-label" htmlFor="groupName">Group Name</label>
                <input
                  className="form-control"
                  id="groupName"
                  maxLength={255}
                  onChange={(event) => setGroupName(event.target.value)}
                  required
                  value={groupName}
                />
              </div>
              <div className="col-12 d-flex gap-2">
                <button className="btn btn-primary" disabled={submitting} type="submit">
                  {submitting ? 'Saving...' : editingGroup ? 'Update' : 'Save'}
                </button>
                <button className="btn btn-outline-secondary" onClick={closeForm} type="button">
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
                    <th>Group Name</th>
                    <th>Status</th>
                    <th>Edit</th>
                    <th>Delete</th>
                  </tr>
                </thead>
                <tbody>
                  {groups.map((group, index) => (
                    <tr key={group.groupId}>
                      <td>{index + 1}</td>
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
                        <button
                          className="btn btn-sm btn-outline-danger"
                          disabled={!group.active}
                          onClick={() => handleDeactivate(group)}
                          type="button"
                        >
                          <Trash2 size={15} className="me-1" />Deactivate
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </section>
    </main>
  )
}

export default ManageGroups
