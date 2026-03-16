import request from '@/utils/request'
import type { Account, Transaction } from '@/types/account'
import type { ApiResponse } from '@/types/auth'

export const accountApi = {
  list(): Promise<ApiResponse<Account[]>> {
    return request.get('/account/list')
  },

  detail(id: string | number): Promise<ApiResponse<Account>> {
    return request.get(`/account/${id}`)
  },

  transactions(id: string | number, page = 1, size = 10): Promise<ApiResponse<Transaction[]>> {
    return request.get(`/account/${id}/transactions`, { params: { page, size } })
  },
}
