import { Link as RouterLink } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Container,
  Grid,
  Stack,
  Typography,
  useMediaQuery,
  useTheme,
} from '@mui/material'
import MedicationIcon from '@mui/icons-material/Medication'
import NotificationsActiveIcon from '@mui/icons-material/NotificationsActive'
import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline'
import BarChartIcon from '@mui/icons-material/BarChart'
import GroupIcon from '@mui/icons-material/Group'
import PhoneAndroidIcon from '@mui/icons-material/PhoneAndroid'
import SecurityIcon from '@mui/icons-material/Security'
import HealthAndSafetyIcon from '@mui/icons-material/HealthAndSafety'
import ArrowForwardIcon from '@mui/icons-material/ArrowForward'

// ── Feature cards ──────────────────────────────────────────────────────────
const FEATURES = [
  {
    icon: <NotificationsActiveIcon sx={{ fontSize: 36, color: 'primary.main' }} />,
    title: 'Smart Reminders',
    description:
      'Get notified at the right time, every time. Reminders adapt to your schedule with Taken, Snooze, and Skip actions right from the notification.',
  },
  {
    icon: <CheckCircleOutlineIcon sx={{ fontSize: 36, color: 'success.main' }} />,
    title: 'Dose Tracking',
    description:
      'Record every dose with a tap. Missed doses are automatically detected. Correct accidental responses with a full audit trail.',
  },
  {
    icon: <BarChartIcon sx={{ fontSize: 36, color: 'secondary.main' }} />,
    title: 'Adherence Reports',
    description:
      'See your 7-day and 30-day adherence trends. Understand which medications you take consistently and where you need support.',
  },
  {
    icon: <GroupIcon sx={{ fontSize: 36, color: 'info.main' }} />,
    title: 'Caregiver Alerts',
    description:
      'Invite a trusted family member or caregiver. They receive alerts only after repeated missed doses — and only what you choose to share.',
  },
  {
    icon: <PhoneAndroidIcon sx={{ fontSize: 36, color: 'warning.main' }} />,
    title: 'Works Offline',
    description:
      'Installable as a PWA on your phone or tablet. Your today dashboard loads instantly even without a connection.',
  },
  {
    icon: <SecurityIcon sx={{ fontSize: 36, color: 'error.main' }} />,
    title: 'Private by Default',
    description:
      'Your medication names never appear on the lock screen unless you choose to enable it. Data is encrypted in transit and at rest.',
  },
]

// ── How it works steps ────────────────────────────────────────────────────
const STEPS = [
  {
    step: '1',
    title: 'Add your medications',
    description:
      'Enter the name, dosage, form, and a schedule — daily, specific weekdays, or every N hours.',
  },
  {
    step: '2',
    title: 'Get reminded',
    description:
      'DoseMate sends a push notification at each scheduled time. Tap Taken, Snooze, or Skip directly from the notification.',
  },
  {
    step: '3',
    title: 'Track your adherence',
    description:
      'Review your today dashboard, weekly streak, and monthly summary. Share access with a caregiver if you need extra support.',
  },
]

/**
 * Public landing page.
 *
 * Sections:
 * 1. Hero — headline, tagline, CTAs
 * 2. Medical disclaimer
 * 3. Features
 * 4. How it works
 * 5. CTA banner
 * 6. Footer
 */
