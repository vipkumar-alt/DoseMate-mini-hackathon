import { apiClient } from './client'
import type { UserProfile } from '@/types'

export interface UpdateProfileInput {
  displayName?: string
  timezone?: string
  locale?: string
  detailedLockScreenNotifications?: boolean
}

export const profileApi = {
  get: async (): Promise<UserProfile> => {
    const res = await apiClient.get<UserProfile>('/me')
    return res.data
  },

  update: async (data: UpdateProfileInput): Promise<UserProfile> => {
    const res = await apiClient.patch<UserProfile>('/me', data)
    return res.data
  },

  exportData: async (): Promise<any> => {
    const res = await apiClient.get('/me/export')
    return res.data
  },

  deleteAccount: async (): Promise<void> => {
    await apiClient.delete('/me')
  },
}
