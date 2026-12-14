import { Box, CircularProgress, Typography } from '@mui/material'

interface LoadingSpinnerProps {
  /** Renders centered in the full viewport height */
  fullPage?: boolean
  /** Message displayed below the spinner */
  message?: string
  /** Spinner size in px */
  size?: number
}

/**
 * Accessible loading spinner.
 *
 * Uses aria-live="polite" and role="status" so screen readers
 * announce the loading state without interrupting other content.
 */
export function LoadingSpinner({
  fullPage = false,
  message = 'Loading',
  size = 40,
}: LoadingSpinnerProps) {
  const content = (
    <Box
      role="status"
      aria-live="polite"
      aria-label={message}
      sx={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 2,
      }}
    >
      <CircularProgress size={size} aria-hidden="true" />
      {message && (
        <Typography variant="body2" color="text.secondary">
          {message}
        </Typography>
      )}
    </Box>
  )

  if (fullPage) {
    return (
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          minHeight: '100dvh',
        }}
      >
        {content}
      </Box>
    )
  }

  return content
}
