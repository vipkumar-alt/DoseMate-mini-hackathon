import { apiClient } from './client'

export interface RefillStatus {
  medicationId: string
  medicationName: string
  unitsPerDose: number
  quantityRemaining: number
  refillThreshold: number
  isLowSupply: boolean
  estimatedDosesRemaining: number | null
  lastRefillUpdated: string
}

export const refillsApi = {
  list: async (): Promise<RefillStatus[]> => {
    const res = await apiClient.get<RefillStatus[]>('/refills')
    return res.data
  },

  lowSupply: async (): Promise<RefillStatus[]> => {
    const res = await apiClient.get<RefillStatus[]>('/refills/low-supply')
    return res.data
  },

  update: async (medicationId: string, quantity: number, refillThreshold?: number): Promise<RefillStatus> => {
    const res = await apiClient.patch<RefillStatus>(`/refills/${medicationId}`, { quantity, refillThreshold })
    return res.data
  },
}
