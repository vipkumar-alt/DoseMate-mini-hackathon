import { apiClient } from './client'
import type { AdherenceSummary, MedicationAdherence, AdherenceTrendPoint } from '@/types'

export const adherenceApi = {
  getSummary: async (from?: string, to?: string): Promise<AdherenceSummary> => {
    const res = await apiClient.get<AdherenceSummary>('/adherence/summary', { params: { from, to } })
    return res.data
  },

  getByMedication: async (from?: string, to?: string): Promise<MedicationAdherence[]> => {
    const res = await apiClient.get<MedicationAdherence[]>('/adherence/by-medication', { params: { from, to } })
    return res.data
  },

  getTrend: async (period: '7d' | '30d' = '7d'): Promise<AdherenceTrendPoint[]> => {
    const res = await apiClient.get<AdherenceTrendPoint[]>('/adherence/trend', { params: { period } })
    return res.data
  },
}
