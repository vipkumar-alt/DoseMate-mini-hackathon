# 💊 DoseMate — Medication Reminder & Adherence Companion

**DoseMate** is a full-stack medication reminder and adherence tracking companion. It supports the complete MVP flow in the specification: register, add and schedule medicines, receive in-app reminder events, mark a dose taken/skipped/snoozed, review history and adherence, manage refills, and optionally share progress with a caregiver.

> **⚠️ Medical Disclaimer:** DoseMate is a reminder and tracking companion only. It does not provide medical advice, diagnosis, dosage recommendations, or drug-interaction conclusions. Always follow the instructions of your healthcare professional.

---

## 🚀 Features

- **Authentication & Profiles:** Secure email/password registration, login, JWT with stateless authorization, password reset workflows, profile customization, and IANA timezone management.
- **Medication Management:** Create, view, edit, pause, resume, and archive medications with dose amounts, units, forms, instructions, and start/end dates. The medication form is deliberately the confirmation point before anything is saved.
- **Prescription Image & Draft Assist:** Upload a clear JPG, PNG, or WEBP prescription image (up to 10 MB) for browser-based OCR, or paste copied text. DoseMate extracts medication name, strength, and likely frequency into an editable draft; it is never saved without the patient's explicit review and confirmation.
- **AI Medication Assistant:** A protected, account-aware chat screen answers questions about the user's tracked medicines, reminders, and 7-day adherence. It uses the DoseMate database only and always directs medical decisions to a clinician or pharmacist.
- **Flexible Scheduling:** Daily, specific weekdays, or custom intervals with multiple reminder times per day and preview generators.
- **Dose State Machine & Tracking:** Deterministic state machine (`SCHEDULED` ➔ `SNOOZED` ➔ `TAKEN` / `SKIPPED` / `MISSED`) with full audit logs and idempotent mutations (`Idempotency-Key`).
- **Overdue Detection & Background Dispatcher:** Automatic background processor marking unanswered doses as `MISSED` after a configurable response window, plus rolling 30-day occurrence generators.
- **Adherence Analytics:** 7-day and 30-day adherence summaries, daily adherence trends, and per-medication adherence breakdowns with WCAG 2.2 AA accessible charts and text values.
- **Refill Tracking:** Inventory tracking with automatic decrements upon taking doses, restoring supply on corrections, and configurable low-supply alert thresholds.
- **Caregiver & Trusted Sharing:** Tokenized caregiver invitations, granular sharing scopes (`view_medications`, `view_today_doses`, `view_adherence`), alert policies for consecutive missed doses, and immediate revocation.
- **Privacy by Default:** Lock screen notifications remain generic by default to protect medical privacy.

---

## 🛠️ Architecture & Tech Stack

```mermaid
flowchart TD
    UI["React 18 + Vite + TypeScript PWA"] --> AUTH["Spring Security (JWT)"]
    UI --> API["Spring Boot 3 REST API"]
    API --> DB["MySQL 8.0 (Flyway Migrations)"]
    API --> SCHED["Spring Scheduling & Quartz"]
    SCHED --> DB
    API --> MAIL["Java Mail Sender (Mailpit / SMTP)"]
    API --> AUDIT["Audit & Event Log"]
```

| Layer | Technology |
|---|---|
| **Frontend** | React 18, TypeScript (strict), Vite, React Router 6, TanStack Query v5, Material UI v5, React Hook Form, Zod |
| **Backend** | Java 17/21, Spring Boot 3.3.4, Spring Security, Spring Data JPA, Bean Validation, Spring Mail, Quartz |
| **Database** | MySQL 8.0 with Flyway database migrations |
| **Dev Environment** | Docker Compose (MySQL, Mailpit mock SMTP) |
| **Testing** | JUnit 5, Mockito, Spring Boot Test, Testcontainers, Vitest, React Testing Library |

---

## ⚙️ Environment Configuration (`.env`)

