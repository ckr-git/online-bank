import { useState, useEffect, useRef, useCallback } from 'react'

export function useCountdown() {
  const [countdown, setCountdown] = useState(0)
  const timerRef = useRef<ReturnType<typeof setInterval> | null>(null)

  const clear = useCallback(() => {
    if (timerRef.current) {
      clearInterval(timerRef.current)
      timerRef.current = null
    }
  }, [])

  const start = useCallback((seconds: number) => {
    clear()
    setCountdown(seconds)
    timerRef.current = setInterval(() => {
      setCountdown((c) => {
        if (c <= 1) {
          clear()
          return 0
        }
        return c - 1
      })
    }, 1000)
  }, [clear])

  useEffect(() => clear, [clear])

  return { countdown, start }
}
