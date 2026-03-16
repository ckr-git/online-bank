import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import Transfer from '../Transfer'

vi.mock('@/api/transfer', () => ({
  transferApi: {
    transfer: vi.fn(),
    listPayees: vi.fn().mockResolvedValue({ code: 200, data: [] }),
  },
}))

vi.mock('@/api/account', () => ({
  accountApi: {
    list: vi.fn().mockResolvedValue({ code: 200, data: [] }),
  },
}))

describe('Transfer', () => {
  it('renders transfer form', () => {
    render(<MemoryRouter><Transfer /></MemoryRouter>)
    expect(screen.getByText('转账汇款')).toBeInTheDocument()
  })

  it('renders submit button', () => {
    render(<MemoryRouter><Transfer /></MemoryRouter>)
    expect(screen.getByRole('button', { name: '确认转账' })).toBeInTheDocument()
  })
})
