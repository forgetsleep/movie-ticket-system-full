import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getCurrentUser } from '@/api/auth'
import { getUnreadCount } from '@/api/message'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    unreadMessageCount: 0
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    vipLevel: (state) => state.userInfo.vipLevel || 1,
    points: (state) => state.userInfo.points || 0,
    role: (state) => state.userInfo.role || 'USER',
    isAdmin: (state) => state.userInfo.role === 'ADMIN',
    hasUnreadMessages: (state) => state.unreadMessageCount > 0
  },

  actions: {
    async login(loginForm) {
      try {
        const res = await loginApi(loginForm)
        this.token = res.data.token
        this.userInfo = res.data.userInfo
        localStorage.setItem('token', this.token)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        return res
      } catch (error) {
        throw error
      }
    },

    async register(registerForm) {
      try {
        const res = await registerApi(registerForm)
        return res
      } catch (error) {
        throw error
      }
    },

    async getUserInfo() {
      try {
        const res = await getCurrentUser()
        this.userInfo = res.data
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        return res
      } catch (error) {
        throw error
      }
    },

    logout() {
      this.token = ''
      this.userInfo = {}
      this.unreadMessageCount = 0
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },

    async fetchUnreadCount() {
      if (!this.isLoggedIn) return

      try {
        const res = await getUnreadCount()
        this.unreadMessageCount = res.data || 0
      } catch (error) {
        console.error('Failed to fetch unread count:', error)
      }
    },

    decrementUnreadCount() {
      if (this.unreadMessageCount > 0) {
        this.unreadMessageCount--
      }
    },

    clearUnreadCount() {
      this.unreadMessageCount = 0
    }
  }
})
