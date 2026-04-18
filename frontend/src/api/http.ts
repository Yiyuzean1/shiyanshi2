import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios'
import { useAuthStore } from '../stores/auth'
import type { ApiResponse, LoginResponse } from '../types'

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

export const http = axios.create({
  baseURL,
  timeout: 15000
})

let isRefreshing = false
let pendingQueue: Array<(token: string) => void> = []

function resolveQueue(token: string) {
  pendingQueue.forEach((cb) => cb(token))
  pendingQueue = []
}

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const store = useAuthStore()
  if (store.accessToken) {
    config.headers.Authorization = `Bearer ${store.accessToken}`
  }
  return config
})

http.interceptors.response.use(
  (resp) => resp,
  async (error: AxiosError<ApiResponse<unknown>>) => {
    const store = useAuthStore()
    const original: any = error.config || {}
    const code = error.response?.data?.code
    if (code === 40101 && store.refreshToken && !original._retry) {
      original._retry = true
      if (isRefreshing) {
        return new Promise((resolve) => {
          pendingQueue.push((token: string) => {
            original.headers = original.headers || {}
            original.headers.Authorization = `Bearer ${token}`
            resolve(http(original))
          })
        })
      }
      isRefreshing = true
      try {
        const refreshResp = await axios.post<ApiResponse<LoginResponse>>(`${baseURL}/api/auth/refresh`, {
          refreshToken: store.refreshToken
        })
        const payload = refreshResp.data.data
        store.setAuth(payload)
        resolveQueue(payload.accessToken)
        original.headers = original.headers || {}
        original.headers.Authorization = `Bearer ${payload.accessToken}`
        return http(original)
      } catch (e) {
        store.logout()
        window.location.href = '/login'
        return Promise.reject(e)
      } finally {
        isRefreshing = false
      }
    }
    return Promise.reject(error)
  }
)

export async function unwrap<T>(promise: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  const resp = await promise
  if (resp.data.code !== 0) {
    throw new Error(resp.data.message)
  }
  return resp.data.data
}
