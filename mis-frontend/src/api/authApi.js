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
