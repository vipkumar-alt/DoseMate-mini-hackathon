1. Complete Project Flow
The overall flow can be:

                    ┌──────────────────────┐
                    │ Doctor's Prescription│
                    │ / Medication List    │
                    └───────────┬──────────┘
                                │
                                ▼
                    ┌──────────────────────┐
                    │ Prescription Parser  │
                    │ OCR + AI Extraction  │
                    └───────────┬──────────┘
                                │
                    Medicine / Dose / Time
                                │
                                ▼
              ┌────────────────────────────────┐
              │     AI Medication Agent        │
              │                                │
              │ • Understand medication plan   │
              │ • Personalize reminders        │
              │ • Talk to the user             │
              │ • Detect missed doses          │
              │ • Track adherence patterns     │
              └───────────────┬────────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │ Reminder Engine   │
                    │                  │
                    │ Schedule & send  │
                    │ notifications    │
                    └────────┬─────────┘
                             │
                             ▼
                         👤 Patient
                             │
                  ┌──────────┴──────────┐
                  │                     │
                Taken                 Missed
                  │                     │
                  ▼                     ▼
          Record adherence       AI follows up
                                        │
                              ┌─────────┴─────────┐
                              │                   │
                         "Take later"        Repeatedly missed
                              │                   │
                              ▼                   ▼
                       Reschedule          Caregiver / Doctor
                                           notification


👤 Patient
                             │
                             ▼
                  ┌────────────────────┐
                  │   AI Orchestrator  │
                  │                    │
                  │ Understand request │
                  │ & delegate tasks   │
                  └─────────┬──────────┘
                            │
             ┌──────────────┼──────────────┐
             │              │              │
             ▼              ▼              ▼
      ┌────────────┐ ┌────────────┐ ┌────────────┐
      │Prescription│ │ Adherence  │ │ Reminder   │
      │   Agent    │ │   Agent    │ │   Agent    │
      ├────────────┤ ├────────────┤ ├────────────┤
      │Medicine    │ │Missed doses│ │Timing      │
      │Dose        │ │Patterns    │ │Personalize │
      │Frequency   │ │Trends      │ │Follow-up   │
      │Duration    │ │Risk flags  │ │Notification│
      └─────┬──────┘ └─────┬──────┘ └─────┬──────┘
            │              │              │
            └──────────────┼──────────────┘
                           ▼
                  ┌──────────────────┐
                  │ Orchestrator     │
                  │ Combines results │
                  └────────┬─────────┘
                           │
                           ▼
                    👤 Patient /
                 Caregiver if needed

For parsing the prescription document, use an agentic approach:

       Doctor's Prescription
                │
                ▼
        ┌─────────────────┐
        │ Document/OCR    │
        │ Agent           │
        │                 │
        │ Read handwriting│
        │ / PDF / image   │
        └────────┬────────┘
                 │
                 ▼
        ┌─────────────────┐
        │ Prescription    │
        │ Extraction Agent│
        └────────┬────────┘
                 │
        ┌────────┴─────────────┐
        ▼          ▼           ▼
    Medicine     Dosage     Frequency
    name         500 mg      2× daily
        │          │           │
        └──────────┼───────────┘
                   ▼
          Structured JSON
                   │
                   ▼
        ┌───────────────────┐
        │ Validation Agent  │
        │                   │
        │ Check ambiguity,  │
        │ missing fields &  │
        │ consistency       │
        └─────────┬─────────┘
                  ▼
             Medication DB
                  │
                  ▼
          Reminder / Adherence
               Agents

2. User Registration
First, the user creates an account.
Screen

Create Account

Name:       Arbaz
Email:      arbaz@gmail.com
Password:   ********

        [Create Account]
Backend stores:

User
-----------------------
id
name
email
password
createdAt
You can use Spring Security + JWT if you want authentication.
For a very simple college MVP, you can initially implement basic login and add JWT afterward.

3. Login
User logs in:

Email
Password

[ Login ]
Backend verifies credentials.
If successful:

Login
  ↓
JWT Token
  ↓
Dashboard

4. Dashboard
This is the most important screen.
For example:

-----------------------------------------
          MEDICATION DASHBOARD
-----------------------------------------

Good Morning, Arbaz 👋

Today's Adherence
████████████████░░  85%

Today's Medicines

💊 Paracetamol
   500 mg
   9:00 AM

   [✓ Taken]  [✗ Skip]


💊 Vitamin D
   1 tablet
   1:00 PM

   [✓ Taken]  [✗ Skip]


💊 Medicine C
   10:00 PM

   Upcoming 🔔

-----------------------------------------
         [ + Add Medicine ]
-----------------------------------------

5. Add Medication
The user can either upload a doctor's prescription/medication list or enter medication details manually.

Prescription upload flow:

Doctor's Prescription / Medication List
                ↓
        Document/OCR Agent
                ↓
     Prescription Extraction Agent
                ↓
      Medicine / Dose / Frequency
                ↓
          Structured JSON
                ↓
         Validation Agent
                ↓
       User Confirmation
                ↓
          Medication DB

The user can also manually enter:

Medicine Name:
[ Paracetamol ]

