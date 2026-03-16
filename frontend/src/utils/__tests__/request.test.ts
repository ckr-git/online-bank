import { describe, it, expect, beforeEach, vi } from 'vitest'
import axios from 'axios'
import request from '../request'

describe('request interceptors', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('adds Authorization header when token exists', () => {
    localStorage.setItem('token', 'test-token')
    const config = { headers: {} } as any
    const interceptor = (request.interceptors.request as any).handlers[0].fulfilled
    const result = interceptor(config)
    expect(result.headers.Authorization).toBe('Bearer test-token')
  })

  it('does not add Authorization header without token', () => {
    const config = { headers: {} } as any
    const interceptor = (request.interceptors.request as any).handlers[0].fulfilled
    const result = interceptor(config)
    expect(result.headers.Authorization).toBeUndefined()
  })
})
