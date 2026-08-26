import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Box,
  Button,
  Container,
  Paper,
  Stack,
  Typography,
  Alert,
  Stepper,
  Step,
  StepLabel,
} from '@mui/material'
import NotificationsActiveOutlinedIcon from '@mui/icons-material/NotificationsActiveOutlined'
import HealthAndSafetyOutlinedIcon from '@mui/icons-material/HealthAndSafetyOutlined'
import CheckCircleOutlinedIcon from '@mui/icons-material/CheckCircleOutlined'
import { notificationsApi } from '@/api/notifications'

export default function OnboardingPage() {
  const navigate = useNavigate()
  const [activeStep, setActiveStep] = useState(0)

  const requestNotificationPermission = async () => {
    if ('Notification' in window) {
      const perm = await Notification.requestPermission()
      if (perm === 'granted') {
        await notificationsApi.registerDevice('web-push-' + Math.random().toString(36).substring(2), 'WEB')
      }
    }
    setActiveStep(1)
  }

  return (
    <Container maxWidth="sm" sx={{ py: 6 }}>
      <Paper elevation={0} sx={{ p: 4, borderRadius: 4, border: 1, borderColor: 'divider' }}>
        <Typography variant="h5" fontWeight={700} textAlign="center" gutterBottom color="primary">
          Welcome to DoseMate
        </Typography>
        <Typography variant="body2" color="text.secondary" textAlign="center" sx={{ mb: 4 }}>
          Let's set up your personalized medication companion.
        </Typography>

        <Stepper activeStep={activeStep} alternativeLabel sx={{ mb: 4 }}>
          <Step>
            <StepLabel>Notifications</StepLabel>
          </Step>
          <Step>
            <StepLabel>Safety Notice</StepLabel>
          </Step>
        </Stepper>

        {activeStep === 0 && (
          <Stack spacing={3} alignItems="center" textAlign="center">
            <Box
              sx={{
                width: 72,
                height: 72,
                borderRadius: '50%',
                bgcolor: 'primary.light',
                color: 'primary.main',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <NotificationsActiveOutlinedIcon sx={{ fontSize: 36 }} />
            </Box>
            <Typography variant="h6" fontWeight={600}>
              Enable Medication Reminders
            </Typography>
            <Typography variant="body2" color="text.secondary">
              DoseMate sends timely reminders when your medication is due so you never miss a dose.
            </Typography>

            <Button
              variant="contained"
              size="large"
              fullWidth
              onClick={requestNotificationPermission}
              sx={{ py: 1.5 }}
            >
              Enable Browser Notifications
            </Button>
            <Button variant="text" color="inherit" onClick={() => setActiveStep(1)}>
              Skip for now
            </Button>
          </Stack>
        )}

        {activeStep === 1 && (
          <Stack spacing={3}>
            <Box
              sx={{
                width: 72,
                height: 72,
                borderRadius: '50%',
                bgcolor: 'warning.light',
                color: 'warning.dark',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                mx: 'auto',
              }}
            >
              <HealthAndSafetyOutlinedIcon sx={{ fontSize: 36 }} />
            </Box>

            <Typography variant="h6" fontWeight={600} textAlign="center">
              Health & Safety Notice
            </Typography>

            <Alert severity="info" variant="outlined" sx={{ borderRadius: 2 }}>
              DoseMate is a reminder and tracking companion. It does not provide medical advice, diagnosis, or clinical decisions.
              Always follow the guidance of your healthcare provider.
            </Alert>

            <Button
              variant="contained"
              size="large"
              fullWidth
              startIcon={<CheckCircleOutlinedIcon />}
              onClick={() => navigate('/app', { replace: true })}
              sx={{ py: 1.5 }}
            >
              I Understand & Get Started
            </Button>
          </Stack>
        )}
      </Paper>
    </Container>
  )
}
