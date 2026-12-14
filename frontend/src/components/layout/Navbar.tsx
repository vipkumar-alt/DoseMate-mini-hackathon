import { useState } from 'react'
import { Link as RouterLink, useLocation, useNavigate } from 'react-router-dom'
import {
  Avatar,
  Box,
  Button,
  Divider,
  IconButton,
  ListItemIcon,
  Menu,
  MenuItem,
  Toolbar,
  Tooltip,
  Typography,
  useMediaQuery,
  useTheme,
} from '@mui/material'
import MedicationIcon from '@mui/icons-material/Medication'
import DashboardIcon from '@mui/icons-material/Dashboard'
import LocalPharmacyIcon from '@mui/icons-material/LocalPharmacy'
import HistoryIcon from '@mui/icons-material/History'
import AssessmentIcon from '@mui/icons-material/Assessment'
import GroupIcon from '@mui/icons-material/Group'
import Inventory2Icon from '@mui/icons-material/Inventory2'
import PersonIcon from '@mui/icons-material/Person'
import SmartToyIcon from '@mui/icons-material/SmartToy'
import LogoutIcon from '@mui/icons-material/Logout'
import { useAuth } from '@/hooks/useAuth'

interface NavItem {
  label: string
  to: string
  icon: React.ReactElement
}

const NAV_ITEMS: NavItem[] = [
  { label: 'Today', to: '/app', icon: <DashboardIcon /> },
  { label: 'Medications', to: '/app/medications', icon: <LocalPharmacyIcon /> },
  { label: 'History', to: '/app/history', icon: <HistoryIcon /> },
  { label: 'Adherence', to: '/app/adherence', icon: <AssessmentIcon /> },
  { label: 'Assistant', to: '/app/assistant', icon: <SmartToyIcon /> },
  { label: 'Caregivers', to: '/app/caregivers', icon: <GroupIcon /> },
  { label: 'Refills', to: '/app/refills', icon: <Inventory2Icon /> },
]

export function Navbar() {
  const theme = useTheme()
  const isMobile = useMediaQuery(theme.breakpoints.down('md'))
  const location = useLocation()
  const navigate = useNavigate()
  const { user, logout } = useAuth()
  const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null)

  const handleAvatarClick = (e: React.MouseEvent<HTMLElement>) =>
    setAnchorEl(e.currentTarget)
  const handleClose = () => setAnchorEl(null)

  const handleLogout = async () => {
    handleClose()
    await logout()
    navigate('/login')
  }

  const isActive = (to: string) =>
    to === '/app' ? location.pathname === '/app' : location.pathname.startsWith(to)

  const userInitial = user?.displayName ? user.displayName.charAt(0).toUpperCase() : user?.email ? user.email.charAt(0).toUpperCase() : 'U'

  return (
    <Toolbar sx={{ gap: 1 }}>
      {/* Brand */}
      <Box
        component={RouterLink}
        to="/app"
        sx={{
          display: 'flex',
          alignItems: 'center',
          gap: 1,
          textDecoration: 'none',
          color: 'inherit',
          mr: 2,
        }}
      >
        <MedicationIcon color="primary" />
        <Typography
          variant="h6"
          fontWeight={700}
          color="primary"
          sx={{ display: { xs: 'none', sm: 'block' } }}
        >
          DoseMate
        </Typography>
      </Box>

      {/* Nav links */}
      <Box sx={{ display: 'flex', gap: 0.5, flex: 1, overflowX: 'auto' }}>
        {NAV_ITEMS.map((item) =>
          isMobile ? (
            <Tooltip key={item.to} title={item.label}>
              <IconButton
                component={RouterLink}
                to={item.to}
                color={isActive(item.to) ? 'primary' : 'default'}
                aria-label={item.label}
              >
                {item.icon}
              </IconButton>
            </Tooltip>
          ) : (
            <Button
              key={item.to}
              component={RouterLink}
              to={item.to}
              startIcon={item.icon}
              color={isActive(item.to) ? 'primary' : 'inherit'}
              variant={isActive(item.to) ? 'contained' : 'text'}
              size="small"
              sx={{ minHeight: 36, whiteSpace: 'nowrap' }}
            >
              {item.label}
            </Button>
          )
        )}
      </Box>

      {/* User avatar menu */}
      <Tooltip title={user?.displayName || user?.email || 'Account'}>
        <IconButton onClick={handleAvatarClick} aria-label="Open account menu">
          <Avatar sx={{ width: 36, height: 36, bgcolor: 'primary.main', fontSize: 14, fontWeight: 700 }}>
            {userInitial}
          </Avatar>
        </IconButton>
      </Tooltip>

      <Menu
        anchorEl={anchorEl}
        open={Boolean(anchorEl)}
        onClose={handleClose}
        transformOrigin={{ horizontal: 'right', vertical: 'top' }}
        anchorOrigin={{ horizontal: 'right', vertical: 'bottom' }}
        PaperProps={{ sx: { minWidth: 200, mt: 1, borderRadius: 2 } }}
      >
        <Box sx={{ px: 2, py: 1 }}>
          <Typography variant="subtitle2" fontWeight={600}>
            {user?.displayName || 'User'}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            {user?.email}
          </Typography>
        </Box>
        <Divider />
        <MenuItem component={RouterLink} to="/app/settings" onClick={handleClose}>
          <ListItemIcon><PersonIcon fontSize="small" /></ListItemIcon>
          Profile & Settings
        </MenuItem>
        <Divider />
        <MenuItem onClick={handleLogout} sx={{ color: 'error.main' }}>
          <ListItemIcon><LogoutIcon fontSize="small" color="error" /></ListItemIcon>
          Sign out
        </MenuItem>
      </Menu>
    </Toolbar>
  )
}