Copy `.env.example` to `.env` in the root directory before running the application:

```bash
cp .env.example .env
```

`.env` is read automatically by Docker Compose. When starting Spring Boot directly, load it into your current terminal first:

```bash
set -a
source .env
set +a
```

### Environment Variables Breakdown

| Variable | Default / Example | Required | Description |
|---|---|---|---|
| `MYSQL_ROOT_PASSWORD` | `rootpassword` | Yes | Root password for MySQL container |
| `MYSQL_USER` | `dosemate` | Yes | Database user created for DoseMate |
| `MYSQL_PASSWORD` | `dosemate` | Yes | Database user password |
| `MYSQL_PORT` | `3307` | No | Host port mapped to the MySQL container (change if occupied) |
| `DB_URL` | `jdbc:mysql://localhost:3307/dosemate?...` | No | Spring datasource connection string when the backend runs on your machine. Keep port `3307` aligned with `MYSQL_PORT`. |
| `DB_USERNAME` | `dosemate` | No | Spring database username |
| `DB_PASSWORD` | `dosemate` | No | Spring database password |
| `JWT_SECRET` | *(Random ≥32 chars string)* | **Yes** | Secret key for signing and validating JWT tokens |
| `JWT_EXPIRATION_MS` | `86400000` (24h) | No | Access token expiration duration in milliseconds |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` (7d) | No | Refresh token expiration duration in milliseconds |
| `FRONTEND_URL` | `http://localhost:5173` | Yes | Client origin for CORS and email links |
| `SERVER_PORT` | `8080` | No | Backend API HTTP port |
| `MAIL_HOST` | `localhost` | No | SMTP server hostname (`mailpit` in Docker, `localhost` for local dev) |
| `MAIL_PORT` | `1025` | No | SMTP port (Mailpit SMTP port is `1025`) |
| `MAIL_USERNAME` | *(empty for local)* | No | Production SMTP username |
| `MAIL_PASSWORD` | *(empty for local)* | No | Production SMTP password |
| `MAIL_FROM_ADDRESS` | `noreply@dosemate.app` | No | Sender address for password reset and caregiver invitations |
| `MAIL_FROM_NAME` | `DoseMate` | No | Sender display name |

For a local demo, the values already in `.env.example` work as-is. Before deployment, at minimum change `MYSQL_ROOT_PASSWORD`, `MYSQL_PASSWORD`, and `JWT_SECRET`; use a unique JWT secret of 32 or more random characters. Do not commit `.env`.

---

## 🏃 How to Run the Project

### Prerequisites

- **Java Development Kit (JDK):** 17 or 21
- **Node.js:** 20 LTS or higher & `npm`
- **Maven:** 3.9+ (or use `./mvnw`)
- **Docker & Docker Compose:** 24+

---

### Method 1: Local Development (Recommended for Development)

