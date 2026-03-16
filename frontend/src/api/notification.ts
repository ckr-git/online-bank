import request from '@/utils/request'
import type { ApiResponse } from '@/types/auth'

export interface Notification {
  id: number
  userId: number
  channel: string
  title: string
  content: string
  status: number
  bizType: string
  bizId: string
  createdAt: string
  readAt: string | null
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export const notificationApi = {
  getUnreadCount(): Promise<ApiResponse<number>> {
    return request.get('/notification/unread-count')
  },

  getUnread(page = 1, size = 10): Promise<ApiResponse<PageResult<Notification>>> {
    return request.get('/notification/unread', { params: { page, size } })
  },

  getAll(page = 1, size = 10): Promise<ApiResponse<PageResult<Notification>>> {
    return request.get('/notification/list', { params: { page, size } })
  },

  markRead(id: number): Promise<ApiResponse<void>> {
    return request.post(`/notification/${id}/read`)
  },

  markAllRead(): Promise<ApiResponse<void>> {
    return request.post('/notification/read-all')
  },
}
