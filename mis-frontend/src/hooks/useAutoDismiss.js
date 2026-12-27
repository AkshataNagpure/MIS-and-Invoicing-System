import { useEffect } from 'react'

const DEFAULT_ALERT_TIMEOUT_MS = 5000

export default function useAutoDismiss(value, clearValue, delayMs = DEFAULT_ALERT_TIMEOUT_MS) {
  useEffect(() => {
    if (!value) {
      return undefined
    }
    const timer = window.setTimeout(() => {
      clearValue()
    }, delayMs)
    return () => {
      window.clearTimeout(timer)
    }
  }, [value, clearValue, delayMs])
}
