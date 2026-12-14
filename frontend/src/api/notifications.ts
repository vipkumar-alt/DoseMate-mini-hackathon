import { apiClient } from './client'
import type { NotificationPreferences } from '@/types'

export const notificationsApi = {
  registerDevice: async (token: string, platform = 'WEB'): Promise<void> => {
    await apiClient.post('/devices', { token, platform })
  },

  unregisterDevice: async (id: string): Promise<void> => {
    await apiClient.delete(`/devices/${id}`)
  },

  sendTest: async (): Promise<{ message: string }> => {
    const res = await apiClient.post<{ message: string }>('/notifications/test')
    return res.data
  },

  getPreferences: async (): Promise<NotificationPreferences> => {
    const res = await apiClient.get<NotificationPreferences>('/notifications/preferences')
    return res.data
  },

  updatePreferences: async (prefs: Partial<NotificationPreferences>): Promise<NotificationPreferences> => {
    const res = await apiClient.patch<NotificationPreferences>('/notifications/preferences', prefs)
    return res.data
  },
}