Dosage:
[ 500 mg ]

Frequency:
[ Once a day ▼ ]

Time:
[ 09:00 AM ]

Start Date:
[ 25/08/2026 ]

End Date:
[ 01/09/2026 ]

Instructions:
[ Take after food ]

[ Save Medicine ]

AI extraction must remain a draft/assistive step; the user should confirm the extracted medication information before it is saved.
Backend stores this information.

6. Medicine Database
You could have a table like:

medications

id
user_id
name
dosage
frequency
time
start_date
end_date
instructions
created_at
Example:

1 | 101 | Paracetamol | 500mg | DAILY | 09:00 | 25-Aug | 01-Sep
2 | 101 | Vitamin D   | 1 tab | WEEKLY| 13:00 | 25-Aug | 25-Dec

7. Reminder System
This is the main functionality of the project.
Suppose the user sets:

Paracetamol
Time: 9:00 AM
At 9:00 AM:

🔔 Medication Reminder

Time to take your Paracetamol
500 mg

[ TAKEN ]
[ SKIP ]
Spring Boot implementation
You can use:


@Scheduled(...)
to periodically check medicines.
For example:

Every minute
     ↓
Find medicines scheduled for current time
     ↓
Send reminder
For the MVP, you can use an in-app notification.
Later you can add:

• Email.
• Push notification.
• SMS.

8. User Clicks "Taken"
Suppose the user receives:

🔔 Time to take Paracetamol

[ TAKEN ]
They click Taken.
Backend creates a record:

medication_history

id
medication_id
user_id
scheduled_time
actual_time
status
Example:

1
10
101
2026-08-25 09:00
2026-08-25 09:03
TAKEN

9. User Clicks "Skip"
If they don't take the medicine:

[ Skip ]
store:

status = MISSED
Example:

Medicine       Scheduled     Status

Paracetamol    09:00         ✓ TAKEN
Vitamin D      13:00         ✗ MISSED
Medicine C     20:00         ⏳ UPCOMING

10. Adherence Calculation
This is where you can make the application more interesting.
Suppose:

Total scheduled doses = 30
Taken = 27
Missed = 3
Then:

Adherence =
Taken / Total Scheduled × 100

= 27 / 30 × 100

= 90%
Dashboard:

Medication Adherence

██████████████████░░ 90%

Taken: 27
Missed: 3
Total: 30

11. History Page
User can see previous medicines.

Medication History

Date        Medicine       Time      Status
------------------------------------------------
25 Aug      Paracetamol    09:00     ✓ Taken
25 Aug      Vitamin D      13:00     ✓ Taken
24 Aug      Paracetamol    09:00     ✓ Taken
24 Aug      Vitamin D      13:00     ✗ Missed
23 Aug      Paracetamol    09:00     ✓ Taken
You can provide filters:

[ Today ]
[ This Week ]
[ This Month ]

12. Analytics Dashboard
You can add simple charts.
For example:

Weekly Adherence

Mon ██████████ 100%
Tue ████████░░  80%
Wed ██████████ 100%
Thu ███████░░░  70%
Fri ██████████ 100%
Sat █████████░  90%
Sun ██████████ 100%
And:

Overall Adherence: 91%

Taken: 41
Missed: 4
This makes the project look much more complete.

13. Notification Escalation
You can optionally make reminders smarter.
Example:

9:00 AM
   ↓
Reminder
   ↓
No response
   ↓
9:15 AM
   ↓
Reminder again
   ↓
No response
   ↓
9:30 AM
   ↓
Mark as missed
You could configure:

Reminder 1 → Scheduled time
Reminder 2 → +15 minutes
Reminder 3 → +30 minutes
This is a nice feature for the demo.

14. Family/Caregiver Feature
If you want one advanced feature, add a caregiver.
Example:

Patient
   ↓
Medicine Reminder
   ↓
Missed repeatedly
   ↓
Caregiver Notification
Dashboard:

Patient: Arbaz

Adherence: 72%

⚠️ Warning:
3 consecutive doses missed.
This turns the project from a simple reminder application into a more complete medication adherence management system.

15. Recommended Database Design
You don't need many tables.
User

users
----------------
id
name
email
password
role
created_at
Medication

medications
----------------
id
user_id
name
dosage
frequency
time
start_date
end_date
instructions
created_at
Medication History

medication_history
----------------
id
medication_id
user_id
scheduled_time
taken_time
status
created_at
Optional Reminder

reminders
----------------
id
medication_id
reminder_time
status
created_at
Optional Caregiver

caregivers
----------------
id
patient_id
name
email
phone

