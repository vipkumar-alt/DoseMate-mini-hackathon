import { createTheme, responsiveFontSizes } from '@mui/material/styles'

/**
 * DoseMate Material UI theme.
 *
 * Design principles:
 * - Primary blue: trustworthy, medical
 * - Secondary teal: health, wellness
 * - Accessible contrast ratios (WCAG 2.2 AA target)
 * - Large touch targets (≥44px)
 * - Status colours always accompanied by icons/text (not colour-only)
 */
declare module '@mui/material/styles' {
  interface Palette {
    doseStatus: {
      scheduled: string
      taken: string
      snoozed: string
      skipped: string
      missed: string
    }
  }
  interface PaletteOptions {
    doseStatus?: {
      scheduled?: string
      taken?: string
      snoozed?: string
      skipped?: string
      missed?: string
    }
  }
}

const baseTheme = createTheme({
  palette: {
    primary: {
      main: '#1565C0',     // Deep blue — trust, medical
      light: '#5E92F3',
      dark: '#003c8f',
      contrastText: '#ffffff',
    },
    secondary: {
      main: '#00897B',     // Teal — health, wellness
      light: '#4DB6AC',
      dark: '#005B4F',
      contrastText: '#ffffff',
    },
    error: {
      main: '#C62828',     // Red — missed dose warning
      light: '#EF9A9A',
    },
    warning: {
      main: '#F57F17',     // Amber — snoozed
      light: '#FFE082',
    },
    success: {
      main: '#2E7D32',     // Green — taken
      light: '#A5D6A7',
    },
    info: {
      main: '#0277BD',     // Blue — scheduled
      light: '#81D4FA',
    },
    background: {
      default: '#F5F7FA',
      paper: '#FFFFFF',
    },
    grey: {
      100: '#F5F7FA',
      200: '#EAECEF',
      300: '#D0D5DB',
      500: '#909399',
      700: '#545863',
      900: '#1E2330',
    },
    // Custom dose status colours (always pair with icons/text — never colour only)
    doseStatus: {
      scheduled: '#0277BD',
      taken: '#2E7D32',
      snoozed: '#F57F17',
      skipped: '#757575',
      missed: '#C62828',
    },
  },

  typography: {
    fontFamily: '"Inter", "Roboto", "Helvetica Neue", Arial, sans-serif',
    h1: { fontWeight: 800, letterSpacing: '-0.025em' },
    h2: { fontWeight: 700, letterSpacing: '-0.02em' },
    h3: { fontWeight: 700, letterSpacing: '-0.015em' },
    h4: { fontWeight: 600 },
    h5: { fontWeight: 600 },
    h6: { fontWeight: 600 },
    subtitle1: { fontWeight: 500 },
    button: { fontWeight: 600, textTransform: 'none' },
  },

  shape: {
    borderRadius: 12,
  },

  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: 10,
          textTransform: 'none',
          fontWeight: 600,
          minHeight: 44,         // ≥44px touch target
          paddingLeft: 20,
          paddingRight: 20,
          transition: 'all 0.2s ease',
          '&:hover': {
            transform: 'translateY(-1px)',
            boxShadow: '0 4px 12px rgba(0,0,0,0.15)',
          },
          '&:active': {
            transform: 'translateY(0)',
          },
        },
        sizeLarge: {
          minHeight: 52,
          fontSize: '1rem',
        },
      },
    },

    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          boxShadow: '0 2px 12px rgba(0,0,0,0.07)',
          transition: 'box-shadow 0.2s ease, transform 0.2s ease',
          '&:hover': {
            boxShadow: '0 6px 24px rgba(0,0,0,0.12)',
          },
        },
      },
    },

    MuiTextField: {
      defaultProps: {
        variant: 'outlined',
        size: 'medium',
      },
    },

    MuiInputBase: {
      styleOverrides: {
        root: {
          borderRadius: '10px !important',
          minHeight: 48,
        },
      },
    },

    MuiChip: {
      styleOverrides: {
        root: {
          fontWeight: 600,
          borderRadius: 8,
        },
      },
    },

    MuiAlert: {
      styleOverrides: {
        root: {
          borderRadius: 12,
        },
      },
    },

    MuiPaper: {
      styleOverrides: {
        root: {
          backgroundImage: 'none',
        },
      },
    },

    MuiAppBar: {
      styleOverrides: {
        root: {
          boxShadow: '0 1px 4px rgba(0,0,0,0.08)',
        },
      },
    },

    MuiFab: {
      styleOverrides: {
        root: {
          transition: 'all 0.2s ease',
          '&:hover': {
            transform: 'scale(1.05)',
          },
        },
      },
    },

    // Ensure focus indicators are always visible (WCAG 2.2)
    MuiButtonBase: {
      styleOverrides: {
        root: {
          '&:focus-visible': {
            outline: '3px solid #1565C0',
            outlineOffset: 2,
          },
        },
      },
    },
  },
})

export const theme = responsiveFontSizes(baseTheme)
