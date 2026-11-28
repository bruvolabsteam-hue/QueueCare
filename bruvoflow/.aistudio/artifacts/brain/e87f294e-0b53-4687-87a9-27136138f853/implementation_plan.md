# BruvoFlow: Smart Clinic Queue, Medicine Reminder & AI Health Assistant

BruvoFlow is a modern, high-precision dark mode Android application built with Jetpack Compose that orchestrates the entire clinic visit lifecycle—from live OPD queue token tracking and automated turn alerts to daily pill schedule reminders, notification dispatch, AI health explanations, and a superadmin clinic terminal.

---

### User Review & Critical Decisions

> [!IMPORTANT]
> **Summary of Confirmed Architectural & UX Decisions**:
> - **Top-Bar Role Toggle**: Users can switch seamlessly between **Patient Experience** and **Superadmin / Clinic Terminal** via a quick switch pill in the top app bar to test both perspectives in real time.
> - **Interactive Simulation Control Banner**: A live operational banner allows one-tap actions (`Advance Token`, `Delay +10m`, `Trigger Turn Alert`, `Send Refill Alert`) to demonstrate queue progression and immediate notification drawer updates.
> - **AI Health Assistant Scope**: Combines an interactive **Lab Report Explainer** (interactive Fasting Blood Sugar trend curve with data breakdown and natural language Q&A) and a **Medicine Interaction & Symptom Guide** with voice query animation and follow-up suggestion chips.
> - **Zero Hardcoded Keys Architecture**: Strictly follows the key architectural constraint with clean, dependency-injected mockable contracts (`BruvoFlowRepository`, `QueueHandler`, `MedicineHandler`, `NotificationDispatcher`, `AiExplainerService`) ready to plug directly into external Supabase and Claude backend endpoints.

---

## 1. Overview & Core Concept

- **What It Does**: BruvoFlow eliminates waiting room friction and medication non-adherence by providing:
  1. **Live OPD Queue Tracking**: Real-time token status, doctor cabin indicators, estimated wait times, progress bar, and "Call Next" urgent arrival alerts.
  2. **Medicine Tracker & Pill Reminders**: Multi-phase daily schedule (Morning, Afternoon, Night), active countdown pills ("Ends in 3 days", "4 pills left"), quick "Mark as Taken" check-offs, and refill follow-up prompts.
  3. **Notification System View / Drawer**: Centralized notification center sorting queue calls, medication schedules, and doctor delay announcements with badge counters.
  4. **Superadmin / Clinic Terminal**: Receptionist desk terminal to call tokens into cabin, mark visits completed, broadcast delays, and view real-time AI receptionist voice call audit telemetry.
  5. **AI Clinical Assistant**: Interactive conversational explainer for lab reports and prescriptions with instant chips and vitals telemetry.
- **Target Audience**: Clinic patients managing outpatient appointments and ongoing prescriptions, alongside clinic desk staff, receptionists, and doctors managing patient flow.
- **Key Value**: Replaces chaotic waiting rooms with transparent time-to-consultation predictability, zero-friction medicine adherence, and tele-triage automation.

---

## 2. User Experience & Visual Design

### Design System & Theme Tokens
- **Background**: Deep void `#0b0f12` with subtle radial emerald gradient glows
- **Card Surfaces**: `#151a21` with secondary layered surface `#1c232c` and subtle borders `#232d3b`
- **Primary Accent**: Emerald / Electric Teal `#00e5bc` (active tokens, CTA buttons, verified badges, status pulses)
- **Secondary Accent**: Electric Cyan `#38bdf8` and Warm Amber `#f59e0b` (for wait times and triage delays)
- **Text White**: `#ffffff` (primary headlines and high-emphasis labels)
- **Text Muted**: `#8e9bae` (subtitles, secondary indicators, timestamps)
- **Border Radius**: 16.dp to 24.dp for cards, `CircleShape` (rounded-full) for badges, chips, and tactile action pills
- **Typography**: Clean contemporary styling using modern bold sans-serif hierarchy (display headings, monospaced tokens, and comfortable body copy)

### Key Screens & Navigation

