import { describe, it, expect, beforeEach } from 'vitest'
import { useUserStore } from '../userStore'

describe('userStore', () => {
  beforeEach(() => {
    localStorage.clear()
    useUserStore.setState({ token: null })
  })

  it('setToken stores to localStorage', () => {
    useUserStore.getState().setToken('abc123')
    expect(localStorage.getItem('token')).toBe('abc123')
    expect(useUserStore.getState().token).toBe('abc123')
  })

  it('setToken(null) removes from localStorage', () => {
    localStorage.setItem('token', 'old')
    useUserStore.getState().setToken(null)
    expect(localStorage.getItem('token')).toBeNull()
    expect(useUserStore.getState().token).toBeNull()
  })

  it('logout clears token', () => {
    useUserStore.getState().setToken('abc123')
    useUserStore.getState().logout()
    expect(localStorage.getItem('token')).toBeNull()
    expect(useUserStore.getState().token).toBeNull()
  })
})
