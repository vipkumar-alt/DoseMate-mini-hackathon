import { useState } from 'react'
import { useSearchParams, useNavigate } from 'react-router-dom'
import {
  Box,
  Typography,
  Paper,
  Button,
  Container,
  Alert,
  CircularProgress,
  Stack,
} from '@mui/material'
import PeopleIcon from '@mui/icons-material/People'
import { caregiversApi } from '@/api/caregivers'
import { useAuth } from '@/hooks/useAuth'

export default function AcceptCaregiverInvitePage() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token') || ''
  const navigate = useNavigate()
  const { isAuthenticated } = useAuth()

  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleAccept = async () => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=/caregiver/accept-invitation?token=${token}`)
      return
    }

    setLoading(true)
    setError(null)
    try {
      await caregiversApi.accept(token)
      setSuccess(true)
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Failed to accept invitation or invitation has expired.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Container maxWidth="sm" sx={{ py: 8 }}>
      <Paper variant="outlined" sx={{ p: 4, borderRadius: 3, textAlign: 'center' }}>
        <Box
          sx={{
            width: 64,
            height: 64,
            borderRadius: '50%',
            bgcolor: 'primary.light',
            color: 'primary.main',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            mx: 'auto',
            mb: 2,
          }}
        >
          <PeopleIcon sx={{ fontSize: 36 }} />
        </Box>

        <Typography variant="h5" fontWeight={700} gutterBottom>
          Caregiver Invitation
        </Typography>

        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          You have been invited to connect as a caregiver on DoseMate.
        </Typography>

        {success ? (
          <Stack spacing={2}>
            <Alert severity="success">You have accepted the caregiver invitation!</Alert>
            <Button variant="contained" onClick={() => navigate('/app/caregivers')}>
              Go to Caregiver Dashboard
            </Button>
          </Stack>
        ) : (
          <Stack spacing={2.5}>
            {error && <Alert severity="error">{error}</Alert>}

            {!token ? (
              <Alert severity="error">Invalid or missing invitation token.</Alert>
            ) : (
              <Button
                variant="contained"
                size="large"
                fullWidth
                onClick={handleAccept}
                disabled={loading}
              >
                {loading ? <CircularProgress size={24} color="inherit" /> : 'Accept & Connect'}
              </Button>
            )}
          </Stack>
        )}
      </Paper>
    </Container>
  )
}
