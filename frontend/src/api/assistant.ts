import { apiClient } from './client'

export interface AssistantResponse { reply: string; suggestedPrompts: string[]; safetyNote: string }
export const assistantApi = {
  chat: async (message: string): Promise<AssistantResponse> => (await apiClient.post<AssistantResponse>('/assistant/chat', { message })).data,
}
