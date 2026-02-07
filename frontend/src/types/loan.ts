export interface Loan {
  id: number
  loanNo: string
  productType: number
  productTypeName: string
  amount: number
  rate: number
  term: number
  repaymentMethod: number
  repaymentMethodName: string
  status: number
  statusName: string
  applyDate: string
  approveDate: string
  totalInterest: number
  monthlyPayment: number
}

export interface LoanApplyRequest {
  productType: number
  amount: number
  term: number
  repaymentMethod: number
}

export interface RepaymentPlan {
  id: number
  loanId: number
  period: number
  principal: number
  interest: number
  totalAmount: number
  remainingPrincipal: number
  dueDate: string
  paidDate: string
  status: number
  statusName: string
}