#### Step 1: Start Database and Mail Services
```bash
# From the project root
docker compose up mysql mailpit -d
```
- **MySQL:** Running on `localhost:3307` (or the value of `MYSQL_PORT`)
- **Mailpit Web UI (Email Inbox):** Open [http://localhost:8025](http://localhost:8025)

#### Step 2: Start the Backend API
```bash
# From the project root; loads DB_URL, JWT, and mail settings for this terminal
set -a && source .env && set +a
cd backend
mvn spring-boot:run
```
- The backend will start on **[http://localhost:8080](http://localhost:8080)**.
- Flyway migrations run automatically on startup to initialize the MySQL schema.
- **Swagger / OpenAPI Documentation:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Actuator Health:** [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

#### Step 3: Start the Frontend App
```bash
cd frontend
npm install
npm run dev
```
- The application will be accessible at **[http://localhost:5173](http://localhost:5173)**.
- Requests to `/api/v1` are automatically proxied to the backend on `localhost:8080`.

### First-use flow

1. Open `http://localhost:5173`, create an account, and sign in.
2. Complete the short onboarding screen to set your timezone and notification preferences.
3. Select **Add Medication**. Upload a clear prescription image to automatically read and prefill an editable draft, or paste copied/OCR text; review every field, schedule and reminder time, then save.
4. The occurrence generator creates the upcoming dose instances. The dashboard shows the doses due today.
5. Use **Taken**, **Skip**, or **Snooze** on a dose. Taken doses update adherence and decrement configured refill supply.
6. Review **History**, **Adherence**, **Refills**, and optionally invite a caregiver from their respective navigation items.

Medication information always remains user-confirmed. DoseMate is a reminder and tracking tool; it must not be used to infer, change, or recommend a prescribed dose.

The built-in assistant reads standard printed prescription images in the browser. For best results, use a bright, sharp, upright JPG, PNG, or WEBP image with one prescription visible. Handwriting, low-resolution images, and PDFs can be unreliable; always compare the extracted draft against the prescription before saving. DoseMate does not alter, recommend, or infer a prescribed dose.

### Presentation-ready demo flow

Use this sequence for a smooth demonstration:

1. Start MySQL and Mailpit, then start the backend and frontend using **Method 1** above.
2. Register a new patient account and complete onboarding. Choose your real timezone so reminder dates/times are displayed correctly.
3. Click **Add Medication**, select **Upload prescription image**, and choose a clear image containing `Paracetamol 500 mg twice daily`. DoseMate reads the image and fills the editable draft. Review the populated values, select reminder times, and click **Create Medication & Schedule**.
4. Open **Dashboard**. The new schedule is generated immediately, so its dose cards appear without waiting for a background job.
5. Select **Taken**, **Skip**, or **Snooze** from a dose card. The dashboard, history, adherence percentage, and refill quantity update automatically.
6. Open **Adherence** to show the trend chart and per-medication results. Open **History** and use its date or medication filters. Optionally use **Caregivers** to create an invitation; Mailpit displays the invitation email at `http://localhost:8025`.
7. For a notification moment in the demo, click **Test Alert** on the dashboard and allow the browser’s notification permission prompt. The scheduled reminder service also records reminder attempts and marks unanswered doses as missed after the configured response window.
8. Open **Assistant** in the navigation and ask “What medicines am I tracking?” or “Show my 7-day adherence.” This demonstrates the orchestrator-style, safety-limited medication support flow.

For a predictable dashboard during a short demo, choose reminder times later today. The application generates upcoming occurrences right after a schedule is saved; missed-dose processing runs every minute and occurrence backfill runs every six hours.

---

### Method 2: Full Stack with Docker Compose

To start the entire ecosystem in isolated containers:

```bash
docker compose up --build
```

Use this mode when you want all services in containers. The frontend is served at port 80; change `FRONTEND_URL` to `http://localhost` in `.env` before starting if you use browser-based password-reset or caregiver invitation links.

| Service | Endpoint |
|---|---|
| **Web Application** | [http://localhost](http://localhost) |
| **Backend API** | [http://localhost:8080](http://localhost:8080) |
| **OpenAPI / Swagger UI** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| **Mailpit Inbox** | [http://localhost:8025](http://localhost:8025) |

---

## 📋 API Endpoints Reference

Base path: `/api/v1`

### Authentication (`/api/v1/auth`)
- `POST /auth/register` — Register a new account
- `POST /auth/login` — Sign in and receive JWT tokens
- `POST /auth/refresh` — Refresh access token using refresh token
- `POST /auth/logout` — Invalidate session
- `POST /auth/forgot-password` — Request password reset email
- `POST /auth/reset-password` — Set new password using token

### User Profile (`/api/v1/me`)
- `GET /me` — Get authenticated user profile
- `PATCH /me` — Update display name, timezone, locale, privacy options
- `GET /me/export` — Export user data as JSON
- `DELETE /me` — Soft-delete user account

### Medications (`/api/v1/medications`)
- `GET /medications` — List medications (filter by `status=ACTIVE|PAUSED|ARCHIVED`)
- `POST /medications` — Create a new medication
- `GET /medications/{id}` — Get medication details
- `PATCH /medications/{id}` — Update medication info & refill thresholds
- `POST /medications/{id}/pause` — Pause medication reminders
- `POST /medications/{id}/resume` — Resume paused medication
- `POST /medications/{id}/archive` — Archive medication (preserves dose history)

### Prescription Draft Assistant (`/api/v1/prescriptions`)
- `POST /prescriptions/draft` — Extract a non-persistent, editable medication draft from copied/OCR prescription text

### Schedules (`/api/v1`)
- `GET /medications/{id}/schedules` — Get schedules for a medication
- `POST /medications/{id}/schedules` — Create a new schedule (Daily/Weekdays/Interval)
- `POST /medications/{id}/schedules/preview` — Preview upcoming occurrences
- `PATCH /schedules/{id}` — Update schedule with optimistic concurrency
- `DELETE /schedules/{id}` — Deactivate a schedule

### Doses & State Machine (`/api/v1/doses`)
- `GET /doses/today` — Retrieve today's scheduled doses for local date
- `GET /doses?from=&to=&medicationId=` — Filterable, paginated dose history
- `POST /doses/{id}/taken` — Record dose taken (decrements remaining refill count)
- `POST /doses/{id}/skip` — Record dose skipped
- `POST /doses/{id}/snooze` — Snooze dose to a future timestamp
- `POST /doses/{id}/correct` — Correct accidental response with audit trail

### Adherence Analytics (`/api/v1/adherence`)
- `GET /adherence/summary?from=&to=` — Overall adherence rate and totals
- `GET /adherence/by-medication?from=&to=` — Adherence broken down per medication
- `GET /adherence/trend?period=7d|30d` — Daily adherence timeline

### Caregivers & Sharing (`/api/v1`)
- `GET /caregivers` — List invited caregivers
- `POST /caregivers/invitations` — Invite a trusted caregiver with permissions
- `POST /caregivers/invitations/{token}/accept` — Accept caregiver invitation
- `PATCH /caregivers/{id}` — Update caregiver permissions or alert policies
- `DELETE /caregivers/{id}` — Revoke caregiver access immediately
- `GET /caregiver/shared-users` — Overview of users who shared access with you
- `GET /caregiver/shared-users/{userId}/summary` — Shared user adherence summary

### Refill Management (`/api/v1/refills`)
- `GET /refills` — List current supply for all active medications
- `GET /refills/low-supply` — Filter medications at or below alert threshold
- `PATCH /refills/{medicationId}` — Manually adjust remaining quantity

### Notifications & Devices (`/api/v1`)
- `POST /devices` — Register Web PWA / mobile FCM token
- `DELETE /devices/{id}` — Unregister device token
- `POST /notifications/test` — Send a test notification
- `GET /notifications/preferences` — Get notification preferences
- `PATCH /notifications/preferences` — Update notification preferences

---

## 🧪 Testing

### Backend Unit Tests
```bash
cd backend
mvn test -Dtest="*Test,!*ApplicationTests"
```

### Backend Integration Tests (Requires Docker)
```bash
cd backend
mvn test
```

The integration test starts a disposable MySQL 8 container through Testcontainers, so Docker Desktop must be running.

### Frontend Type-Check & Unit Tests
```bash
cd frontend
npm run type-check
npm test
```

### Frontend Production Build
```bash
cd frontend
npm run build
```

---

## 🔒 Security & Privacy

- **Stateless Authentication:** Signed HMAC-SHA256 JWT tokens.
- **Password Hashing:** BCrypt with work factor 12.
- **SQL Injection Prevention:** Parameterized JPA queries with Flyway version control.
- **Audit Logging:** Sensitive actions and dose state changes record audit events.
- **Medical Privacy:** Generic lock-screen notification text by default.

---

## 📄 License

This project is licensed under the MIT License.
