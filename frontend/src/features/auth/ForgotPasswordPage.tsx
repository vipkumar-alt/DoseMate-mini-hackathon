import React, { useState } from 'react'
import { Link as RouterLink } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Container,
  Paper,
  Stack,
  TextField,
  Typography,
  CircularProgress,
} from '@mui/material'
import MedicationIcon from '@mui/icons-material/Medication'
import { authApi } from '@/api/auth'
import { getErrorMessage } from '@/api/client'

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('')
  const [loading, setLoading] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)

    try {
      await authApi.forgotPassword(email)
      setSubmitted(true)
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
            Reset your password
          </Typography>
        </Stack>

        <Paper elevation={0} sx={{ p: 4, border: 1, borderColor: 'divider', borderRadius: 3 }}>
          {submitted ? (
            <Stack gap={2}>
              <Alert severity="success">
                If an account exists for {email}, a password reset link has been sent. Please check your inbox.
              </Alert>
              <Button component={RouterLink} to="/login" variant="contained" fullWidth>
                Back to Sign in
              </Button>
            </Stack>
          ) : (
            <Stack gap={2.5} component="form" onSubmit={handleSubmit} noValidate>
              {error && <Alert severity="error">{error}</Alert>}
              <Typography variant="body2" color="text.secondary">
                Enter your email address and we will send you a link to reset your password.
              </Typography>
              <TextField
                label="Email address"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                fullWidth
                required
              />
              <Button
                type="submit"
                variant="contained"
                fullWidth
                size="large"
                disabled={loading || !email}
              >
                {loading ? <CircularProgress size={24} color="inherit" /> : 'Send Reset Link'}
              </Button>
              <Button component={RouterLink} to="/login" variant="text" size="small">
                ← Back to Sign in
              </Button>
            </Stack>
          )}
        </Paper>
      </Container>
    </Box>
  )
}
