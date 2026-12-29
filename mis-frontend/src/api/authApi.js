import axios from 'axios'

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

let accessToken = null

apiClient.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }
  return config
})

export async function registerUser(registration) {
  const response = await apiClient.post('/auth/register', registration)
  return response.data
}

export async function loginUser(credentials) {
  const response = await apiClient.post('/auth/login', credentials)
  accessToken = response.data.token
  return response.data
}

export async function requestPasswordReset(email) {
  const response = await apiClient.post('/auth/forgot-password', { email })
  return response.data
}

export async function resetPassword(resetRequest) {
  const response = await apiClient.post('/auth/reset-password', resetRequest)
  return response.data
}

export async function verifyEmail(token) {
  const response = await apiClient.post('/auth/verify-email', { token })
  return response.data
}

export async function resendEmailVerification(email) {
  const response = await apiClient.post('/auth/resend-verification', { email })
  return response.data
}

export async function getAdminDashboard() {
  const response = await apiClient.get('/admin/dashboard')
  return response.data
}

export async function getAdminUsers() {
  const response = await apiClient.get('/admin/users')
  return response.data
}

export async function updateUserStatus(userId, status) {
  const response = await apiClient.patch(`/admin/users/${userId}/status`, { status })
  return response.data
}

export async function getGroups() {
  const response = await apiClient.get('/groups')
  return response.data
}

export async function createGroup(groupName) {
  const response = await apiClient.post('/groups', { groupName })
  return response.data
}

export async function updateGroup(groupId, groupName) {
  const response = await apiClient.put(`/groups/${groupId}`, { groupName })
  return response.data
}

export async function deactivateGroup(groupId) {
  const response = await apiClient.patch(`/groups/${groupId}/deactivate`)
  return response.data
}

export async function activateGroup(groupId) {
  const response = await apiClient.patch(`/groups/${groupId}/activate`)
  return response.data
}

export async function getChains(groupId) {
  const params = groupId ? { groupId } : undefined
  const response = await apiClient.get('/admin/chains', { params })
  return response.data
}

export async function getChainSummary() {
  const response = await apiClient.get('/admin/chains/summary')
  return response.data
}

export async function getChainGroupOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/chains/groups', {
    params: { activeOnly },
  })
  return response.data
}

export async function getChainById(chainId) {
  const response = await apiClient.get(`/admin/chains/${chainId}`)
  return response.data
}

export async function createChain(payload) {
  const response = await apiClient.post('/admin/chains', payload)
  return response.data
}

export async function updateChain(chainId, payload) {
  const response = await apiClient.put(`/admin/chains/${chainId}`, payload)
  return response.data
}

export async function deactivateChain(chainId) {
  const response = await apiClient.patch(`/admin/chains/${chainId}/deactivate`)
  return response.data
}

export async function activateChain(chainId) {
  const response = await apiClient.patch(`/admin/chains/${chainId}/activate`)
  return response.data
}

export async function getBrands({ chainId, groupId } = {}) {
  const params = {}
  if (chainId) params.chainId = chainId
  if (groupId) params.groupId = groupId
  const response = await apiClient.get('/admin/brands', {
    params: Object.keys(params).length > 0 ? params : undefined,
  })
  return response.data
}

export async function getBrandSummary() {
  const response = await apiClient.get('/admin/brands/summary')
  return response.data
}

export async function getBrandCompanyOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/brands/companies', {
    params: { activeOnly },
  })
  return response.data
}

export async function getBrandGroupOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/brands/groups', {
    params: { activeOnly },
  })
  return response.data
}

export async function getBrandById(brandId) {
  const response = await apiClient.get(`/admin/brands/${brandId}`)
  return response.data
}

export async function createBrand(payload) {
  const response = await apiClient.post('/admin/brands', payload)
  return response.data
}

export async function updateBrand(brandId, payload) {
  const response = await apiClient.put(`/admin/brands/${brandId}`, payload)
  return response.data
}

export async function deactivateBrand(brandId) {
  const response = await apiClient.patch(`/admin/brands/${brandId}/deactivate`)
  return response.data
}

export async function activateBrand(brandId) {
  const response = await apiClient.patch(`/admin/brands/${brandId}/activate`)
  return response.data
}

export async function getZones({ groupId, chainId, brandId } = {}) {
  const params = {}
  if (groupId) params.groupId = groupId
  if (chainId) params.chainId = chainId
  if (brandId) params.brandId = brandId
  const response = await apiClient.get('/admin/zones', {
    params: Object.keys(params).length > 0 ? params : undefined,
  })
  return response.data
}

