import { Outlet } from 'react-router-dom'
import {
  AppBar,
  Box,
  Container,
  Toolbar,
  Typography,
  useScrollTrigger,
  Slide,
} from '@mui/material'
import { Navbar } from './Navbar'

function HideOnScroll({ children }: { children: React.ReactElement }) {
  const trigger = useScrollTrigger()
  return (
    <Slide appear={false} direction="down" in={!trigger}>
      {children}
    </Slide>
  )
}

/**
 * Authenticated application shell layout.
 *
 * Renders:
 * - Top navigation bar (hides on scroll down, returns on scroll up)
 * - Main content area
 *
 * Route children are rendered via <Outlet />.
 */
export function AppLayout() {
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100dvh' }}>
      <HideOnScroll>
        <AppBar position="fixed" color="inherit" elevation={0}>
          <Navbar />
        </AppBar>
      </HideOnScroll>

      {/* Spacer so content starts below the fixed app bar */}
      <Toolbar />

      <Box
        component="main"
        id="main-content"
        sx={{
          flex: 1,
          backgroundColor: 'background.default',
          py: { xs: 2, sm: 3 },
        }}
      >
        <Container
          maxWidth="lg"
          sx={{ px: { xs: 2, sm: 3 } }}
        >
          <Outlet />
        </Container>
      </Box>

      <Box
        component="footer"
        sx={{
          py: 2,
          px: 3,
          backgroundColor: 'background.paper',
          borderTop: 1,
          borderColor: 'divider',
          textAlign: 'center',
        }}
      >
        <Typography variant="caption" color="text.secondary">
          DoseMate supports reminders and tracking. It does not provide medical advice.{' '}
          Follow the instructions of your healthcare professional.
        </Typography>
      </Box>
    </Box>
  )
}
