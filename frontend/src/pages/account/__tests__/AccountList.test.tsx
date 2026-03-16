import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import AccountList from '../AccountList'

vi.mock('@/api/account', () => ({
  accountApi: {
    list: vi.fn().mockResolvedValue({ code: 200, data: [
      { id: 1, accountNo: '6200001', accountType: 1, balance: 10000, status: 1 },
    ] }),
    transactions: vi.fn().mockResolvedValue({ code: 200, data: [] }),
  },
}))

describe('AccountList', () => {
  it('renders page title', () => {
    render(<MemoryRouter><AccountList /></MemoryRouter>)
    expect(screen.getByText('账户总览')).toBeInTheDocument()
  })

  it('renders recent transactions section', () => {
    render(<MemoryRouter><AccountList /></MemoryRouter>)
    expect(screen.getByText('最近交易')).toBeInTheDocument()
  })
})
