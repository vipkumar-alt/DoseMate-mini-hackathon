// ============================================================
// DoseMate — Shared TypeScript type definitions
// API types match the backend DTOs defined in the spec.
// ============================================================

// ── Common ────────────────────────────────────────────────────────────────

export interface ApiResponse<T> {
  success: boolean
  data?: T
  code?: string
  message?: string
  fieldErrors?: Record<string, string>
  requestId?: string
  timestamp: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

// ── Auth ──────────────────────────────────────────────────────────────────

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  email: string
  password: string
  displayName: string
  timezone: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: UserProfile
}

// ── User ──────────────────────────────────────────────────────────────────

export interface UserProfile {
  id: string
  email: string
  displayName: string
  timezone: string
  locale: string
  emailVerified: boolean
  detailedLockScreenNotifications: boolean
  createdAt: string
}

// ── Medication ────────────────────────────────────────────────────────────

export type MedicationForm =
  | 'TABLET'
  | 'CAPSULE'
  | 'LIQUID'
  | 'INJECTION'
  | 'INHALER'
  | 'DROPS'
  | 'TOPICAL'
  | 'OTHER'

export type MedicationStatus = 'ACTIVE' | 'PAUSED' | 'ARCHIVED'

export interface Medication {
  id: string
  userId: string
  name: string
  dosageValue: string
  dosageUnit: string
  form: MedicationForm
  instructions?: string
  notes?: string
  startDate: string    // ISO date "YYYY-MM-DD"
  endDate?: string
  status: MedicationStatus
  unitsPerDose?: number
  quantityRemaining?: number
  refillThreshold?: number
  imageUrl?: string
  createdAt: string
  updatedAt: string
}

export interface CreateMedicationRequest {
  name: string
  dosageValue: string
  dosageUnit: string
  form: MedicationForm
  instructions?: string
  notes?: string
  startDate: string
  endDate?: string
  unitsPerDose?: number
  quantityRemaining?: number
  refillThreshold?: number
}

// ── Schedule ──────────────────────────────────────────────────────────────

export type ScheduleType = 'DAILY' | 'WEEKDAYS' | 'INTERVAL'

export interface MedicationSchedule {
  id: string
  medicationId: string
  scheduleType: ScheduleType
  localTimes: string[]     // e.g. ["08:00", "20:00"]
  weekdays?: number[]      // 1=Mon … 7=Sun
  intervalHours?: number
  intervalStartLocal?: string
  timezone: string
  reminderEnabled: boolean
  responseWindowMinutes: number
  active: boolean
  version: number
}

// ── Dose ──────────────────────────────────────────────────────────────────

export type DoseStatus = 'SCHEDULED' | 'SNOOZED' | 'TAKEN' | 'SKIPPED' | 'MISSED'

export type ResponseSource = 'APP' | 'NOTIFICATION' | 'CAREGIVER' | 'SYSTEM'

export interface DoseOccurrence {
  id: string
  scheduleId: string
  medicationId: string
  userId: string
  medicationName: string   // denormalised for display
  dosageValue: string
  dosageUnit: string
  form: MedicationForm
  dueAtUtc: string         // ISO datetime
  localDueDate: string     // "YYYY-MM-DD"
  status: DoseStatus
  snoozedUntilUtc?: string
  respondedAtUtc?: string
  responseSource?: ResponseSource
}

export interface SnoozeRequest {
  snoozedUntilUtc: string
}

export interface CorrectRequest {
  newStatus: DoseStatus
  correctionReason: string
}

// ── Adherence ─────────────────────────────────────────────────────────────

export interface AdherenceSummary {
  from?: string
  to?: string
  totalScheduled: number
  totalTaken: number
  totalSkipped: number
  totalMissed: number
  eligibleDoses: number
  adherenceRate: number    // 0–100 %
  byMedication?: MedicationAdherence[]
}

export interface MedicationAdherence {
  medicationId: string
  medicationName: string
  adherenceRate: number
  totalTaken: number
  totalSkipped: number
  totalMissed: number
  eligibleDoses: number
}

export interface AdherenceTrendPoint {
  date: string
  taken?: number
  skipped?: number
  missed?: number
  totalEligible?: number
  adherenceRate: number
}

// ── Caregiver ─────────────────────────────────────────────────────────────

export type CaregiverStatus = 'PENDING' | 'ACTIVE' | 'REVOKED' | 'EXPIRED'

export interface CaregiverRelationship {
  id: string
  ownerUserId: string
  caregiverUserId?: string
  invitationEmail: string
  status: CaregiverStatus
  permissions: CaregiverPermissions
  alertPolicy: CaregiverAlertPolicy
  consentedAt?: string
  revokedAt?: string
  createdAt: string
}

export interface CaregiverPermissions {
  viewMedications: boolean
  viewAdherence: boolean
  viewHistory: boolean
}

export interface CaregiverAlertPolicy {
  consecutiveMissedDoses: number   // default 2
  enabled: boolean
}

export interface InviteCaregiverRequest {
  email: string
  permissions: CaregiverPermissions
  alertPolicy: CaregiverAlertPolicy
}

// ── Notifications ─────────────────────────────────────────────────────────

export interface NotificationPreferences {
  reminderEnabled: boolean
  sound: boolean
  vibration: boolean
  detailedLockScreen: boolean
}

export interface DeviceToken {
  id: string
  platform: 'WEB' | 'ANDROID' | 'IOS'
  lastSeenAt?: string
}
