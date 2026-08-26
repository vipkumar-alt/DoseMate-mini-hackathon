import { apiClient, tokenStorage } from './client'
import type { LoginRequest, RegisterRequest } from '@/types'

export interface AuthUserResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  userId: string
  email: string
  displayName: string
  timezone: string
}

export const authApi = {
  login: async (req: LoginRequest): Promise<AuthUserResponse> => {
    const res = await apiClient.post<AuthUserResponse>('/auth/login', req)
    tokenStorage.setAccessToken(res.data.accessToken)
    tokenStorage.setRefreshToken(res.data.refreshToken)
    return res.data
  },

  register: async (req: RegisterRequest): Promise<AuthUserResponse> => {
    const res = await apiClient.post<AuthUserResponse>('/auth/register', req)
    tokenStorage.setAccessToken(res.data.accessToken)
    tokenStorage.setRefreshToken(res.data.refreshToken)
    return res.data
  },

  logout: async (): Promise<void> => {
    try {
      await apiClient.post('/auth/logout')
    } finally {
      tokenStorage.clear()
    }
  },

  forgotPassword: async (email: string): Promise<{ message: string }> => {
    const res = await apiClient.post<{ message: string }>('/auth/forgot-password', { email })
    return res.data
  },

  resetPassword: async (token: string, newPassword: string): Promise<{ message: string }> => {
    const res = await apiClient.post<{ message: string }>('/auth/reset-password', { token, newPassword })
    return res.data
  },
}
