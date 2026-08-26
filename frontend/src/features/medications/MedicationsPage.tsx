import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Link as RouterLink, useNavigate } from 'react-router-dom'
import {
  Box,
  Typography,
  Button,
  Grid,
  Card,
  CardContent,
  CardActions,
  Chip,
  IconButton,
  Tabs,
  Tab,
  Stack,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
  Alert,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import PauseIcon from '@mui/icons-material/Pause'
import PlayArrowIcon from '@mui/icons-material/PlayArrow'
import ArchiveIcon from '@mui/icons-material/Archive'
import EditIcon from '@mui/icons-material/Edit'
import WarningAmberIcon from '@mui/icons-material/WarningAmber'

import { medicationsApi } from '@/api/medications'
import type { Medication } from '@/types'

export default function MedicationsPage() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [tab, setTab] = useState<'ACTIVE' | 'PAUSED' | 'ARCHIVED'>('ACTIVE')
  const [archiveTarget, setArchiveTarget] = useState<Medication | null>(null)

  const { data, isLoading, error } = useQuery({
    queryKey: ['medications', tab],
    queryFn: () => medicationsApi.list(tab),
  })

  const pauseMutation = useMutation({
    mutationFn: medicationsApi.pause,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['medications'] }),
  })

  const resumeMutation = useMutation({
    mutationFn: medicationsApi.resume,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['medications'] }),
  })

  const archiveMutation = useMutation({
    mutationFn: medicationsApi.archive,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['medications'] })
      setArchiveTarget(null)
    },
  })

  const meds = data?.content || []

  return (
    <Box sx={{ py: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3, flexWrap: 'wrap', gap: 2 }}>
        <div>
          <Typography variant="h4" fontWeight={700}>
            Medications
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Manage your prescriptions, vitamins, and supplements.
          </Typography>
        </div>
        <Button
          component={RouterLink}
          to="/app/medications/new"
          variant="contained"
          startIcon={<AddIcon />}
        >
          Add Medication
        </Button>
      </Box>

      <Tabs value={tab} onChange={(_, val) => setTab(val)} sx={{ mb: 3 }}>
        <Tab label="Active" value="ACTIVE" />
        <Tab label="Paused" value="PAUSED" />
        <Tab label="Archived" value="ARCHIVED" />
      </Tabs>

      {isLoading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
          <CircularProgress />
        </Box>
      ) : error ? (
        <Alert severity="error">Failed to load medications.</Alert>
      ) : meds.length === 0 ? (
        <Card variant="outlined" sx={{ p: 5, textAlign: 'center', borderRadius: 3 }}>
          <Typography variant="h6" color="text.secondary" gutterBottom>
            No {tab.toLowerCase()} medications found
          </Typography>
          {tab === 'ACTIVE' && (
            <Button component={RouterLink} to="/app/medications/new" variant="contained" startIcon={<AddIcon />} sx={{ mt: 2 }}>
              Add a Medication
            </Button>
          )}
        </Card>
      ) : (
        <Grid container spacing={2.5}>
          {meds.map((med) => {
            const isLowSupply =
              med.quantityRemaining != null &&
              med.refillThreshold != null &&
              med.quantityRemaining <= med.refillThreshold

            return (
              <Grid item xs={12} sm={6} md={4} key={med.id}>
                <Card
                  variant="outlined"
                  sx={{
                    height: '100%',
                    display: 'flex',
                    flexDirection: 'column',
                    borderRadius: 3,
                    transition: 'all 0.2s',
                    '&:hover': { boxShadow: 2 },
                  }}
                >
                  <CardContent sx={{ flexGrow: 1 }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
                      <Typography variant="h6" fontWeight={700}>
                        {med.name}
                      </Typography>
                      <Chip
                        label={med.form}
                        size="small"
                        variant="outlined"
                        color="primary"
                      />
                    </Box>

                    <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
                      Dosage: <strong>{med.dosageValue} {med.dosageUnit}</strong>
                    </Typography>

                    {med.instructions && (
                      <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                        Instructions: {med.instructions}
                      </Typography>
                    )}

                    {med.quantityRemaining != null && (
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, mt: 1 }}>
                        <Typography variant="body2" color={isLowSupply ? 'error.main' : 'text.secondary'}>
                          Supply: {med.quantityRemaining} left
                        </Typography>
                        {isLowSupply && (
                          <WarningAmberIcon color="error" fontSize="small" />
                        )}
                      </Box>
                    )}
                  </CardContent>

                  <CardActions sx={{ justifyContent: 'space-between', px: 2, pb: 2 }}>
                    <Button size="small" onClick={() => navigate(`/app/medications/${med.id}`)}>
                      Details
                    </Button>

                    <Stack direction="row" spacing={0.5}>
                      <IconButton size="small" onClick={() => navigate(`/app/medications/${med.id}/edit`)} title="Edit">
                        <EditIcon fontSize="small" />
                      </IconButton>

                      {med.status === 'ACTIVE' && (
                        <IconButton size="small" onClick={() => pauseMutation.mutate(med.id)} title="Pause reminders">
                          <PauseIcon fontSize="small" />
                        </IconButton>
                      )}

                      {med.status === 'PAUSED' && (
                        <IconButton size="small" onClick={() => resumeMutation.mutate(med.id)} title="Resume reminders">
                          <PlayArrowIcon fontSize="small" />
                        </IconButton>
                      )}

                      {med.status !== 'ARCHIVED' && (
                        <IconButton size="small" color="error" onClick={() => setArchiveTarget(med)} title="Archive">
                          <ArchiveIcon fontSize="small" />
                        </IconButton>
                      )}
                    </Stack>
                  </CardActions>
                </Card>
              </Grid>
            )
          })}
        </Grid>
      )}

      {/* Archive Confirmation Dialog */}
      <Dialog open={!!archiveTarget} onClose={() => setArchiveTarget(null)}>
        <DialogTitle>Archive {archiveTarget?.name}?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Archiving will stop all future reminders for this medication. Your past adherence history will remain intact.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setArchiveTarget(null)}>Cancel</Button>
          <Button
            onClick={() => archiveTarget && archiveMutation.mutate(archiveTarget.id)}
            color="error"
            variant="contained"
          >
            Archive Medication
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
