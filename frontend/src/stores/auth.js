import { defineStore } from 'pinia'
import * as authApi from '@/api/auth'

export const roleHome = {
  PATIENT: '/patient/dashboard',
  DOCTOR: '/doctor/dashboard',
  PHARMACIST: '/pharmacist/dashboard',
  ADMIN: '/admin/dashboard'
}

export function targetPathForRole(role) {
  return roleHome[role] || '/'
}

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem('hospital_user') || 'null')
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('hospital_token') || '',
    user: readStoredUser()
  }),
  getters: {
    role: (state) => state.user?.role || ''
  },
  actions: {
    async login(payload) {
      const response = await authApi.login(payload)
      if (!response.success) {
        throw new Error(response.message || '登录失败')
      }
      const data = response.data
      this.token = data.token
      this.user = {
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role
      }
      localStorage.setItem('hospital_token', this.token)
      localStorage.setItem('hospital_user', JSON.stringify(this.user))
      return this.user
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('hospital_token')
      localStorage.removeItem('hospital_user')
    }
  }
})
