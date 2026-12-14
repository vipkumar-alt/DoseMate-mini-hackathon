import React, { useState } from 'react'
import {
  Card,
  CardContent,
  Typography,
  Box,
  Button,
  Chip,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  MenuItem,
  Stack,
  Tooltip,
} from '@mui/material'
import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline'
import SnoozeIcon from '@mui/icons-material/Snooze'
import BlockIcon from '@mui/icons-material/Block'
import EditOutlinedIcon from '@mui/icons-material/EditOutlined'
import AccessTimeIcon from '@mui/icons-material/AccessTime'
import WarningAmberIcon from '@mui/icons-material/WarningAmber'
import type { DoseOccurrence, DoseStatus } from '@/types'
import { useDoseActions } from '@/hooks/useDoseActions'

interface DoseCardProps {
  dose: DoseOccurrence
}

export const DoseCard: React.FC<DoseCardProps> = ({ dose }) => {
  const { markTaken, markSkipped, snooze, correct, isActing } = useDoseActions()
  const [snoozeOpen, setSnoozeOpen] = useState(false)
  const [snoozeMinutes, setSnoozeMinutes] = useState('15')
  const [correctOpen, setCorrectOpen] = useState(false)
  const [correctStatus, setCorrectStatus] = useState<DoseStatus>(dose.status)
  const [correctReason, setCorrectReason] = useState('')

  const dueTime = new Date(dose.dueAtUtc).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })

  const getStatusChip = (status: DoseStatus) => {
    switch (status) {
      case 'TAKEN':
        return <Chip icon={<CheckCircleOutlineIcon />} label="Taken" color="success" size="small" />
      case 'SNOOZED':
        return <Chip icon={<SnoozeIcon />} label="Snoozed" color="warning" size="small" />
      case 'SKIPPED':
        return <Chip icon={<BlockIcon />} label="Skipped" color="default" size="small" />
      case 'MISSED':
        return <Chip icon={<WarningAmberIcon />} label="Missed" color="error" size="small" />
      case 'SCHEDULED':
      default:
        return <Chip icon={<AccessTimeIcon />} label="Scheduled" color="primary" variant="outlined" size="small" />
    }
  }

  const handleSnooze = async () => {
    const minutes = parseInt(snoozeMinutes, 10) || 15
    const snoozeDate = new Date(Date.now() + minutes * 60 * 1000)
    await snooze({ id: dose.id, snoozeUntilUtc: snoozeDate.toISOString() })
    setSnoozeOpen(false)
  }

  const handleCorrect = async () => {
    await correct({ id: dose.id, newStatus: correctStatus, reason: correctReason })
    setCorrectOpen(false)
  }

  const isFinal = dose.status === 'TAKEN' || dose.status === 'SKIPPED' || dose.status === 'MISSED'

  return (
    <Card variant="outlined" sx={{ borderRadius: 3, mb: 2, transition: 'all 0.2s', '&:hover': { boxShadow: 2 } }}>
      <CardContent sx={{ p: 2.5 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
          <Box>
            <Typography variant="h6" component="div" sx={{ fontWeight: 600 }}>
              {dose.medicationName}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              {dose.dosageValue} {dose.dosageUnit} • {dose.form || 'TABLET'}
            </Typography>
          </Box>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            {getStatusChip(dose.status)}
            <Tooltip title="Correct dose record">
              <IconButton size="small" onClick={() => setCorrectOpen(true)} aria-label="Correct dose record">
                <EditOutlinedIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          </Box>
        </Box>

        <Box sx={{ display: 'flex', alignItems: 'center', color: 'text.secondary', mb: 2, gap: 0.5 }}>
          <AccessTimeIcon fontSize="small" />
          <Typography variant="body2">Due at {dueTime}</Typography>
          {dose.status === 'SNOOZED' && dose.snoozedUntilUtc && (
            <Typography variant="body2" color="warning.main" sx={{ ml: 1 }}>
              (Snoozed until {new Date(dose.snoozedUntilUtc).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })})
            </Typography>
          )}
        </Box>

        {!isFinal ? (
          <Stack direction="row" spacing={1.5}>
            <Button
              variant="contained"
              color="success"
              startIcon={<CheckCircleOutlineIcon />}
              onClick={() => markTaken(dose.id)}
              disabled={isActing}
              size="small"
              sx={{ flex: 1, py: 1 }}
            >
              Take
            </Button>
            <Button
              variant="outlined"
              color="warning"
              startIcon={<SnoozeIcon />}
              onClick={() => setSnoozeOpen(true)}
              disabled={isActing}
              size="small"
              sx={{ flex: 1, py: 1 }}
            >
              Snooze
            </Button>
            <Button
              variant="outlined"
              color="inherit"
              startIcon={<BlockIcon />}
              onClick={() => markSkipped(dose.id)}
              disabled={isActing}
              size="small"
              sx={{ flex: 1, py: 1 }}
            >
              Skip
            </Button>
          </Stack>
        ) : (
          <Typography variant="caption" color="text.secondary">
            Response recorded • {dose.responseSource || 'APP'}
          </Typography>
        )}
      </CardContent>

      {/* Snooze Dialog */}
      <Dialog open={snoozeOpen} onClose={() => setSnoozeOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Snooze Reminder</DialogTitle>
        <DialogContent>
          <TextField
            select
            fullWidth
            label="Snooze duration"
            value={snoozeMinutes}
            onChange={(e) => setSnoozeMinutes(e.target.value)}
            sx={{ mt: 1 }}
          >
            <MenuItem value="10">10 minutes</MenuItem>
            <MenuItem value="15">15 minutes</MenuItem>
            <MenuItem value="30">30 minutes</MenuItem>
            <MenuItem value="60">1 hour</MenuItem>
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSnoozeOpen(false)}>Cancel</Button>
          <Button onClick={handleSnooze} variant="contained" color="warning">
            Confirm Snooze
          </Button>
        </DialogActions>
      </Dialog>

      {/* Correct Dialog */}
      <Dialog open={correctOpen} onClose={() => setCorrectOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Correct Dose Status</DialogTitle>
        <DialogContent>
          <TextField
            select
            fullWidth
            label="Corrected Status"
            value={correctStatus}
            onChange={(e) => setCorrectStatus(e.target.value as DoseStatus)}
            sx={{ mt: 1, mb: 2 }}
          >
            <MenuItem value="TAKEN">Taken</MenuItem>
            <MenuItem value="SKIPPED">Skipped</MenuItem>
            <MenuItem value="MISSED">Missed</MenuItem>
            <MenuItem value="SCHEDULED">Scheduled</MenuItem>
          </TextField>
          <TextField
            fullWidth
            label="Reason for correction"
            value={correctReason}
            onChange={(e) => setCorrectReason(e.target.value)}
            multiline
            rows={2}
            placeholder="e.g., Marked taken by mistake"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCorrectOpen(false)}>Cancel</Button>
          <Button onClick={handleCorrect} variant="contained">
            Save Correction
          </Button>
        </DialogActions>
      </Dialog>
    </Card>
  )
}
