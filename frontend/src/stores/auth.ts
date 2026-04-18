import { defineStore } from 'pinia'
import type { LoginResponse, Role } from '../types'

interface AuthState {
  accessToken: string
  refreshToken: string
  userId: number | null
  accountNo: string
  username: string
  role: Role | ''
  avatarUrl: string
}

const STORAGE_KEY = 'lab-booking-auth'

function loadState(): AuthState {
  const text = localStorage.getItem(STORAGE_KEY)
  if (!text) {
    return { accessToken: '', refreshToken: '', userId: null, accountNo: '', username: '', role: '', avatarUrl: '' }
  }
  try {
    const parsed = JSON.parse(text)
    return {
      accessToken: parsed.accessToken || '',
      refreshToken: parsed.refreshToken || '',
      userId: parsed.userId ?? null,
      accountNo: parsed.accountNo || '',
      username: parsed.username || '',
      role: parsed.role || '',
      avatarUrl: parsed.avatarUrl || ''
    }
  } catch {
    return { accessToken: '', refreshToken: '', userId: null, accountNo: '', username: '', role: '', avatarUrl: '' }
  }
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => loadState(),
  getters: {
    isLogin: (state) => !!state.accessToken
  },
  actions: {
    persist() {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.$state))
    },
    setAuth(payload: LoginResponse) {
      this.accessToken = payload.accessToken
      this.refreshToken = payload.refreshToken
      this.userId = payload.userId
      this.accountNo = payload.accountNo
      this.username = payload.username
      this.role = payload.role
      this.avatarUrl = ''
      this.persist()
    },
    setAvatarUrl(url: string) {
      this.avatarUrl = url || ''
      this.persist()
    },
    logout() {
      this.accessToken = ''
      this.refreshToken = ''
      this.userId = null
      this.accountNo = ''
      this.username = ''
      this.role = ''
      this.avatarUrl = ''
      localStorage.removeItem(STORAGE_KEY)
    }
  }
})