export async function getZoneSummary() {
  const response = await apiClient.get('/admin/zones/summary')
  return response.data
}

export async function getZoneBrandOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/zones/brands', {
    params: { activeOnly },
  })
  return response.data
}

export async function getZoneChainOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/zones/chains', {
    params: { activeOnly },
  })
  return response.data
}

export async function getZoneGroupOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/zones/groups', {
    params: { activeOnly },
  })
  return response.data
}

export async function getZoneById(zoneId) {
  const response = await apiClient.get(`/admin/zones/${zoneId}`)
  return response.data
}

export async function createZone(payload) {
  const response = await apiClient.post('/admin/zones', payload)
  return response.data
}

export async function updateZone(zoneId, payload) {
  const response = await apiClient.put(`/admin/zones/${zoneId}`, payload)
  return response.data
}

export async function deactivateZone(zoneId) {
  const response = await apiClient.patch(`/admin/zones/${zoneId}/deactivate`)
  return response.data
}

export async function activateZone(zoneId) {
  const response = await apiClient.patch(`/admin/zones/${zoneId}/activate`)
  return response.data
}

export async function getEstimates({ groupId, brandName, status } = {}) {
  const params = {}
  if (groupId) params.groupId = groupId
  if (brandName) params.brandName = brandName
  if (status && status !== 'ALL') params.status = status
  const response = await apiClient.get('/admin/estimates', {
    params: Object.keys(params).length > 0 ? params : undefined,
  })
  return response.data
}

export async function getEstimateSummary() {
  const response = await apiClient.get('/admin/estimates/summary')
  return response.data
}

export async function getEstimateGroupOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/estimates/groups', {
    params: { activeOnly },
  })
  return response.data
}

export async function getEstimateChainOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/estimates/chains', {
    params: { activeOnly },
  })
  return response.data
}

export async function getEstimateBrandOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/estimates/brands', {
    params: { activeOnly },
  })
  return response.data
}

export async function getEstimateZoneOptions(activeOnly = false) {
  const response = await apiClient.get('/admin/estimates/zones', {
    params: { activeOnly },
  })
  return response.data
}

export async function getEstimateById(estimatedId) {
  const response = await apiClient.get(`/admin/estimates/${estimatedId}`)
  return response.data
}

export async function createEstimate(payload) {
  const response = await apiClient.post('/admin/estimates', payload)
  return response.data
}

export async function updateEstimate(estimatedId, payload) {
  const response = await apiClient.put(`/admin/estimates/${estimatedId}`, payload)
  return response.data
}

export async function deactivateEstimate(estimatedId) {
  const response = await apiClient.patch(`/admin/estimates/${estimatedId}/deactivate`)
  return response.data
}

export async function activateEstimate(estimatedId) {
  const response = await apiClient.patch(`/admin/estimates/${estimatedId}/activate`)
  return response.data
}

export async function getInvoices() {
  const response = await apiClient.get('/admin/invoices')
  return response.data
}

export async function getInvoiceSummary() {
  const response = await apiClient.get('/admin/invoices/summary')
  return response.data
}

export async function searchInvoices(query) {
  const params = query && query.trim() ? { query: query.trim() } : undefined
  const response = await apiClient.get('/admin/invoices/search', { params })
  return response.data
}

export async function getInvoiceEstimateDetails(estimatedId) {
  const response = await apiClient.get(`/admin/invoices/estimate/${estimatedId}`)
  return response.data
}

export async function recordInvoicePayment(estimatedId, amountPaid) {
  const response = await apiClient.post(`/admin/invoices/estimate/${estimatedId}/payments`, {
    amountPaid,
  })
  return response.data
}

export async function getInvoiceById(id) {
  const response = await apiClient.get(`/admin/invoices/${id}`)
  return response.data
}

export async function createInvoice(payload) {
  const response = await apiClient.post('/admin/invoices', payload)
  return response.data
}

export async function updateInvoiceEmail(id, emailId) {
  const response = await apiClient.put(`/admin/invoices/${id}`, { emailId })
  return response.data
}

export async function deleteInvoice(id) {
  await apiClient.delete(`/admin/invoices/${id}`)
}

export async function downloadInvoicePdf(id) {
  const response = await apiClient.get(`/admin/invoices/${id}/pdf`, {
    responseType: 'blob',
  })
  return response.data
}

export async function resendInvoiceEmail(id) {
  const response = await apiClient.post(`/admin/invoices/${id}/send-email`)
  return response.data
}

export async function getSalesProfile() {
  const response = await apiClient.get('/sales/profile')
  return response.data
}

export function getAccessToken() {
  return accessToken
}

export function clearAccessToken() {
  accessToken = null
}
