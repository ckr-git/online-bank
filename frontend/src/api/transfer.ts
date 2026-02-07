import request from '@/utils/request'
import type { TransferRequest, Payee } from '@/types/transfer'
import type { ApiResponse } from '@/types/auth'

export const transferApi = {
  transfer(data: TransferRequest): Promise<ApiResponse<string>> {
    return request.post('/transfer', data)
  },

  listPayees(): Promise<ApiResponse<Payee[]>> {
    return request.get('/payees')
  },

  addPayee(data: Omit<Payee, 'id'>): Promise<ApiResponse<number>> {
    return request.post('/payees', data)
  },

  deletePayee(id: number): Promise<ApiResponse<void>> {
    return request.delete(`/payees/${id}`)
  },
}
