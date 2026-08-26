import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import {
  Box,
  Typography,
  Grid,
  Paper,
  Tabs,
  Tab,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Chip,
} from '@mui/material'
import CheckCircleIcon from '@mui/icons-material/CheckCircle'
import BlockIcon from '@mui/icons-material/Block'
import WarningIcon from '@mui/icons-material/Warning'
import TrendingUpIcon from '@mui/icons-material/TrendingUp'

import { adherenceApi } from '@/api/adherence'
import { AdherenceChart } from '@/components/common/AdherenceChart'
import type { MedicationAdherence } from '@/types'

export default function AdherencePage() {
  const [period, setPeriod] = useState<'7d' | '30d'>('7d')

  const { data: summary } = useQuery({
    queryKey: ['adherenceSummary', period],
    queryFn: () => {
      const days = period === '7d' ? 7 : 30
      const from = new Date(Date.now() - days * 86400 * 1000).toISOString()
      const to = new Date().toISOString()
      return adherenceApi.getSummary(from, to)
    },
  })

  const { data: trend } = useQuery({
    queryKey: ['adherenceTrend', period],
    queryFn: () => adherenceApi.getTrend(period),
  })

  return (
    <Box sx={{ py: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3, flexWrap: 'wrap', gap: 2 }}>
        <div>
          <Typography variant="h4" fontWeight={700}>
            Adherence Reports
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Track your medication consistency over time.
          </Typography>
        </div>

        <Tabs value={period} onChange={(_, val) => setPeriod(val)}>
          <Tab label="Last 7 Days" value="7d" />
          <Tab label="Last 30 Days" value="30d" />
        </Tabs>
      </Box>

      {/* Summary KPI Cards */}
      <Grid container spacing={2.5} sx={{ mb: 4 }}>
        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={600}>
              OVERALL ADHERENCE
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 1 }}>
              <TrendingUpIcon color="primary" />
              <Typography variant="h4" fontWeight={700}>
                {summary ? `${summary.adherenceRate}%` : '100%'}
              </Typography>
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={600}>
              DOSES TAKEN
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 1 }}>
              <CheckCircleIcon color="success" />
              <Typography variant="h4" fontWeight={700}>
                {summary?.totalTaken ?? 0}
              </Typography>
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={600}>
              DOSES SKIPPED
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 1 }}>
              <BlockIcon color="action" />
              <Typography variant="h4" fontWeight={700}>
                {summary?.totalSkipped ?? 0}
              </Typography>
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={600}>
              MISSED DOSES
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 1 }}>
              <WarningIcon color="error" />
              <Typography variant="h4" fontWeight={700}>
                {summary?.totalMissed ?? 0}
              </Typography>
            </Box>
          </Paper>
        </Grid>
      </Grid>

      {/* Visual Chart */}
      {trend && trend.length > 0 && (
        <AdherenceChart
          trend={trend}
          title={`${period === '7d' ? '7-Day' : '30-Day'} Daily Adherence Trend`}
        />
      )}

      {/* Medication Breakdown Table */}
      <Typography variant="h6" fontWeight={700} sx={{ mb: 2 }}>
        Medication Breakdown
      </Typography>

      <TableContainer component={Paper} variant="outlined" sx={{ borderRadius: 3 }}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell><strong>Medication</strong></TableCell>
              <TableCell align="center"><strong>Taken</strong></TableCell>
              <TableCell align="center"><strong>Skipped</strong></TableCell>
              <TableCell align="center"><strong>Missed</strong></TableCell>
              <TableCell align="right"><strong>Adherence Rate</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {summary?.byMedication && summary.byMedication.length > 0 ? (
              summary.byMedication.map((m: MedicationAdherence) => (
                <TableRow key={m.medicationId}>
                  <TableCell>{m.medicationName}</TableCell>
                  <TableCell align="center">{m.totalTaken}</TableCell>
                  <TableCell align="center">{m.totalSkipped}</TableCell>
                  <TableCell align="center">{m.totalMissed}</TableCell>
                  <TableCell align="right">
                    <Chip
                      label={`${m.adherenceRate}%`}
                      color={m.adherenceRate >= 80 ? 'success' : m.adherenceRate >= 50 ? 'warning' : 'error'}
                      size="small"
                    />
                  </TableCell>
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={5} align="center" sx={{ py: 3, color: 'text.secondary' }}>
                  No medication adherence records found for this time period.
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>
    </Box>
  )
}