```
┌────────────────────────────────────────────────────────────────────────┐
│                        BRUVOLABS / BRUVOFLOW                           │
│  [Role: Patient ⇄ Clinic Terminal]   [🔔 Notifications (3)]  [Profile] │
├────────────────────────────────────────────────────────────────────────┤
│  PATIENT VIEW                                                          │
│  ├── 1. Live OPD Queue Card (Token #14, Serving #11, 18m wait, Cabin 3)│
│  ├── 2. Urgent Turn Notification Banner ("Head to Consultation Room 2")│
│  ├── 3. Daily Medicine Tracker (Morning / Afternoon / Night pills)     │
│  ├── 4. Refill Alert Banner with "Book Token for Follow-up" CTA        │
│  └── 5. AI Health Assistant Tab (FBS 3-Month Curve + Q&A Explainer)    │
│                                                                        │
│  CLINIC TERMINAL VIEW (Superadmin)                                     │
│  ├── 1. Now Serving Action Card (Call Next, Complete Visit, Reports)   │
│  ├── 2. Waiting Room Queue List with Triage and ETA Chips              │
│  ├── 3. Broadcast Controls (Broadcast +10m Delay, Walk-In Token)       │
│  └── 4. AI Receptionist Live Voice Activity Stream & Call Telemetry    │
├────────────────────────────────────────────────────────────────────────┤
│  BOTTOM NAVIGATION: [ Queue ]  [ Medicines ]  [ Assistant ]  [ Desk ]  │
└────────────────────────────────────────────────────────────────────────┘
```

1. **Patient Dashboard & Live Queue**:
   - Live Token Card: Prominent "Your Token: #14" counter, "Currently Serving: #11", doctor cabin badge ("Dr. Sharma • Cabin 3"), progress gauge (72% complete), and estimated wait countdown.
   - Dynamic Turn Banner: When patient is within 2 tokens of being called, a high-priority emerald pill banner animates into view: *"It's your turn in 2 patients - please head to Consultation Room 2"*.
   - Quick Navigation buttons: "Get Clinic Directions" and "Ask AI Desk".

2. **Medicine Tracker & Pill Reminders**:
   - Schedule grouped by time of day: Morning (8:00 AM), Afternoon (1:30 PM), Night (9:00 PM).
   - Medicine Cards: Medicine name (e.g. *Metformin 850mg*, *Amoxicillin 500mg*), dosage instructions, countdown badge (*"Ends in 3 days"*, *"6 pills left"*), and quick tactile "Mark as Taken" button that smoothly transitions to completed state.
   - Refill Alert Banner: Low stock warning banner (*"Amoxicillin running low - 2 days remaining"*) with quick CTA button *"Book Token for Follow-up"*.

3. **Notification Drawer / Bell Modal**:
   - Accessible from top bar bell icon with live unread badge indicator.
   - Categorized alerts:
     * **Queue Alerts**: *"You are next in line! Head to Cabin 3"*
     * **Medicine Reminders**: *"Time to take Amoxicillin 500mg after lunch"*
     * **Doctor Delay Updates**: *"Dr. Sharma is running 15 mins delayed due to emergency triage"*
   - Quick actions to dismiss or jump straight to the relevant feature.

4. **Superadmin / Clinic Terminal**:
   - Overview metrics: Today's Appts (42), In-Clinic (7), Avg Wait (14m).
   - "Now Serving" doctor console: Token #11 Vikram Hegde with chief complaint, ECG check, and "Complete Visit & Prescribe" button.
   - Queue management switchers: "Call Next Token (#12)", "Mark Completed", "+10m Delay", "Manual Walk-in Token".
   - AI Receptionist Live Activity Log: Real-time telemetry feed showing inbound patient inquiries, automated bookings, and escalation handoffs.

5. **AI Health Assistant & Lab Explainer**:
   - Fasting Blood Sugar 3-month trend visualizer with interactive SVG-like Canvas curve showing values from Jun (128 Elevated), Jul (118 Borderline), to Aug (102 Near Optimal).
   - Conversational AI explainer chat with synthesized clinical advice and follow-up suggestion chips (*"What food should I avoid?"*, *"Explain HbA1c"*).

---

## 3. Key Product Decisions & Trade-Offs

- **Zero Hardcoded Third-Party APIs**:
  * *Chosen Approach*: Clean abstract interfaces (`BruvoFlowRepository`, `QueueService`, `MedicineService`, `NotificationService`, `AiExplainerService`) implemented by a reactive in-memory mock engine that supports instant event dispatching, live token updates, and simulated AI responses.
  * *Why*: Meets the strict user prompt requirement ("DO NOT hardcode or embed any third-party API keys... Structure all data fetching and notifications as clean, mockable props/callback handlers... so the frontend can easily plug into external Supabase and Claude backend endpoints").
