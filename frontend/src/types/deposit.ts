export interface Deposit {
  id: number
  accountId: number
  accountNo: string
  amount: number
  term: number
  rate: number
  startDate: string
  endDate: string
  status: number
  expectedInterest: number
}

export interface DepositRequest {
  accountId: number
  amount: number
  term: number
}
