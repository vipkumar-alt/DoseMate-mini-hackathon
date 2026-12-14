import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Typography,
  Paper,
  Button,
  Grid,
  Card,
  CardContent,
  CardActions,
  Chip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Stack,
  Alert,
  CircularProgress,
  Divider,
} from '@mui/material'
import PersonAddIcon from '@mui/icons-material/PersonAdd'
import PeopleIcon from '@mui/icons-material/People'
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline'

import { caregiversApi } from '@/api/caregivers'

export default function CaregiversPage() {
  const queryClient = useQueryClient()
  const [inviteOpen, setInviteOpen] = useState(false)
  const [inviteEmail, setInviteEmail] = useState('')
  const [error, setError] = useState<string | null>(null)

  const { data: myCaregivers, isLoading: loadingCaregivers } = useQuery({
    queryKey: ['myCaregivers'],
    queryFn: caregiversApi.list,
  })

  const { data: sharedUsers, isLoading: loadingShared } = useQuery({
    queryKey: ['sharedUsers'],
    queryFn: caregiversApi.getSharedUsers,
  })

  const inviteMutation = useMutation({
    mutationFn: (email: string) =>
      caregiversApi.invite({
        email,
        permissions: {
          viewMedications: true,
          viewAdherence: true,
          viewHistory: true,
        },
        alertPolicy: {
          consecutiveMissedDoses: 2,
          enabled: true,
        },
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['myCaregivers'] })
      setInviteOpen(false)
      setInviteEmail('')
    },
    onError: (err: any) => {
      setError(err?.response?.data?.message || 'Failed to send invitation')
    },
  })

  const revokeMutation = useMutation({
    mutationFn: caregiversApi.revoke,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['myCaregivers'] }),
  })

  return (
    <Box sx={{ py: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3, flexWrap: 'wrap', gap: 2 }}>
        <div>
          <Typography variant="h4" fontWeight={700}>
            Caregivers & Sharing
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Securely invite family or caregivers to view your medication adherence and receive alerts.
          </Typography>
        </div>
        <Button
          variant="contained"
          startIcon={<PersonAddIcon />}
          onClick={() => setInviteOpen(true)}
        >
          Invite Caregiver
        </Button>
      </Box>

      {/* Trusted Caregivers section */}
      <Typography variant="h6" fontWeight={700} sx={{ mb: 2 }}>
        My Trusted Caregivers
      </Typography>

      {loadingCaregivers ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
          <CircularProgress />
        </Box>
      ) : myCaregivers && myCaregivers.length > 0 ? (
        <Grid container spacing={2.5} sx={{ mb: 5 }}>
          {myCaregivers.map((cg) => (
            <Grid item xs={12} sm={6} key={cg.id}>
              <Card variant="outlined" sx={{ borderRadius: 3 }}>
                <CardContent>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1 }}>
                    <Typography variant="h6" fontWeight={600}>
                      {cg.invitationEmail}
                    </Typography>
                    <Chip
                      label={cg.status}
                      color={cg.status === 'ACTIVE' ? 'success' : cg.status === 'PENDING' ? 'warning' : 'default'}
                      size="small"
                    />
                  </Box>
                  <Typography variant="body2" color="text.secondary">
                    Alert policy: Notify after 2 consecutive missed doses
                  </Typography>
                </CardContent>
                <CardActions sx={{ justifyContent: 'flex-end', px: 2, pb: 2 }}>
                  {cg.status !== 'REVOKED' && (
                    <Button
                      size="small"
                      color="error"
                      startIcon={<DeleteOutlineIcon />}
                      onClick={() => revokeMutation.mutate(cg.id)}
                    >
                      Revoke Access
                    </Button>
                  )}
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      ) : (
        <Paper variant="outlined" sx={{ p: 4, textAlign: 'center', borderRadius: 3, mb: 5 }}>
          <PeopleIcon sx={{ fontSize: 40, color: 'text.secondary', mb: 1 }} />
          <Typography variant="subtitle1" color="text.secondary">
            You haven't invited any caregivers yet.
          </Typography>
        </Paper>
      )}

      {/* People who share with me */}
      <Typography variant="h6" fontWeight={700} sx={{ mb: 2 }}>
        People Sharing With You
      </Typography>

      {loadingShared ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
          <CircularProgress />
        </Box>
      ) : sharedUsers && sharedUsers.length > 0 ? (
        <Grid container spacing={2.5}>
          {sharedUsers.map((su) => (
            <Grid item xs={12} sm={6} key={su.userId}>
              <Card variant="outlined" sx={{ borderRadius: 3 }}>
                <CardContent>
                  <Typography variant="h6" fontWeight={700}>
                    {su.displayName || su.email}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                    {su.email}
                  </Typography>
                  <Divider sx={{ my: 1.5 }} />
                  <Stack direction="row" spacing={2} sx={{ mb: 1 }}>
                    <Box>
                      <Typography variant="caption" color="text.secondary">7-Day Adherence</Typography>
                      <Typography variant="h6" color="primary.main">{su.adherenceRate7d}%</Typography>
                    </Box>
                    <Box>
                      <Typography variant="caption" color="text.secondary">Today's Doses</Typography>
                      <Typography variant="h6">{su.todayTakenCount} / {su.todayDosesCount} taken</Typography>
                    </Box>
                  </Stack>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      ) : (
        <Paper variant="outlined" sx={{ p: 4, textAlign: 'center', borderRadius: 3 }}>
          <Typography variant="subtitle1" color="text.secondary">
            No one is currently sharing their medication schedule with you.
          </Typography>
        </Paper>
      )}

      {/* Invite Dialog */}
      <Dialog open={inviteOpen} onClose={() => setInviteOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Invite a Trusted Caregiver</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Enter your caregiver's email. They will receive an invitation link to view your adherence status.
          </Typography>
          <TextField
            autoFocus
            label="Caregiver's Email"
            type="email"
            value={inviteEmail}
            onChange={(e) => setInviteEmail(e.target.value)}
            fullWidth
            required
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setInviteOpen(false)}>Cancel</Button>
          <Button
            variant="contained"
            onClick={() => inviteMutation.mutate(inviteEmail)}
            disabled={!inviteEmail || inviteMutation.isPending}
          >
            Send Invitation
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
