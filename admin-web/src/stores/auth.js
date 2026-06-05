import { defineStore } from 'pinia'
import { authAPI } from '@/api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    adminName: localStorage.getItem('adminName') || '',
    token: localStorage.getItem('adminToken') || ''
  }),
  actions: {
    async login(account, password) {
      const res = await authAPI.login({ account, password, role: 'admin' })
      const payload = res?.data || res
      if (!payload?.token) throw new Error(res?.message || '登录失败')
      this.token = payload.token
      this.adminName = payload.name || account
      localStorage.setItem('adminToken', payload.token)
      localStorage.setItem('adminName', this.adminName)
    },
    logout() {
      this.token = ''
      this.adminName = ''
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminName')
    }
  }
})