- **Top-Bar Role Toggle**:
  * *Chosen Approach*: An interactive pill in the top bar to switch between Patient View and Clinic Terminal instantaneously, while keeping the state synchronized (calling a patient from the terminal immediately updates the patient's queue card and triggers a push notification).
  * *Why*: Provides immediate end-to-end verification of both user journeys on a single device or emulator without cumbersome account logouts.
- **Interactive Simulation Control Bar**:
  * *Chosen Approach*: Floating or collapsible quick-test toolbar with "+1 Token", "Trigger Turn Alert", and "Simulate Doctor Delay" actions.
  * *Why*: Allows the reviewer to test edge cases (being next in line, medicine alerts, refill bookings) without waiting 15 real minutes.

---

## 4. Technical Architecture & Data Strategy

```
┌────────────────────────────────────────────────────────────────────────┐
│                              UI LAYER                                  │
│  ┌───────────────────────┐ ┌───────────────────────┐ ┌───────────────┐ │
│  │ PatientDashboardScreen│ │ MedicineTrackerScreen │ │ClinicTerminal │ │
│  └───────────┬───────────┘ └───────────┬───────────┘ └───────┬───────┘ │
│              │                         │                     │         │
│  ┌───────────┴─────────────────────────┴─────────────────────┴───────┐ │
│  │                     BruvoFlowMainViewModel                        │ │
│  │  - uiState: StateFlow<BruvoFlowUiState>                           │ │
│  │  - onMarkMedicineTaken(id)       - onCallNextPatient()            │ │
│  │  - onBookRefillToken()           - onBroadcastDelay(mins)         │ │
│  │  - onQueryAIExplainer(prompt)    - onSendNotification(alert)      │ │
│  └───────────────────────────────────┬───────────────────────────────┘ │
└──────────────────────────────────────┼─────────────────────────────────┘
                                       │
┌──────────────────────────────────────▼─────────────────────────────────┐
│               DATA & SERVICE ABSTRACTION LAYER (Mockable)              │
│  ┌───────────────────────┐ ┌───────────────────────┐ ┌───────────────┐ │
│  │    IQueueService      │ │   IMedicineService    │ │  IAiService   │ │
│  └───────────┬───────────┘ └───────────┬───────────┘ └───────┬───────┘ │
│              └─────────────────────────┼─────────────────────┘         │
│                                        ▼                               │
│                         BruvoFlowRepositoryImpl                        │
│            (Plug-and-play facade ready for Supabase/Claude)            │
└────────────────────────────────────────────────────────────────────────┘
```

### Models & State Contracts
- `QueueItem`: Token number, patient name, age/gender, status (`IN_CONSULTATION`, `NEXT_IN_LINE`, `WAITING`, `COMPLETED`), doctor name, cabin, slot time, chief complaint, vitals.
- `MedicineItem`: ID, name, dosage, frequency, times (`MORNING`, `AFTERNOON`, `NIGHT`), daysRemaining, pillsLeft, isTakenToday, needsRefill.
- `NotificationItem`: ID, title, description, timestamp, category (`QUEUE`, `MEDICINE`, `DELAY`), unread.
- `AiCallLog`: Timestamp, callerPhone, patientName, intent, summary, status (`CONFIRMED`, `FULFILLED`, `ESCALATED`).
- `AiChatMessage`: Sender (`USER`, `AI`), message, timestamp, suggestionChips.

---

## Implementation Steps

1. **Platform Metadata & Resources**: Set app name to "BruvoFlow" in `metadata.json` and `strings.xml`. Setup custom adaptive launcher icon with brand teal `#00e5bc` and dark base `#0b0f12`.
2. **Design Tokens & Theme (`Theme.kt`, `Color.kt`)**: Define `#0b0f12` background, `#151a21` surface, `#00e5bc` primary teal, `#232d3b` borders, and Plus Jakarta Sans / Inter typography scale.
3. **Domain Models & Contracts**: Create clean interfaces and data models for queue, medicine reminders, notifications, and AI assistant.
4. **State Management & ViewModel**: Implement `BruvoFlowViewModel` with pure callbacks (`onMarkMedicineTaken`, `onCallNextPatient`, `onBroadcastDelay`, `onQueryAIExplainer`, `onSendNotification`).
5. **Composables & Screens**:
   - `LiveQueueCard` & `TurnAlertBanner`
   - `MedicineTrackerView` (Schedule cards, countdown badge, refill CTA)
   - `NotificationDrawer` (Push notification center)
   - `ClinicTerminalScreen` (Doctor cabin, live triage queue, AI voice log feed)
   - `AiHealthAssistantScreen` (FBS SVG-like Canvas chart + conversational Q&A)
6. **Integration & Build Verification**: Compile and test the application with `compile_applet`.
