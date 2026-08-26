import React from 'react'
import { Box, Typography, Paper, LinearProgress, Stack } from '@mui/material'
import type { AdherenceTrendPoint } from '@/types'

interface AdherenceChartProps {
  trend: AdherenceTrendPoint[]
  title?: string
}

export const AdherenceChart: React.FC<AdherenceChartProps> = ({ trend, title = 'Adherence Trend' }) => {
  if (!trend || trend.length === 0) {
    return null
  }

  return (
    <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3, mb: 3 }}>
      <Typography variant="h6" sx={{ fontWeight: 600, mb: 2 }}>
        {title}
      </Typography>

      <Stack spacing={2}>
        {trend.map((point) => {
          const dateLabel = new Date(point.date).toLocaleDateString([], {
            weekday: 'short',
            month: 'short',
            day: 'numeric',
          })
          const rate = point.adherenceRate ?? 0

          return (
            <Box key={point.date}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.5 }}>
                <Typography variant="body2" sx={{ fontWeight: 500 }}>
                  {dateLabel}
                </Typography>
                <Typography variant="body2" color={rate >= 80 ? 'success.main' : rate >= 50 ? 'warning.main' : 'error.main'}>
                  {rate}% adherence ({point.taken ?? 0} taken, {point.missed ?? 0} missed)
                </Typography>
              </Box>
              <LinearProgress
                variant="determinate"
                value={rate}
                color={rate >= 80 ? 'success' : rate >= 50 ? 'warning' : 'error'}
                sx={{ height: 10, borderRadius: 5 }}
              />
            </Box>
          )
        })}
      </Stack>
    </Paper>
  )
}
