export interface Account {
  id: number
  accountNo: string
  accountType: number
  balance: number
  status: number
}

export interface Transaction {
  id: number
  txNo: string
  fromAccount: string
  toAccount: string
  amount: number
  txType: number
  status: number
  remark: string
  createdAt: string
}
