import { renderHook, act } from '@testing-library/react'
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { useCountdown } from '../useCountdown'

describe('useCountdown', () => {
  beforeEach(() => { vi.useFakeTimers() })
  afterEach(() => { vi.useRealTimers() })

  it('starts countdown from given value', () => {
    const { result } = renderHook(() => useCountdown())
    act(() => { result.current.start(60) })
    expect(result.current.countdown).toBe(60)
  })

  it('decrements every second', () => {
    const { result } = renderHook(() => useCountdown())
    act(() => { result.current.start(3) })
    act(() => { vi.advanceTimersByTime(1000) })
    expect(result.current.countdown).toBe(2)
  })

  it('stops at 0', () => {
    const { result } = renderHook(() => useCountdown())
    act(() => { result.current.start(1) })
    act(() => { vi.advanceTimersByTime(2000) })
    expect(result.current.countdown).toBe(0)
  })

  it('clears interval on unmount', () => {
    const clearSpy = vi.spyOn(global, 'clearInterval')
    const { result, unmount } = renderHook(() => useCountdown())
    act(() => { result.current.start(60) })
    unmount()
    expect(clearSpy).toHaveBeenCalled()
  })
})
