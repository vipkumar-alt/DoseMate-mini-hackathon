import { apiClient } from './client'
import type { MedicationSchedule } from '@/types'

export interface CreateScheduleInput {
  scheduleType: 'DAILY' | 'WEEKDAYS' | 'INTERVAL'
  localTimes: string[]
  weekdays?: number[]
  intervalHours?: number
  intervalStartLocal?: string
  timezone: string
  reminderEnabled?: boolean
  responseWindowMinutes?: number
  expectedVersion?: number
}

export const schedulesApi = {
  list: async (medicationId: string): Promise<MedicationSchedule[]> => {
    const res = await apiClient.get<MedicationSchedule[]>(`/medications/${medicationId}/schedules`)
    return res.data
  },

  create: async (medicationId: string, data: CreateScheduleInput): Promise<MedicationSchedule> => {
    const res = await apiClient.post<MedicationSchedule>(`/medications/${medicationId}/schedules`, data)
    return res.data
  },

  preview: async (medicationId: string, data: CreateScheduleInput): Promise<{ occurrences: string[] }> => {
    const res = await apiClient.post<{ occurrences: string[] }>(`/medications/${medicationId}/schedules/preview`, data)
    return res.data
  },

  update: async (scheduleId: string, data: CreateScheduleInput): Promise<MedicationSchedule> => {
    const res = await apiClient.patch<MedicationSchedule>(`/schedules/${scheduleId}`, data)
    return res.data
  },

  delete: async (scheduleId: string): Promise<void> => {
    await apiClient.delete(`/schedules/${scheduleId}`)
  },
}
