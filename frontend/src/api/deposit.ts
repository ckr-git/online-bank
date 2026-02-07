import request from '@/utils/request'
import type { Deposit, DepositRequest } from '@/types/deposit'
import type { ApiResponse } from '@/types/auth'

export const depositApi = {
  create(data: DepositRequest): Promise<ApiResponse<number>> {
    return request.post('/deposit', data)
  },

  list(): Promise<ApiResponse<Deposit[]>> {
    return request.get('/deposit/list')
  },

  detail(id: number): Promise<ApiResponse<Deposit>> {
    return request.get(`/deposit/${id}`)
  },

  withdraw(id: number): Promise<ApiResponse<void>> {
    return request.post(`/deposit/${id}/withdraw`)
  },
}
