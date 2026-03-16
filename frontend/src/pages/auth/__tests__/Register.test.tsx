import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import Register from '../Register'

vi.mock('@/api/auth', () => ({
  authApi: { register: vi.fn(), sendSmsCode: vi.fn() },
}))

vi.mock('@/stores/userStore', () => ({
  useUserStore: vi.fn((sel) => sel({ token: null, setToken: vi.fn(), logout: vi.fn() })),
}))

describe('Register', () => {
  it('renders registration form fields', () => {
    render(<MemoryRouter><Register /></MemoryRouter>)
    expect(screen.getByText('用户注册')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('手机号')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('真实姓名')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('身份证号')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('密码')).toBeInTheDocument()
  })

  it('renders login link', () => {
    render(<MemoryRouter><Register /></MemoryRouter>)
    expect(screen.getByText('立即登录')).toBeInTheDocument()
  })
})
