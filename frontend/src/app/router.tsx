import { lazy, Suspense } from 'react'
import { createBrowserRouter, Navigate } from 'react-router-dom'
import { AppLayout } from '@/components/layout/AppLayout'
import { LoadingSpinner } from '@/components/common/LoadingSpinner'
import { ProtectedRoute } from '@/components/common/ProtectedRoute'

// ── Lazy-loaded pages ─────────────────────────────────────────────────────
const LandingPage               = lazy(() => import('@/features/landing/LandingPage'))
const LoginPage                 = lazy(() => import('@/features/auth/LoginPage'))
const RegisterPage              = lazy(() => import('@/features/auth/RegisterPage'))
const ForgotPasswordPage        = lazy(() => import('@/features/auth/ForgotPasswordPage'))
const ResetPasswordPage         = lazy(() => import('@/features/auth/ResetPasswordPage'))
const OnboardingPage            = lazy(() => import('@/features/onboarding/OnboardingPage'))
const DashboardPage             = lazy(() => import('@/features/dashboard/DashboardPage'))
const MedicationsPage           = lazy(() => import('@/features/medications/MedicationsPage'))
const MedicationFormWizard      = lazy(() => import('@/features/medications/MedicationFormWizard'))
const MedicationDetailPage      = lazy(() => import('@/features/medications/MedicationDetailPage'))
const DoseHistoryPage           = lazy(() => import('@/features/dose-history/DoseHistoryPage'))
const AdherencePage             = lazy(() => import('@/features/adherence/AdherencePage'))
const CaregiversPage            = lazy(() => import('@/features/caregivers/CaregiversPage'))
const AcceptCaregiverInvitePage = lazy(() => import('@/features/caregivers/AcceptCaregiverInvitePage'))
const RefillsPage               = lazy(() => import('@/features/refills/RefillsPage'))
const SettingsPage              = lazy(() => import('@/features/settings/SettingsPage'))
const AssistantPage             = lazy(() => import('@/features/assistant/AssistantPage'))

// ── Suspense wrapper ──────────────────────────────────────────────────────
function PageFallback() {
  return <LoadingSpinner fullPage message="Loading…" />
}

function Lazy({ children }: { children: React.ReactNode }) {
  return <Suspense fallback={<PageFallback />}>{children}</Suspense>
}

/**
 * Application router with protected route guards and full lazy-loaded feature tree.
 */
export const router = createBrowserRouter([
  // ── Public routes ───────────────────────────────────────────────────────
  {
    path: '/',
    element: <Lazy><LandingPage /></Lazy>,
  },
  {
    path: '/login',
    element: <Lazy><LoginPage /></Lazy>,
  },
  {
    path: '/register',
    element: <Lazy><RegisterPage /></Lazy>,
  },
  {
    path: '/forgot-password',
    element: <Lazy><ForgotPasswordPage /></Lazy>,
  },
  {
    path: '/reset-password',
    element: <Lazy><ResetPasswordPage /></Lazy>,
  },
  {
    path: '/caregiver/accept-invitation',
    element: <Lazy><AcceptCaregiverInvitePage /></Lazy>,
  },
  {
    path: '/onboarding',
    element: (
      <ProtectedRoute>
        <Lazy><OnboardingPage /></Lazy>
      </ProtectedRoute>
    ),
  },

  // ── Authenticated app shell ─────────────────────────────────────────────
  {
    path: '/app',
    element: (
      <ProtectedRoute>
        <AppLayout />
      </ProtectedRoute>
    ),
    children: [
      {
        index: true,
        element: <Lazy><DashboardPage /></Lazy>,
      },
      {
        path: 'medications',
        element: <Lazy><MedicationsPage /></Lazy>,
      },
      {
        path: 'medications/new',
        element: <Lazy><MedicationFormWizard /></Lazy>,
      },
      {
        path: 'medications/:id',
        element: <Lazy><MedicationDetailPage /></Lazy>,
      },
      {
        path: 'medications/:id/edit',
        element: <Lazy><MedicationFormWizard /></Lazy>,
      },
      {
        path: 'history',
        element: <Lazy><DoseHistoryPage /></Lazy>,
      },
      {
        path: 'adherence',
        element: <Lazy><AdherencePage /></Lazy>,
      },
      {
        path: 'caregivers',
        element: <Lazy><CaregiversPage /></Lazy>,
      },
      {
        path: 'refills',
        element: <Lazy><RefillsPage /></Lazy>,
      },
      {
        path: 'settings',
        element: <Lazy><SettingsPage /></Lazy>,
      },
      {
        path: 'assistant',
        element: <Lazy><AssistantPage /></Lazy>,
      },
    ],
  },

  // ── Fallback ────────────────────────────────────────────────────────────
  {
    path: '*',
    element: <Navigate to="/" replace />,
  },
])
