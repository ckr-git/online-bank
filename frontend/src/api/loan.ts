import request from '@/utils/request'
import type { Loan, LoanApplyRequest, RepaymentPlan } from '@/types/loan'
import type { ApiResponse } from '@/types/auth'

export const loanApi = {
  apply(data: LoanApplyRequest): Promise<ApiResponse<number>> {
    return request.post('/loan/apply', data)
  },

  list(): Promise<ApiResponse<Loan[]>> {
    return request.get('/loan/list')
  },

  detail(id: string | number): Promise<ApiResponse<Loan>> {
    return request.get(`/loan/${id}`)
  },

  getRepaymentPlan(id: string | number): Promise<ApiResponse<RepaymentPlan[]>> {
    return request.get(`/loan/${id}/plan`)
  },

  repay(loanId: string | number, planId: string | number): Promise<ApiResponse<void>> {
    return request.post(`/loan/${loanId}/repay/${planId}`)
  },
}
