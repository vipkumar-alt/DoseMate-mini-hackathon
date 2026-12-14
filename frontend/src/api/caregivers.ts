import { apiClient } from './client'
import type { CaregiverRelationship, InviteCaregiverRequest } from '@/types'

export interface SharedUserSummary {
  userId: string
  displayName: string
  email: string
  adherenceRate7d: number
  adherenceRate30d: number
  todayDosesCount: number
  todayTakenCount: number
  todayMissedCount: number
  todayDoses: any[]
  medications: any[]
  permissions: Record<string, boolean>
}

export const caregiversApi = {
  list: async (): Promise<CaregiverRelationship[]> => {
    const res = await apiClient.get<CaregiverRelationship[]>('/caregivers')
    return res.data
  },

  invite: async (data: InviteCaregiverRequest): Promise<CaregiverRelationship> => {
    const res = await apiClient.post<CaregiverRelationship>('/caregivers/invitations', data)
    return res.data
  },

  accept: async (token: string): Promise<CaregiverRelationship> => {
    const res = await apiClient.post<CaregiverRelationship>(`/caregivers/invitations/${token}/accept`)
    return res.data
  },

  update: async (id: string, data: Partial<InviteCaregiverRequest>): Promise<CaregiverRelationship> => {
    const res = await apiClient.patch<CaregiverRelationship>(`/caregivers/${id}`, data)
    return res.data
  },

  revoke: async (id: string): Promise<void> => {
    await apiClient.delete(`/caregivers/${id}`)
  },

  getSharedUsers: async (): Promise<SharedUserSummary[]> => {
    const res = await apiClient.get<SharedUserSummary[]>('/caregiver/shared-users')
    return res.data
  },

  getSharedUserSummary: async (userId: string): Promise<SharedUserSummary> => {
    const res = await apiClient.get<SharedUserSummary>(`/caregiver/shared-users/${userId}/summary`)
    return res.data
  },
}
