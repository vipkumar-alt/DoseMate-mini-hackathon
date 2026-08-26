import React, { useState } from 'react'
import { Link as RouterLink, useNavigate } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Container,
  Divider,
  Paper,
  Stack,
  TextField,
  Typography,
  CircularProgress,
  MenuItem,
} from '@mui/material'
import MedicationIcon from '@mui/icons-material/Medication'
import PersonAddOutlinedIcon from '@mui/icons-material/PersonAddOutlined'
import { useAuth } from '@/hooks/useAuth'
import { getErrorMessage } from '@/api/client'

const COMMON_TIMEZONES = [
  'UTC',
  'America/New_York',
  'America/Chicago',
  'America/Denver',
  'America/Los_Angeles',
  'Europe/London',
  'Europe/Paris',
  'Asia/Kolkata',
  'Asia/Tokyo',
  'Asia/Singapore',
  'Australia/Sydney',
]

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [displayName, setDisplayName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [timezone, setTimezone] = useState(
    Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC'
  )
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)

    try {
      await register({
        displayName,
        email,
        password,
        timezone,
      })
      navigate('/onboarding', { replace: true })
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Box
      sx={{
        minHeight: '100dvh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        bgcolor: 'background.default',
        py: 4,
        px: 2,
      }}
    >
      <Container maxWidth="xs">
        {/* Brand */}
        <Stack alignItems="center" gap={1} mb={4}>
          <Box
            sx={{
              width: 56,
              height: 56,
              borderRadius: '50%',
              bgcolor: 'primary.main',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <MedicationIcon sx={{ color: 'white', fontSize: 32 }} />
          </Box>
          <Typography variant="h5" fontWeight={700} color="primary">
            DoseMate
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Create your account
          </Typography>
        </Stack>

        <Paper elevation={0} sx={{ p: 4, border: 1, borderColor: 'divider', borderRadius: 3 }}>
          <Stack gap={2} component="form" onSubmit={handleSubmit} noValidate>
            {error && <Alert severity="error">{error}</Alert>}

            <TextField
              id="register-name"
              label="Full Name / Preferred Name"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              fullWidth
              required
            />

            <TextField
              id="register-email"
              label="Email address"
              type="email"
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              fullWidth
              required
            />

            <TextField
              id="register-password"
              label="Password (min 8 characters)"
              type="password"
              autoComplete="new-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              fullWidth
              required
              helperText="Must be at least 8 characters"
            />

            <TextField
              id="register-timezone"
              select
              label="Timezone"
              value={timezone}
              onChange={(e) => setTimezone(e.target.value)}
              fullWidth
              required
              helperText="Used to accurately deliver reminders at your local time"
            >
              {COMMON_TIMEZONES.includes(timezone) ? null : (
                <MenuItem value={timezone}>{timezone}</MenuItem>
              )}
              {COMMON_TIMEZONES.map((tz) => (
                <MenuItem key={tz} value={tz}>
                  {tz}
                </MenuItem>
              ))}
            </TextField>

            <Button
              type="submit"
              variant="contained"
              fullWidth
              size="large"
              startIcon={loading ? <CircularProgress size={20} color="inherit" /> : <PersonAddOutlinedIcon />}
              disabled={loading || !email || password.length < 8 || !displayName}
              sx={{ mt: 1 }}
            >
              {loading ? 'Creating account…' : 'Create Account'}
            </Button>
          </Stack>
        </Paper>

        <Divider sx={{ my: 3 }}>
          <Typography variant="caption" color="text.secondary">
            Already have an account?
          </Typography>
        </Divider>

        <Button
          component={RouterLink}
          to="/login"
          variant="outlined"
          fullWidth
          size="large"
        >
          Sign in
        </Button>
      </Container>
    </Box>
  )
}
