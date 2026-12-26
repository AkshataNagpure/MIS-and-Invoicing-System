import { Navigate, useLocation } from 'react-router-dom'
import useAuth from './useAuth.js'

function ProtectedRoute({ children, requiredRole }) {
  const { isAuthenticated, user } = useAuth()
  const location = useLocation()

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (
    requiredRole
    && user.role !== requiredRole
    && !(requiredRole === 'SALES_PERSON' && user.role === 'ADMIN')
  ) {
    return <Navigate to="/unauthorized" replace />
  }

  return children
}

export default ProtectedRoute
