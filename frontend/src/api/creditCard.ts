import request from '@/utils/request'
import type { CreditCard, CreditBill, CreditCardApplyRequest, CreditRepayRequest } from '@/types/creditCard'
import type { ApiResponse } from '@/types/auth'

export const creditCardApi = {
  apply(data: CreditCardApplyRequest): Promise<ApiResponse<number>> {
    return request.post('/credit-card/apply', data)
  },

  list(): Promise<ApiResponse<CreditCard[]>> {
    return request.get('/credit-card/list')
  },

  detail(id: string | number): Promise<ApiResponse<CreditCard>> {
    return request.get(`/credit-card/${id}`)
  },

  getBills(cardId: string | number): Promise<ApiResponse<CreditBill[]>> {
    return request.get(`/credit-card/${cardId}/bills`)
  },

  repay(data: CreditRepayRequest): Promise<ApiResponse<void>> {
    return request.post('/credit-card/repay', data)
  },
}