16. Backend Architecture
Since you know Spring Boot, I would structure it like:

                              React
                                │
                                │ REST API
                                ▼
                       Spring Boot Backend
                                │
                       ┌────────┴────────┐
                       │ AI Orchestrator  │
                       │ Understand      │
                       │ request &       │
                       │ delegate tasks  │
                       └────────┬────────┘
                                │
             ┌──────────────────┼──────────────────┐
             │                  │                  │
             ▼                  ▼                  ▼
      ┌────────────┐     ┌────────────┐     ┌────────────┐
      │Prescription│     │ Adherence  │     │ Reminder   │
      │   Agent    │     │   Agent    │     │   Agent    │
      ├────────────┤     ├────────────┤     ├────────────┤
      │Medicine    │     │Missed doses│     │Timing      │
      │Dose        │     │Patterns    │     │Personalize │
      │Frequency   │     │Trends      │     │Follow-up   │
      │Duration    │     │Risk flags  │     │Notification│
      └─────┬──────┘     └─────┬──────┘     └─────┬──────┘
            │                  │                  │
            └──────────────────┼──────────────────┘
                               ▼
                       ┌──────────────┐
                       │ Orchestrator │
                       │ Combines     │
                       │ results      │
                       └──────┬───────┘
                              │
                              ▼
                         MySQL / Services

Prescription parsing agentic flow:

Doctor's Prescription
        │
        ▼
Document/OCR Agent
        │
        ▼
Prescription Extraction Agent
        │
        ▼
Structured JSON
        │
        ▼
Validation Agent
        │
        ▼
Medication DB
        │
        ▼
Reminder / Adherence Agents

Spring Boot packages:

controller/
    AuthController
    MedicationController
    ReminderController
    HistoryController
    DashboardController
    AIController

service/
    AuthService
    MedicationService
    ReminderService
    AdherenceService
    AIOrchestratorService
    PrescriptionService

agent/
    PrescriptionAgent
    DocumentOcrAgent
    ValidationAgent
    AdherenceAgent
    ReminderAgent

repository/
    UserRepository
    MedicationRepository
    MedicationHistoryRepository

entity/
    User
    Medication
    MedicationHistory

security/
    JwtFilter
    SecurityConfig

17. APIs
Your major APIs could be:
Authentication


POST /api/auth/register
POST /api/auth/login
Medication


POST   /api/medications
GET    /api/medications
GET    /api/medications/{id}
PUT    /api/medications/{id}
DELETE /api/medications/{id}
Medication status


POST /api/medications/{id}/taken
POST /api/medications/{id}/missed
History


GET /api/medications/history
Dashboard


GET /api/dashboard/today
GET /api/dashboard/adherence

18. Frontend Pages
You only need around 6–7 screens.

1. Login
       ↓
2. Register
       ↓
3. Dashboard
       ↓
4. Add Medication
       ↓
5. My Medications
       ↓
6. Medication History
       ↓
7. Analytics
Navigation:

---------------------------------------
💊 MedCare

Dashboard
My Medicines
History
Analytics
Profile

Logout
---------------------------------------

19. Technology Stack I Recommend
For your background:
Frontend

React
Tailwind CSS
Axios
React Router
Recharts
Backend

Java 21
Spring Boot
Spring Security
JWT
Spring Data JPA
Hibernate
Database

MySQL
Deployment

Docker
Docker Compose
You don't actually need Kafka, Redis, ChromaDB, or an LLM for the basic version.
That's one reason this project is easy.

20. Development Order
Don't try to build everything at once.
Phase 1 — Basic backend

☑ Spring Boot setup
☑ MySQL connection
☑ User entity
☑ Medication entity
☑ CRUD APIs
Phase 2 — Authentication

☑ Register
☑ Login
☑ JWT
☑ Protected APIs
Phase 3 — Frontend

☑ Login page
☑ Dashboard
☑ Add medicine
☑ Medicine list
Phase 4 — Reminder

☑ Scheduler
☑ Check medication time
☑ Generate notification
Phase 5 — Adherence

☑ Taken
☑ Missed
☑ History
☑ Adherence percentage
Phase 6 — Analytics

☑ Weekly statistics
☑ Monthly statistics
☑ Charts
☑ Adherence trends
Phase 7 — Optional advanced features

☐ Prescription upload with OCR + AI extraction
☐ Document/OCR Agent
☐ Prescription Extraction Agent
☐ Validation Agent
☐ AI Orchestrator
☐ Prescription Agent
☐ Adherence Agent
☐ Reminder Agent
☐ AI follow-up for missed doses
☐ Caregiver / Doctor notification for repeated misses

21. Final Demo Flow
When you present the project, demonstrate it like this:

"I am a new user."
        ↓
Register
        ↓
Login
        ↓
Upload Doctor's Prescription
        ↓
Document/OCR Agent
        ↓
Prescription Extraction Agent
        ↓
Extract medicine, dose, frequency & duration
        ↓
Validation Agent
        ↓
User confirms extracted information
        ↓
Medication DB
        ↓
AI Orchestrator coordinates agents
        ↓
Reminder Agent / Reminder Engine
        ↓
🔔 Reminder appears
        ↓
Patient clicks TAKEN or MISSED
        ↓
Adherence Agent updates analysis
        ↓
AI detects adherence patterns / missed-dose follow-up
        ↓
If repeatedly missed
        ↓
Caregiver / Doctor notification
        ↓
Open Analytics
        ↓
Show adherence trends

One important point
Because this is a medication-related application, position it as a reminder and tracking tool, not as a system that diagnoses conditions or tells users which medication/dose they should take. The app should use medication information entered by the user/caregiver and focus on adherence tracking.