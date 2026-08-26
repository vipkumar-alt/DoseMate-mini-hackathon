import { apiClient } from './client'
import type { Medication, CreateMedicationRequest, PageResponse } from '@/types'

export const medicationsApi = {
  list: async (status?: string, page = 0, size = 50): Promise<PageResponse<Medication>> => {
    const params: Record<string, any> = { page, size }
    if (status) params.status = status
    const res = await apiClient.get<PageResponse<Medication>>('/medications', { params })
    return res.data
  },

  get: async (id: string): Promise<Medication> => {
    const res = await apiClient.get<Medication>(`/medications/${id}`)
    return res.data
  },

  create: async (data: CreateMedicationRequest): Promise<Medication> => {
    const res = await apiClient.post<Medication>('/medications', data)
    return res.data
  },

  update: async (id: string, data: CreateMedicationRequest): Promise<Medication> => {
    const res = await apiClient.patch<Medication>(`/medications/${id}`, data)
    return res.data
  },

  pause: async (id: string): Promise<Medication> => {
    const res = await apiClient.post<Medication>(`/medications/${id}/pause`)
    return res.data
  },

  resume: async (id: string): Promise<Medication> => {
    const res = await apiClient.post<Medication>(`/medications/${id}/resume`)
    return res.data
  },

  archive: async (id: string): Promise<Medication> => {
    const res = await apiClient.post<Medication>(`/medications/${id}/archive`)
    return res.data
  },
}
