import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import {
  Box,
  Typography,
  Paper,
  Grid,
  TextField,
  MenuItem,
  CircularProgress,
  Pagination,
  Alert,
} from '@mui/material'
import { dosesApi } from '@/api/doses'
import { medicationsApi } from '@/api/medications'
import { DoseCard } from '@/components/common/DoseCard'

export default function DoseHistoryPage() {
  const [page, setPage] = useState(1)
  const [selectedMedId, setSelectedMedId] = useState<string>('')
  const [dateRange, setDateRange] = useState<string>('30')

  const { data: medsData } = useQuery({
    queryKey: ['medicationsList'],
    queryFn: () => medicationsApi.list(),
  })

  const { data: dosesData, isLoading } = useQuery({
    queryKey: ['doseHistory', page, selectedMedId, dateRange],
    queryFn: () => {
      const days = parseInt(dateRange, 10)
      const from = new Date(Date.now() - days * 86400 * 1000).toISOString()
      const to = new Date().toISOString()
      return dosesApi.list({
        from,
        to,
        medicationId: selectedMedId || undefined,
        page: page - 1,
        size: 20,
      })
    },
  })

  const meds = medsData?.content || []
  const doses = dosesData?.content || []

  return (
    <Box sx={{ py: 3 }}>
      <Typography variant="h4" fontWeight={700} sx={{ mb: 1 }}>
        Dose History
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Review your past scheduled doses and responses.
      </Typography>

      {/* Filters */}
      <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3, mb: 3 }}>
        <Grid container spacing={2}>
          <Grid item xs={12} sm={6}>
            <TextField
              select
              label="Filter by Medication"
              value={selectedMedId}
              onChange={(e) => {
                setSelectedMedId(e.target.value)
                setPage(1)
              }}
              fullWidth
              size="small"
            >
              <MenuItem value="">All Medications</MenuItem>
              {meds.map((m) => (
                <MenuItem key={m.id} value={m.id}>
                  {m.name} ({m.dosageValue} {m.dosageUnit})
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid item xs={12} sm={6}>
            <TextField
              select
              label="Date Range"
              value={dateRange}
              onChange={(e) => {
                setDateRange(e.target.value)
                setPage(1)
              }}
              fullWidth
              size="small"
            >
              <MenuItem value="7">Last 7 Days</MenuItem>
              <MenuItem value="14">Last 14 Days</MenuItem>
              <MenuItem value="30">Last 30 Days</MenuItem>
              <MenuItem value="90">Last 90 Days</MenuItem>
            </TextField>
          </Grid>
        </Grid>
      </Paper>

      {/* List */}
      {isLoading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
          <CircularProgress />
        </Box>
      ) : doses.length === 0 ? (
        <Alert severity="info">No dose records found for the selected filter.</Alert>
      ) : (
        <Box>
          {doses.map((dose) => (
            <DoseCard key={dose.id} dose={dose} />
          ))}

          {dosesData && dosesData.totalPages > 1 && (
            <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
              <Pagination
                count={dosesData.totalPages}
                page={page}
                onChange={(_, p) => setPage(p)}
                color="primary"
              />
            </Box>
          )}
        </Box>
      )}
    </Box>
  )
}
