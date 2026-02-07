import request from '@/utils/request'
import type { LoginRequest, RegisterRequest, LoginResponse, ApiResponse } from '@/types/auth'

export const authApi = {
  login(data: LoginRequest): Promise<ApiResponse<LoginResponse>> {
    return request.post('/auth/login', data)
  },

  register(data: RegisterRequest): Promise<ApiResponse<number>> {
    return request.post('/auth/register', data)
  },

  sendSmsCode(phone: string): Promise<ApiResponse<void>> {
    return request.post('/auth/sms/send', null, { params: { phone } })
  },

  refreshToken(): Promise<ApiResponse<LoginResponse>> {
    return request.post('/auth/refresh')
  },
}
