import { useParams, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import {
  Box,
  Typography,
  Paper,
  Button,
  Grid,
  Chip,
  Stack,
  Divider,
  CircularProgress,
  Alert,
} from '@mui/material'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import EditIcon from '@mui/icons-material/Edit'
import AccessTimeIcon from '@mui/icons-material/AccessTime'

import { medicationsApi } from '@/api/medications'
import { schedulesApi } from '@/api/schedules'
import { dosesApi } from '@/api/doses'
import { DoseCard } from '@/components/common/DoseCard'

export default function MedicationDetailPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()

  const { data: med, isLoading: loadingMed } = useQuery({
    queryKey: ['medication', id],
    queryFn: () => medicationsApi.get(id!),
  })

  const { data: schedules, isLoading: loadingSchedules } = useQuery({
    queryKey: ['schedules', id],
    queryFn: () => schedulesApi.list(id!),
  })

  const { data: doseHistory, isLoading: loadingHistory } = useQuery({
    queryKey: ['medicationDoses', id],
    queryFn: () => dosesApi.list({ medicationId: id, size: 20 }),
  })

  if (loadingMed || loadingSchedules || loadingHistory) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
        <CircularProgress />
      </Box>
    )
  }

  if (!med) {
    return <Alert severity="error">Medication not found.</Alert>
  }

  return (
    <Box sx={{ py: 3 }}>
      <Button
        startIcon={<ArrowBackIcon />}
        onClick={() => navigate('/app/medications')}
        sx={{ mb: 2 }}
      >
        Back to Medications
      </Button>

      <Paper variant="outlined" sx={{ p: 4, borderRadius: 3, mb: 4 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: 2, mb: 2 }}>
          <div>
            <Typography variant="h4" fontWeight={700}>
              {med.name}
            </Typography>
            <Typography variant="subtitle1" color="text.secondary">
              {med.dosageValue} {med.dosageUnit} • {med.form}
            </Typography>
          </div>
          <Stack direction="row" spacing={1.5} alignItems="center">
            <Chip
              label={med.status}
              color={med.status === 'ACTIVE' ? 'success' : med.status === 'PAUSED' ? 'warning' : 'default'}
            />
            <Button
              variant="outlined"
              startIcon={<EditIcon />}
              onClick={() => navigate(`/app/medications/${med.id}/edit`)}
            >
              Edit
            </Button>
          </Stack>
        </Box>

        <Divider sx={{ my: 2 }} />

        <Grid container spacing={3}>
          <Grid item xs={12} sm={6}>
            <Typography variant="caption" color="text.secondary">
              INSTRUCTIONS
            </Typography>
            <Typography variant="body1" sx={{ mt: 0.5 }}>
              {med.instructions || 'No specific instructions added.'}
            </Typography>
          </Grid>
          <Grid item xs={12} sm={6}>
            <Typography variant="caption" color="text.secondary">
              SUPPLY & REFILL
            </Typography>
            <Typography variant="body1" sx={{ mt: 0.5 }}>
              {med.quantityRemaining != null ? `${med.quantityRemaining} units remaining` : 'Not tracked'}
              {med.refillThreshold != null && ` (Alert at ${med.refillThreshold} units)`}
            </Typography>
          </Grid>
        </Grid>
      </Paper>

      {/* Active Schedules */}
      <Typography variant="h6" fontWeight={700} sx={{ mb: 2 }}>
        Reminder Schedules
      </Typography>
      <Grid container spacing={2} sx={{ mb: 4 }}>
        {schedules && schedules.length > 0 ? (
          schedules.map((s) => (
            <Grid item xs={12} sm={6} key={s.id}>
              <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3 }}>
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
                  <AccessTimeIcon color="primary" />
                  <Typography variant="subtitle1" fontWeight={600}>
                    {s.scheduleType}
                  </Typography>
                </Box>
                <Typography variant="body2" color="text.secondary">
                  Times: {s.localTimes?.join(', ') || 'None'}
                </Typography>
                <Typography variant="caption" color="text.secondary" display="block">
                  Timezone: {s.timezone}
                </Typography>
              </Paper>
            </Grid>
          ))
        ) : (
          <Grid item xs={12}>
            <Alert severity="info">No active schedules configured for this medication.</Alert>
          </Grid>
        )}
      </Grid>

      {/* Dose Occurrence History */}
      <Typography variant="h6" fontWeight={700} sx={{ mb: 2 }}>
        Recent Dose History
      </Typography>
      {doseHistory?.content && doseHistory.content.length > 0 ? (
        doseHistory.content.map((d) => <DoseCard key={d.id} dose={d} />)
      ) : (
        <Alert severity="info">No recent dose history for this medication.</Alert>
      )}
    </Box>
  )
}