export default function LandingPage() {
  const theme = useTheme()
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'))

  return (
    <Box>
      {/* ── Hero section ──────────────────────────────────────────────── */}
      <Box
        sx={{
          background: `linear-gradient(135deg,
            ${theme.palette.primary.dark} 0%,
            ${theme.palette.primary.main} 45%,
            ${theme.palette.secondary.main} 100%)`,
          color: 'white',
          py: { xs: 10, md: 14 },
          position: 'relative',
          overflow: 'hidden',
          '&::before': {
            content: '""',
            position: 'absolute',
            inset: 0,
            backgroundImage:
              'radial-gradient(ellipse at 80% 50%, rgba(255,255,255,0.08) 0%, transparent 60%)',
          },
        }}
      >
        <Container maxWidth="md" sx={{ position: 'relative', textAlign: 'center' }}>
          {/* Brand */}
          <Stack direction="row" justifyContent="center" alignItems="center" gap={1.5} mb={4}>
            <MedicationIcon sx={{ fontSize: 48 }} />
            <Typography variant="h3" fontWeight={800} component="span">
              DoseMate
            </Typography>
          </Stack>

          <Chip
            label="Medication Reminder & Adherence Companion"
            size="small"
            sx={{
              bgcolor: 'rgba(255,255,255,0.18)',
              color: 'white',
              fontWeight: 600,
              mb: 3,
              backdropFilter: 'blur(8px)',
            }}
          />

          <Typography
            variant={isMobile ? 'h4' : 'h2'}
            fontWeight={800}
            gutterBottom
            sx={{ lineHeight: 1.15 }}
          >
            Never miss a dose. <br />
            Stay on track, every day.
          </Typography>

          <Typography
            variant="h6"
            sx={{ opacity: 0.85, mb: 5, maxWidth: 560, mx: 'auto', fontWeight: 400 }}
          >
            Simple, accessible reminders. Effortless dose tracking. Clear adherence reports.
            Optional caregiver alerts.
          </Typography>

          <Stack
            direction={{ xs: 'column', sm: 'row' }}
            gap={2}
            justifyContent="center"
          >
            <Button
              component={RouterLink}
              to="/register"
              variant="contained"
              size="large"
              endIcon={<ArrowForwardIcon />}
              sx={{
                bgcolor: 'white',
                color: 'primary.dark',
                '&:hover': { bgcolor: 'rgba(255,255,255,0.9)' },
                px: 4,
                fontWeight: 700,
              }}
            >
              Get started — it's free
            </Button>
            <Button
              component={RouterLink}
              to="/login"
              variant="outlined"
              size="large"
              sx={{
                borderColor: 'rgba(255,255,255,0.6)',
                color: 'white',
                '&:hover': {
                  borderColor: 'white',
                  bgcolor: 'rgba(255,255,255,0.1)',
                },
                px: 4,
              }}
            >
              Sign in
            </Button>
          </Stack>
        </Container>
      </Box>

      {/* ── Medical disclaimer ─────────────────────────────────────────── */}
      <Box sx={{ bgcolor: 'grey.100', py: 2, px: 3 }}>
        <Container maxWidth="md">
          <Alert
            icon={<HealthAndSafetyIcon />}
            severity="info"
            variant="outlined"
            sx={{ borderRadius: 2 }}
          >
            <strong>Medical disclaimer:</strong> DoseMate supports reminders and tracking. It does
            not provide medical advice, diagnosis, dosage recommendations, or drug-interaction
            conclusions. Always follow the instructions of your healthcare professional.
          </Alert>
        </Container>
      </Box>

      {/* ── Features ──────────────────────────────────────────────────── */}
      <Box sx={{ py: { xs: 8, md: 12 }, bgcolor: 'background.default' }}>
        <Container maxWidth="lg">
          <Box textAlign="center" mb={7}>
            <Typography variant="overline" color="primary" fontWeight={700} letterSpacing={2}>
              Features
            </Typography>
            <Typography variant="h3" fontWeight={700} mt={1}>
              Everything you need to stay on track
            </Typography>
          </Box>

          <Grid container spacing={3}>
            {FEATURES.map((feature) => (
              <Grid item xs={12} sm={6} md={4} key={feature.title}>
                <Card
                  sx={{
                    height: '100%',
                    p: 1,
                    className: 'dm-fade-in',
                    '&:hover': { transform: 'translateY(-4px)' },
                    transition: 'all 0.25s ease',
                  }}
                >
                  <CardContent>
                    <Box mb={2}>{feature.icon}</Box>
                    <Typography variant="h6" fontWeight={700} gutterBottom>
                      {feature.title}
                    </Typography>
                    <Typography variant="body2" color="text.secondary" lineHeight={1.65}>
                      {feature.description}
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </Container>
      </Box>

      {/* ── How it works ──────────────────────────────────────────────── */}
      <Box sx={{ py: { xs: 8, md: 12 }, bgcolor: 'background.paper' }}>
        <Container maxWidth="md">
          <Box textAlign="center" mb={7}>
            <Typography variant="overline" color="secondary" fontWeight={700} letterSpacing={2}>
              How it works
            </Typography>
            <Typography variant="h3" fontWeight={700} mt={1}>
              Up and running in minutes
            </Typography>
          </Box>

          <Stack gap={4}>
            {STEPS.map((step) => (
              <Stack
                key={step.step}
                direction={{ xs: 'column', sm: 'row' }}
                gap={3}
                alignItems={{ sm: 'flex-start' }}
              >
                <Box
                  sx={{
                    width: 56,
                    height: 56,
                    borderRadius: '50%',
                    background: `linear-gradient(135deg, ${theme.palette.primary.main}, ${theme.palette.secondary.main})`,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0,
                    color: 'white',
                    fontWeight: 800,
                    fontSize: 20,
                  }}
                >
                  {step.step}
                </Box>
                <Box>
                  <Typography variant="h6" fontWeight={700} gutterBottom>
                    {step.title}
                  </Typography>
                  <Typography variant="body1" color="text.secondary">
                    {step.description}
                  </Typography>
                </Box>
              </Stack>
            ))}
          </Stack>
        </Container>
      </Box>

      {/* ── CTA Banner ────────────────────────────────────────────────── */}
      <Box
        sx={{
          py: { xs: 8, md: 10 },
          background: `linear-gradient(135deg,
            ${theme.palette.secondary.dark},
            ${theme.palette.secondary.main})`,
          color: 'white',
          textAlign: 'center',
        }}
      >
        <Container maxWidth="sm">
          <Typography variant="h4" fontWeight={700} gutterBottom>
            Ready to start?
          </Typography>
          <Typography variant="body1" sx={{ opacity: 0.85, mb: 4 }}>
            Create a free account and add your first medication in under 2 minutes.
          </Typography>
          <Button
            component={RouterLink}
            to="/register"
            variant="contained"
            size="large"
            endIcon={<ArrowForwardIcon />}
            sx={{
              bgcolor: 'white',
              color: 'secondary.dark',
              '&:hover': { bgcolor: 'rgba(255,255,255,0.9)' },
              px: 5,
              fontWeight: 700,
            }}
          >
            Create free account
          </Button>
        </Container>
      </Box>

      {/* ── Footer ────────────────────────────────────────────────────── */}
      <Box
        component="footer"
        sx={{ py: 4, px: 3, bgcolor: 'grey.900', color: 'grey.400', textAlign: 'center' }}
      >
        <Stack direction="row" justifyContent="center" alignItems="center" gap={1} mb={1}>
          <MedicationIcon sx={{ fontSize: 20, color: 'grey.300' }} />
          <Typography variant="body2" color="grey.300" fontWeight={700}>
            DoseMate
          </Typography>
        </Stack>
        <Typography variant="caption">
          &copy; {new Date().getFullYear()} DoseMate. Reminder and tracking tool only.
          Not medical advice.
        </Typography>
      </Box>
    </Box>
  )
}
