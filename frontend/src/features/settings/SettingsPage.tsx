import React, { useState, useEffect } from 'react'
import {
  Box,
  Typography,
  Paper,
  Stack,
  TextField,
  MenuItem,
  FormControlLabel,
  Switch,
  Button,
  Divider,
  Alert,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
} from '@mui/material'
import SaveIcon from '@mui/icons-material/Save'
import DownloadIcon from '@mui/icons-material/Download'
import DeleteForeverIcon from '@mui/icons-material/DeleteForever'

import { useAuth } from '@/hooks/useAuth'
import { profileApi } from '@/api/profile'

const TIMEZONES = [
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

export default function SettingsPage() {
  const { user, refreshProfile, logout } = useAuth()

  const [displayName, setDisplayName] = useState('')
  const [timezone, setTimezone] = useState('UTC')
  const [detailedNotifications, setDetailedNotifications] = useState(false)
  const [savedSuccess, setSavedSuccess] = useState(false)
  const [deleteOpen, setDeleteOpen] = useState(false)

  useEffect(() => {
    if (user) {
      setDisplayName(user.displayName || '')
      setTimezone(user.timezone || 'UTC')
      setDetailedNotifications(user.detailedLockScreenNotifications || false)
    }
  }, [user])

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault()
    setSavedSuccess(false)
    try {
      await profileApi.update({
        displayName,
        timezone,
        detailedLockScreenNotifications: detailedNotifications,
      })
      await refreshProfile()
      setSavedSuccess(true)
    } catch (err) {
      console.error(err)
    }
  }

  const handleExport = async () => {
    const data = await profileApi.exportData()
    const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `dosemate-export-${new Date().toISOString().split('T')[0]}.json`
    a.click()
  }

  const handleDeleteAccount = async () => {
    await profileApi.deleteAccount()
    await logout()
  }

  return (
    <Box sx={{ py: 3, maxWidth: 700, mx: 'auto' }}>
      <Typography variant="h4" fontWeight={700} sx={{ mb: 1 }}>
        Account & Preferences
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 4 }}>
        Manage your profile, time zone, notifications, and privacy options.
      </Typography>

      {savedSuccess && (
        <Alert severity="success" sx={{ mb: 3 }}>
          Settings updated successfully!
        </Alert>
      )}

      {/* Profile & Timezone */}
      <Paper variant="outlined" sx={{ p: 4, borderRadius: 3, mb: 4 }}>
        <Typography variant="h6" fontWeight={600} sx={{ mb: 3 }}>
          Profile Information
        </Typography>

        <Stack spacing={3} component="form" onSubmit={handleSave}>
          <TextField
            label="Email Address"
            value={user?.email || ''}
            disabled
            fullWidth
            helperText="Email cannot be changed directly."
          />

          <TextField
            label="Display Name"
            value={displayName}
            onChange={(e) => setDisplayName(e.target.value)}
            fullWidth
          />

          <TextField
            select
            label="Timezone"
            value={timezone}
            onChange={(e) => setTimezone(e.target.value)}
            fullWidth
            helperText="Medication reminder times are interpreted in this timezone."
          >
            {TIMEZONES.includes(timezone) ? null : (
              <MenuItem value={timezone}>{timezone}</MenuItem>
            )}
            {TIMEZONES.map((tz) => (
              <MenuItem key={tz} value={tz}>
                {tz}
              </MenuItem>
            ))}
          </TextField>

          <Divider sx={{ my: 1 }} />

          <Typography variant="subtitle1" fontWeight={600}>
            Privacy & Lock Screen Notifications
          </Typography>

          <FormControlLabel
            control={
              <Switch
                checked={detailedNotifications}
                onChange={(e) => setDetailedNotifications(e.target.checked)}
              />
            }
            label="Show medication names on lock screen notifications (Disabled by default for privacy)"
          />

          <Button type="submit" variant="contained" startIcon={<SaveIcon />} sx={{ alignSelf: 'flex-start' }}>
            Save Changes
          </Button>
        </Stack>
      </Paper>

      {/* Data Management & Account Deletion */}
      <Paper variant="outlined" sx={{ p: 4, borderRadius: 3 }}>
        <Typography variant="h6" fontWeight={600} sx={{ mb: 2 }}>
          Data Portability & Account Management
        </Typography>

        <Stack spacing={2.5}>
          <Box>
            <Typography variant="subtitle2" fontWeight={600}>
              Export Data
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
              Download a machine-readable JSON copy of your profile and adherence configuration.
            </Typography>
            <Button variant="outlined" startIcon={<DownloadIcon />} onClick={handleExport}>
              Export My Data
            </Button>
          </Box>

          <Divider />

          <Box>
            <Typography variant="subtitle2" fontWeight={600} color="error.main">
              Delete Account
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
              Permanently delete your account and all associated schedules.
            </Typography>
            <Button
              variant="outlined"
              color="error"
              startIcon={<DeleteForeverIcon />}
              onClick={() => setDeleteOpen(true)}
            >
              Delete My Account
            </Button>
          </Box>
        </Stack>
      </Paper>

      {/* Delete Confirmation Dialog */}
      <Dialog open={deleteOpen} onClose={() => setDeleteOpen(false)}>
        <DialogTitle>Delete Account?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Are you sure you want to delete your DoseMate account? This action will deactivate your schedules and reminders.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteOpen(false)}>Cancel</Button>
          <Button onClick={handleDeleteAccount} color="error" variant="contained">
            Confirm Deletion
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
