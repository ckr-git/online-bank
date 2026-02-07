export interface LoginRequest {
  phone: string
  password: string
  smsCode: string
}

export interface RegisterRequest {
  phone: string
  password: string
  idCard: string
  realName: string
  smsCode: string
}

export interface LoginResponse {
  token: string
  expireIn: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}
