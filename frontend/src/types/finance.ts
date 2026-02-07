export interface FinanceProduct {
  id: number
  productCode: string
  productName: string
  riskLevel: number
  riskLevelName: string
  productType: number
  productTypeName: string
  minAmount: number
  expectedRateMin: number
  expectedRateMax: number
  term: number | null
  status: number
  statusName: string
}

export interface FinanceHolding {
  id: number
  productId: number
  productCode: string
  productName: string
  riskLevelName: string
  amount: number
  shares: number
  buyDate: string
  status: number
  statusName: string
  currentValue: number
  profit: number
}

export interface FinanceBuyRequest {
  accountId: string | number
  productId: string | number
  amount: number
}
