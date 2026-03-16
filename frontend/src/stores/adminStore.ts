import { create } from 'zustand'
import { adminApi, type AdminLoginRequest, type AdminLoginResponse } from '@/api/admin'

interface AdminState {
  token: string | null
  username: string | null
  realName: string | null
  roles: string[]
  permissions: string[]
  setAdminAuth: (data: AdminLoginResponse) => void
  adminLogin: (req: AdminLoginRequest) => Promise<void>
  adminLogout: () => void
}

export const useAdminStore = create<AdminState>((set) => ({
  token: localStorage.getItem('admin_token'),
  username: localStorage.getItem('admin_username'),
  realName: localStorage.getItem('admin_realName'),
  roles: JSON.parse(localStorage.getItem('admin_roles') || '[]'),
  permissions: JSON.parse(localStorage.getItem('admin_permissions') || '[]'),

  setAdminAuth: (data) => {
    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_username', data.username)
    localStorage.setItem('admin_realName', data.realName || '')
    localStorage.setItem('admin_roles', JSON.stringify(data.roles))
    localStorage.setItem('admin_permissions', JSON.stringify(data.permissions))
    set({
      token: data.token,
      username: data.username,
      realName: data.realName,
      roles: data.roles,
      permissions: data.permissions,
    })
  },

  adminLogin: async (req) => {
    const res = await adminApi.login(req)
    if (res.code === 200 && res.data) {
      const data = res.data
      localStorage.setItem('admin_token', data.token)
      localStorage.setItem('admin_username', data.username)
      localStorage.setItem('admin_realName', data.realName || '')
      localStorage.setItem('admin_roles', JSON.stringify(data.roles))
      localStorage.setItem('admin_permissions', JSON.stringify(data.permissions))
      set({
        token: data.token,
        username: data.username,
        realName: data.realName,
        roles: data.roles,
        permissions: data.permissions,
      })
    }
  },

  adminLogout: () => {
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_username')
    localStorage.removeItem('admin_realName')
    localStorage.removeItem('admin_roles')
    localStorage.removeItem('admin_permissions')
    set({ token: null, username: null, realName: null, roles: [], permissions: [] })
  },
}))
