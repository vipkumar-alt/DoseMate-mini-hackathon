import { apiClient } from './client'

export interface PrescriptionDraft {
  medications: Array<{
    name: string
    dosageValue: string
    dosageUnit: string
    form?: string
    instructions?: string
    frequency: string
    suggestedTimes: string[]
    confidence: 'LOW' | 'MEDIUM'
  }>
  warnings: string[]
}

export const prescriptionsApi = {
  createDraft: async (text: string): Promise<PrescriptionDraft> => {
    const response = await apiClient.post<PrescriptionDraft>('/prescriptions/draft', { text })
    return response.data
  },
}
