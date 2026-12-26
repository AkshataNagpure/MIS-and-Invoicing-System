import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  clearAccessToken,
  getAccessToken,
  loginUser,
} from '../api/authApi.js'
import { AuthContext } from './authContext.js'

function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [inactivityDeadline, setInactivityDeadline] = useState(null)
  const [tokenDeadline, setTokenDeadline] = useState(null)

  const inactivityMinutes = Number(
    import.meta.env.VITE_INACTIVITY_MINUTES || 15,
  )
  const inactivityMilliseconds =
    Number.isFinite(inactivityMinutes) && inactivityMinutes > 0
      ? inactivityMinutes * 60 * 1000
      : 15 * 60 * 1000

  const signIn = useCallback(async (credentials) => {
    const response = await loginUser(credentials)
    setUser(response.user)
    const now = Date.now()
    setInactivityDeadline(now + inactivityMilliseconds)
    setTokenDeadline(now + response.expiresInSeconds * 1000)
    return response
  }, [inactivityMilliseconds])

  const signOut = useCallback(() => {
    clearAccessToken()
    setUser(null)
    setInactivityDeadline(null)
    setTokenDeadline(null)
  }, [])

  useEffect(() => {
    if (!user) {
      return undefined
    }

    const resetInactivityDeadline = () => {
      setInactivityDeadline(Date.now() + inactivityMilliseconds)
    }
    const activityEvents = ['mousedown', 'keydown', 'scroll', 'touchstart']
    activityEvents.forEach((eventName) => {
      window.addEventListener(eventName, resetInactivityDeadline, { passive: true })
    })

    const inactivityTimer = window.setInterval(() => {
      const now = Date.now()
      if (
        (inactivityDeadline && now >= inactivityDeadline)
        || (tokenDeadline && now >= tokenDeadline)
      ) {
        signOut()
      }
    }, 1000)

    return () => {
      activityEvents.forEach((eventName) => {
        window.removeEventListener(eventName, resetInactivityDeadline)
      })
      window.clearInterval(inactivityTimer)
    }
  }, [inactivityDeadline, inactivityMilliseconds, signOut, tokenDeadline, user])

  const contextValue = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user && getAccessToken()),
      signIn,
      signOut,
    }),
    [signIn, signOut, user],
  )

  return <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>
}

export default AuthProvider
