import request from '@/utils/request'
import type { FinanceProduct, FinanceHolding, FinanceBuyRequest } from '@/types/finance'
import type { ApiResponse } from '@/types/auth'

export const financeApi = {
  listProducts(): Promise<ApiResponse<FinanceProduct[]>> {
    return request.get('/finance/products')
  },

  getProduct(id: string | number): Promise<ApiResponse<FinanceProduct>> {
    return request.get(`/finance/products/${id}`)
  },

  buy(data: FinanceBuyRequest): Promise<ApiResponse<number>> {
    return request.post('/finance/buy', data)
  },

  listHoldings(): Promise<ApiResponse<FinanceHolding[]>> {
    return request.get('/finance/holdings')
  },

  redeem(holdingId: string | number): Promise<ApiResponse<void>> {
    return request.post(`/finance/holdings/${holdingId}/redeem`)
  },
}
