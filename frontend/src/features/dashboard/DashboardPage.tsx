import { useQuery } from '@tanstack/react-query'
import { Link as RouterLink } from 'react-router-dom'
import {
  Box,
  Typography,
  Grid,
  Paper,
  Button,
  Stack,
  Alert,
  CircularProgress,
  Tooltip,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import CheckCircleIcon from '@mui/icons-material/CheckCircle'
import AccessTimeIcon from '@mui/icons-material/AccessTime'
import WarningIcon from '@mui/icons-material/Warning'
import TrendingUpIcon from '@mui/icons-material/TrendingUp'
import NotificationsNoneIcon from '@mui/icons-material/NotificationsNone'
import Inventory2OutlinedIcon from '@mui/icons-material/Inventory2Outlined'

import { useAuth } from '@/hooks/useAuth'
import { dosesApi } from '@/api/doses'
import { adherenceApi } from '@/api/adherence'
import { refillsApi } from '@/api/refills'
import { notificationsApi } from '@/api/notifications'
import { DoseCard } from '@/components/common/DoseCard'

export default function DashboardPage() {
  const { user } = useAuth()

  const { data: todayDoses, isLoading: loadingDoses } = useQuery({
    queryKey: ['todayDoses'],
    queryFn: dosesApi.getToday,
  })

  const { data: adherence } = useQuery({
    queryKey: ['adherenceSummary'],
    queryFn: () => adherenceApi.getSummary(),
  })

  const { data: lowSupplyMeds } = useQuery({
    queryKey: ['lowSupply'],
    queryFn: refillsApi.lowSupply,
  })

  const handleTestNotification = async () => {
    try {
      await notificationsApi.sendTest()
      if ('Notification' in window) {
        const permission = Notification.permission === 'default'
          ? await Notification.requestPermission()
          : Notification.permission

        if (permission !== 'granted') return

        new Notification('DoseMate Reminder', {
          body: 'It’s time for a scheduled DoseMate reminder.',
          icon: '/favicon.ico',
        })
      }
    } catch (e) {
      console.error(e)
    }
  }

  const today = new Date().toLocaleDateString('en-US', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  })

  const doses = todayDoses || []
  const takenCount = doses.filter((d) => d.status === 'TAKEN').length
  const scheduledCount = doses.filter((d) => d.status === 'SCHEDULED' || d.status === 'SNOOZED').length
  const missedCount = doses.filter((d) => d.status === 'MISSED').length

  const nextDose = doses.find((d) => d.status === 'SCHEDULED' || d.status === 'SNOOZED')

  return (
    <Box sx={{ py: 3 }}>
      {/* Header & Greeting */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3, flexWrap: 'wrap', gap: 2 }}>
        <Box>
          <Typography variant="h4" fontWeight={700} color="text.primary">
            Good day, {user?.displayName || 'there'}!
          </Typography>
          <Typography variant="body1" color="text.secondary">
            {today}
          </Typography>
        </Box>
        <Stack direction="row" spacing={1.5}>
          <Tooltip title="Send a test reminder notification">
            <Button
              variant="outlined"
              size="small"
              startIcon={<NotificationsNoneIcon />}
              onClick={handleTestNotification}
            >
              Test Alert
            </Button>
          </Tooltip>
          <Button
            component={RouterLink}
            to="/app/medications/new"
            variant="contained"
            startIcon={<AddIcon />}
          >
            Add Medication
          </Button>
        </Stack>
      </Box>

      {/* Low Supply Alert Banner */}
      {lowSupplyMeds && lowSupplyMeds.length > 0 && (
        <Alert
          severity="warning"
          icon={<Inventory2OutlinedIcon />}
          action={
            <Button component={RouterLink} to="/app/refills" color="inherit" size="small">
              View Refills
            </Button>
          }
          sx={{ mb: 3, borderRadius: 3 }}
        >
          You have {lowSupplyMeds.length} medication(s) running low on supply.
        </Alert>
      )}

      {/* Stats Cards */}
      <Grid container spacing={2.5} sx={{ mb: 4 }}>
        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={500}>
              TAKEN TODAY
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 0.5 }}>
              <CheckCircleIcon color="success" />
              <Typography variant="h4" fontWeight={700}>
                {takenCount}
              </Typography>
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={500}>
              REMAINING DUE
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 0.5 }}>
              <AccessTimeIcon color="primary" />
              <Typography variant="h4" fontWeight={700}>
                {scheduledCount}
              </Typography>
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={500}>
              MISSED
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 0.5 }}>
              <WarningIcon color="error" />
              <Typography variant="h4" fontWeight={700}>
                {missedCount}
              </Typography>
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={6} sm={3}>
          <Paper variant="outlined" sx={{ p: 2, borderRadius: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary" fontWeight={500}>
              30-DAY ADHERENCE
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 1, mt: 0.5 }}>
              <TrendingUpIcon color="info" />
              <Typography variant="h4" fontWeight={700}>
                {adherence ? `${adherence.adherenceRate}%` : '100%'}
              </Typography>
            </Box>
          </Paper>
        </Grid>
      </Grid>

      {/* Next Due Dose Highlight */}
      {nextDose && (
        <Paper
          sx={{
            p: 2.5,
            mb: 4,
            borderRadius: 3,
            bgcolor: 'primary.50',
            border: 1,
            borderColor: 'primary.200',
          }}
        >
          <Typography variant="overline" color="primary.main" fontWeight={700}>
            UP NEXT
          </Typography>
          <Typography variant="h6" fontWeight={700}>
            {nextDose.medicationName} ({nextDose.dosageValue} {nextDose.dosageUnit})
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Due at {new Date(nextDose.dueAtUtc).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
          </Typography>
        </Paper>
      )}

      {/* Today's Schedule Timeline */}
      <Typography variant="h6" fontWeight={700} sx={{ mb: 2 }}>
        Today's Schedule
      </Typography>

      {loadingDoses ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
          <CircularProgress />
        </Box>
      ) : doses.length === 0 ? (
        <Paper variant="outlined" sx={{ p: 5, textAlign: 'center', borderRadius: 3 }}>
          <Typography variant="h6" color="text.secondary" gutterBottom>
            No doses scheduled for today
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            Add your daily medications and schedule reminder times.
          </Typography>
          <Button component={RouterLink} to="/app/medications/new" variant="contained" startIcon={<AddIcon />}>
            Add Your First Medication
          </Button>
        </Paper>
      ) : (
        <Box>
          {doses.map((dose) => (
            <DoseCard key={dose.id} dose={dose} />
          ))}
        </Box>
      )}
    </Box>
  )
}
