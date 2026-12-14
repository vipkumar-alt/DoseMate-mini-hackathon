import { apiClient } from './client'
import type { DoseOccurrence, PageResponse, DoseStatus } from '@/types'

export const dosesApi = {
  getToday: async (): Promise<DoseOccurrence[]> => {
    const res = await apiClient.get<DoseOccurrence[]>('/doses/today')
    return res.data
  },

  list: async (params?: { from?: string; to?: string; medicationId?: string; page?: number; size?: number }): Promise<PageResponse<DoseOccurrence>> => {
    const res = await apiClient.get<PageResponse<DoseOccurrence>>('/doses', { params })
    return res.data
  },

  markTaken: async (id: string): Promise<DoseOccurrence> => {
    const idempotencyKey = `taken-${id}-${Date.now()}`
    const res = await apiClient.post<DoseOccurrence>(`/doses/${id}/taken`, {}, {
      headers: { 'Idempotency-Key': idempotencyKey }
    })
    return res.data
  },

  markSkipped: async (id: string): Promise<DoseOccurrence> => {
    const idempotencyKey = `skip-${id}-${Date.now()}`
    const res = await apiClient.post<DoseOccurrence>(`/doses/${id}/skip`, {}, {
      headers: { 'Idempotency-Key': idempotencyKey }
    })
    return res.data
  },

  snooze: async (id: string, snoozeUntilUtc: string): Promise<DoseOccurrence> => {
    const idempotencyKey = `snooze-${id}-${Date.now()}`
    const res = await apiClient.post<DoseOccurrence>(`/doses/${id}/snooze`, { snoozeUntilUtc }, {
      headers: { 'Idempotency-Key': idempotencyKey }
    })
    return res.data
  },

  correct: async (id: string, newStatus: DoseStatus, reason: string): Promise<DoseOccurrence> => {
    const idempotencyKey = `correct-${id}-${Date.now()}`
    const res = await apiClient.post<DoseOccurrence>(`/doses/${id}/correct`, { newStatus, reason }, {
      headers: { 'Idempotency-Key': idempotencyKey }
    })
    return res.data
  },
}
