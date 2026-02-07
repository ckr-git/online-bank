export interface TransferRequest {
  fromAccount: string
  toAccount: string
  amount: number
  remark?: string
}

export interface Payee {
  id: number
  payeeName: string
  payeeAccount: string
  bankName?: string
}
