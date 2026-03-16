import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import Login from '../Login'

vi.mock('@/api/auth', () => ({
  authApi: {
    login: vi.fn(),
    sendSmsCode: vi.fn(),
  },
}))

vi.mock('@/stores/userStore', () => ({
  useUserStore: vi.fn((selector) => selector({ token: null, setToken: vi.fn(), logout: vi.fn() })),
}))

function renderLogin() {
  return render(
    <MemoryRouter>
      <Login />
    </MemoryRouter>,
  )
}

describe('Login', () => {
  it('renders login form', () => {
    renderLogin()
    expect(screen.getByText('在线银行')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('手机号')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('密码')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('验证码')).toBeInTheDocument()
  })

  it('renders register link', () => {
    renderLogin()
    expect(screen.getByText('立即注册')).toBeInTheDocument()
  })

  it('renders submit button', () => {
    renderLogin()
    const submitBtn = document.querySelector('button[type="submit"]')
    expect(submitBtn).toBeTruthy()
  })
})
