export interface CreditCard {
  id: number
  cardNo: string
  cardType: number
  cardTypeName: string
  creditLimit: number
  availableLimit: number
  usedLimit: number
  billDay: number
  dueDay: number
  status: number
  statusName: string
  applyDate: string
  approveDate: string
}

export interface CreditBill {
  id: number
  cardId: number
  billMonth: string
  billAmount: number
  minPayment: number
  paidAmount: number
  unpaidAmount: number
  dueDate: string
  status: number
  statusName: string
}

export interface CreditCardApplyRequest {
  cardType: number
}

export interface CreditRepayRequest {
  billId: string | number
  amount: number
}
