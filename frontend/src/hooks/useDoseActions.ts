import { useMutation, useQueryClient } from '@tanstack/react-query'
import { dosesApi } from '@/api/doses'
import type { DoseStatus } from '@/types'

export const useDoseActions = () => {
  const queryClient = useQueryClient()

  const invalidateDoses = () => {
    queryClient.invalidateQueries({ queryKey: ['todayDoses'] })
    queryClient.invalidateQueries({ queryKey: ['doses'] })
    queryClient.invalidateQueries({ queryKey: ['adherenceSummary'] })
    queryClient.invalidateQueries({ queryKey: ['refills'] })
  }

  const markTakenMutation = useMutation({
    mutationFn: (id: string) => dosesApi.markTaken(id),
    onSuccess: invalidateDoses,
  })

  const markSkippedMutation = useMutation({
    mutationFn: (id: string) => dosesApi.markSkipped(id),
    onSuccess: invalidateDoses,
  })

  const snoozeMutation = useMutation({
    mutationFn: ({ id, snoozeUntilUtc }: { id: string; snoozeUntilUtc: string }) =>
      dosesApi.snooze(id, snoozeUntilUtc),
    onSuccess: invalidateDoses,
  })

  const correctMutation = useMutation({
    mutationFn: ({ id, newStatus, reason }: { id: string; newStatus: DoseStatus; reason: string }) =>
      dosesApi.correct(id, newStatus, reason),
    onSuccess: invalidateDoses,
  })

  return {
    markTaken: markTakenMutation.mutateAsync,
    markSkipped: markSkippedMutation.mutateAsync,
    snooze: snoozeMutation.mutateAsync,
    correct: correctMutation.mutateAsync,
    isActing:
      markTakenMutation.isPending ||
      markSkippedMutation.isPending ||
      snoozeMutation.isPending ||
      correctMutation.isPending,
  }
}
