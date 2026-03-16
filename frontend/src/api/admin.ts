import request from '@/utils/request'
import type { ApiResponse } from '@/types/auth'

export interface AdminLoginRequest {
  username: string
  password: string
}

export interface AdminLoginResponse {
  token: string
  expireIn: number
  username: string
  realName: string
  roles: string[]
  permissions: string[]
}

export interface WorkflowTask {
  taskId: number
  taskName: string
  assigneeRole: string
  assigneeId: number | null
  taskStatus: number
  createdAt: string
  instanceId: number
  bizType: string
  bizId: string
  currentState: string
  definitionName: string
  initiatorId: number
}

export interface WorkflowAction {
  id: number
  taskId: number
  instanceId: number
  operatorId: number
  actionType: string
  comment: string
  createdAt: string
}

export interface WorkflowInstanceVO {
  instance: {
    id: number
    definitionId: number
    bizType: string
    bizId: string
    currentState: string
    initiatorId: number
    status: number
    createdAt: string
  }
  definitionName: string
  currentTask: WorkflowTask | null
  tasks: WorkflowTask[]
  actions: WorkflowAction[]
}

export interface AuditEvent {
  id: number
  userId: number
  userType: string
  action: string
  resourceType: string
  resourceId: string
  detail: string
  ip: string
  device: string
  requestId: string
  createdAt: string
}

export interface PaginatedData<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface DashboardStats {
  pendingApprovals: number
  todayTxCount: number
  todayNewAccounts: number
  overdueCount: number
  todayTxAmount: number
}

export interface TrendPoint {
  date: string
  count?: number
  totalAmount?: number
  newAccounts?: number
}

export interface OverdueStats {
  totalOverdue: number
  overdueAmount: number
  overdueRate: number
}

export interface ProductRankItem {
  productName: string
  totalAmount: number
  holderCount: number
}

export const adminApi = {
  login(data: AdminLoginRequest): Promise<ApiResponse<AdminLoginResponse>> {
    return request.post('/admin/auth/login', data)
  },

  getInfo(): Promise<ApiResponse<AdminLoginResponse>> {
    return request.get('/admin/auth/info')
  },

  getPendingTasks(page = 1, size = 20): Promise<ApiResponse<PaginatedData<WorkflowTask>>> {
    return request.get('/admin/workflow/pending', { params: { page, size } })
  },

  getProcessedTasks(page = 1, size = 20): Promise<ApiResponse<PaginatedData<WorkflowTask>>> {
    return request.get('/admin/workflow/processed', { params: { page, size } })
  },

  getInstanceDetail(id: number): Promise<ApiResponse<WorkflowInstanceVO>> {
    return request.get(`/admin/workflow/instance/${id}`)
  },

  approveTask(taskId: number, comment?: string): Promise<ApiResponse<void>> {
    return request.post('/workflow/approve', { taskId, actionType: 'APPROVE', comment })
  },

  rejectTask(taskId: number, comment: string): Promise<ApiResponse<void>> {
    return request.post('/workflow/reject', { taskId, actionType: 'REJECT', comment })
  },

  returnTask(taskId: number, comment: string): Promise<ApiResponse<void>> {
    return request.post('/workflow/return', { taskId, actionType: 'RETURN', comment })
  },

  getAuditLogs(params: Record<string, unknown>): Promise<ApiResponse<PaginatedData<AuditEvent>>> {
    return request.get('/admin/audit/logs', { params })
  },

  getDashboardStats(): Promise<ApiResponse<DashboardStats>> {
    return request.get('/admin/reporting/dashboard-stats')
  },

  getTransactionTrend(days?: number): Promise<ApiResponse<TrendPoint[]>> {
    return request.get('/admin/reporting/transaction-trend', { params: { days } })
  },

  getAccountGrowth(days?: number): Promise<ApiResponse<TrendPoint[]>> {
    return request.get('/admin/reporting/account-growth', { params: { days } })
  },

  getOverdueStats(): Promise<ApiResponse<OverdueStats>> {
    return request.get('/admin/reporting/overdue-stats')
  },

  getProductRanking(): Promise<ApiResponse<ProductRankItem[]>> {
    return request.get('/admin/reporting/product-ranking')
  },
}
