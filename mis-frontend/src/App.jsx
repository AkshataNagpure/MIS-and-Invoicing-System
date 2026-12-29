import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Unauthorized from './pages/Unauthorized.jsx'
import ForgotPassword from './pages/ForgotPassword.jsx'
import ResetPassword from './pages/ResetPassword.jsx'
import VerifyEmail from './pages/VerifyEmail.jsx'
import AdminDashboard from './pages/AdminDashboard.jsx'
import SalesDashboard from './pages/SalesDashboard.jsx'
import ManageGroups from './pages/ManageGroups.jsx'
import ManageChains from './pages/ManageChains.jsx'
import ManageBrands from './pages/ManageBrands.jsx'
import ManageZones from './pages/ManageZones.jsx'
import ManageEstimates from './pages/ManageEstimates.jsx'
import ManageInvoices from './pages/ManageInvoices.jsx'
import CreateInvoice from './pages/CreateInvoice.jsx'
import UpdateInvoice from './pages/UpdateInvoice.jsx'
import ProtectedRoute from './auth/ProtectedRoute.jsx'
import NotFound from './pages/NotFound.jsx'
import AuthProvider from './auth/AuthProvider.jsx'
import './App.css'

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
          <Route path="/reset-password" element={<ResetPassword />} />
          <Route path="/verify-email" element={<VerifyEmail />} />
          <Route path="/unauthorized" element={<Unauthorized />} />
          <Route
            path="/admin/dashboard"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <AdminDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sales/dashboard"
            element={
              <ProtectedRoute requiredRole="SALES_PERSON">
                <SalesDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/groups"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <ManageGroups />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/chains"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <ManageChains />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/brands"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <ManageBrands />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/zones"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <ManageZones />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/estimates"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <ManageEstimates />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/invoices"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <ManageInvoices />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/invoices/create/:estimatedId"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <CreateInvoice />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/invoices/:id/edit"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <UpdateInvoice />
              </ProtectedRoute>
            }
          />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
