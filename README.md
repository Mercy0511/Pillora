# Pillora – Offline-First Medicine & Hydration Companion 💊💧

**Pillora** is a professional, offline-first Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3**. Designed following MVVM architecture and clean code principles, Pillora helps users safely manage medication schedules, track inventory stock, record daily hydration, generate doctor PDF reports, and receive reliable background reminders without requiring an internet connection.

---

## 📌 Table of Contents
- [1. Project Overview](#1-project-overview)
- [2. Features Implemented](#2-features-implemented)
- [3. Key Concepts Used](#3-key-concepts-used)
- [4. Technical Implementation](#4-technical-implementation)
- [5. System Architecture](#5-system-architecture)
- [6. Database Design](#6-database-design)
- [7. Reminder & Alarm Workflow](#7-reminder--alarm-workflow)
- [8. Project Structure](#8-project-structure)
- [9. Technology Stack & Dependencies](#9-technology-stack--dependencies)
- [10. Setup & Build Instructions](#10-setup--build-instructions)
- [11. Learning Outcomes](#11-learning-outcomes)

---

## 1. Project Overview

**Pillora** solves the challenge of medication non-adherence and health tracking by offering a completely private, offline-first solution. Unlike cloud-dependent health apps that expose sensitive medical data or fail without connectivity, Pillora stores all user schedules, pill stocks, dose history logs, and hydration records locally using **Room SQLite** and Android `SharedPreferences`.

### Core Goals:
- **Medication Inventory & Scheduling**: Track remaining stock, dose amounts, food instructions, and custom 12-hour AM/PM reminder times.
- **Reliable Background Alarms**: Trigger exact alarms via `AlarmManager` with automatic fallback handling and `BOOT_COMPLETED` receivers for device restart recovery.
- **Hydration Tracking**: Monitor daily water goals with custom volume logging and scheduled hydration alarms.
- **Medical Report Generation**: Export doctor-ready A4 PDF reports and formatted text summaries directly via Android `FileProvider`.
- **Privacy & Security**: Native biometric lock (`BiometricPrompt`) and local encrypted JSON backup/restore.

---

## 2. Features Implemented

### 💊 Medicine Management
- **Add / Edit / Delete Medications**: Record medication name, dosage (with dynamic units & custom text entry), pill type (*Tablet, Capsule, Syrup, Drops, Injection, Cream, Other*), food instructions (*Before Food, After Food, With Food, Anytime*), and initial stock count.
- **Interactive 12-Hour AM/PM Time Picker**: Dialog supporting 12-hour hour/minute selection with dedicated AM/PM toggles, accurately parsed to 24-hour exact calendar triggers.
- **Automatic Stock Deduction**: Marking a dose as *"Taken"* automatically decrements the remaining stock count by 1 in the database.
- **Low-Stock Warnings & Quick Refill**: Highlights medicines with 3 or fewer pills remaining in red with a 1-tap **"+ Refill (30)"** action.
- **Real-time Search & Filter Chips**: Instant category filtering (*All, Tablet, Capsule, Syrup, Drops*) and real-time search query matching.

### ☀️ Home Dashboard
- **Greeting & Date Banner**: Dynamic greeting based on system time (*Good Morning, Good Afternoon, Good Evening*).
- **Today's Adherence Score**: Visual `LinearProgressIndicator` showing completed vs. total scheduled doses for the day.
- **Next Dose Card**: Highlights the immediate upcoming dose with scheduled time and food instructions.
- **1-Tap Action Schedule**: Log doses directly as *"Taken"* or *"Skipped"* with instant database updates.

### 💧 Water & Hydration Tracker
- **Daily Progress Gauge**: Circular progress gauge tracking current intake vs. 2,000 ml daily goal.
- **Quick-Add Presets**: 1-tap logging buttons (+150 ml Glass, +250 ml Cup, +350 ml Bottle, +500 ml Large Container) and custom ml amount input dialog.
- **Water History Log**: Chronological list of logged water entries with timestamps and individual entry deletion.
- **Scheduled Hydration Alarms**: Background notifications for Morning, Afternoon, Evening, and Night water reminders.

### 📜 Dose History & Analytics
- **Date Navigation Feed**: Day-by-day navigation showing historical dose logs.
- **Dose Status Summaries**: 3-column breakdown of Taken, Skipped, and Missed doses.
- **Weekly Adherence Bar Chart**: Visual bar graph of dose completion across the week.
- **PDF & Text Export**: Generate native A4 PDF reports or formatted plain text summaries for healthcare providers.

### ⚙️ Settings & System Security
- **Master Alarms Toggle**: Enable or disable all medicine reminder alarms with a single switch.
- **Custom Reminder Sound**: Select notification sounds (*Default Notification, Gentle Chime, Digital Alarm, Crystal Bell*) with live audio preview.
- **Vibration Alerts**: Master toggle and live 500ms vibration test via Android `Vibrator` / `VibratorManager`.
- **Snooze Duration**: Configurable snooze options (5, 10, 15, 30, 60 minutes).
- **Theme Mode**: Switch dynamically between *System Default*, *Light Theme*, and *Dark Theme*.
- **Biometric Security**: Native Android fingerprint/face unlock check via `BiometricPrompt`.
- **Encrypted Local Backup & Restore**: Export and import complete database snapshots to JSON without external cloud servers.
- **Emergency Medical ID**: Quick access dialog showing blood type, emergency contact, and medical summary.

---

## 3. Key Concepts Used

### 📱 Android Development & Jetpack Libraries
- **Kotlin & Coroutines**: Asynchronous database and preference operations powered by `viewModelScope`, `Dispatchers.IO`, `StateFlow`, and `callbackFlow`.
- **Jetpack Compose**: Declarative UI development utilizing `Scaffold`, `LazyColumn`, `ExposedDropdownMenuBox`, `Card`, `AlertDialog`, and `LinearProgressIndicator`.
- **Material 3 Design System**: Custom theme wrapper (`PilloraTheme`), Material 3 color schemes (`lightColorScheme`, `darkColorScheme`), typography, and outline icons (`Icons.Outlined.*`).
- **Room SQLite Database**: Local data persistence using `@Entity`, `@Dao`, `@Database`, and reactive Kotlin `Flow` queries.
- **ViewModel & StateFlow**: State management using lifecycle-aware ViewModels and `collectAsStateWithLifecycle()`.
- **AlarmManager & BroadcastReceiver**: Background alarm scheduling using `AlarmManager.RTC_WAKEUP` and receivers for boot recovery (`BOOT_COMPLETED`) and alarm triggers.
- **Android Notifications & Channels**: High-priority notification channels with custom sounds, vibration patterns, and `PendingIntent` content intent navigation.
- **Android Biometric API**: Hardware biometric verification using `androidx.biometric:biometric`.
- **FileProvider & Canvas PDF Generation**: PDF rendering using `android.graphics.pdf.PdfDocument` and URI sharing via `FileProvider`.

---

## 4. Technical Implementation

```
┌─────────────────────────────────────────────────────────┐
│                      Jetpack Compose                    │
│      (HomeScreen, MedicinesScreen, SettingsScreen)      │
└────────────────────────────┬────────────────────────────┘
                             │ Observes StateFlow
                             ▼
┌─────────────────────────────────────────────────────────┐
│                    MedicineViewModel                    │
│   (Manages UI State, Profile Selection, Coroutines)    │
└────────────────────────────┬────────────────────────────┘
                             │ Delegates Operations
                             ▼
┌─────────────────────────────────────────────────────────┐
│                   MedicineRepository                    │
│       (Encapsulates MedicineDao & DoseRecordDao)        │
└────────────────────────────┬────────────────────────────┘
                             │ Reactive Flow Queries
                             ▼
┌─────────────────────────────────────────────────────────┐
│                  Room SQLite Database                   │
│          (medicines, dose_records, water_entries)       │
└─────────────────────────────────────────────────────────┘
```

### Internal Working of Key Features:
1. **Dose Action & Stock Deduction**:
   When a user taps *"Take"* on the Home screen or notification, `MedicineViewModel.recordDoseAction()` executes a coroutine on `Dispatchers.IO`. It inserts a new `DoseRecord` entry into SQLite and atomically calls `MedicineDao.decrementStock(id)`, updating the UI reactively via `StateFlow`.

2. **12-Hour AM/PM Reminder Scheduling**:
   When a medicine is saved, `ReminderScheduler.scheduleReminder()` parses the 12-hour AM/PM string (`"08:30 AM"`) using `SimpleDateFormat("hh:mm a", Locale.US)` into 24-hour hour (`8`) and minute (`30`). It builds a `Calendar` target time and schedules an exact `RTC_WAKEUP` alarm via `AlarmManager`.

3. **OEM Exception-Safe Alarms**:
   To prevent `SecurityException` crashes on Android 12+ or strict OEM ROMs (Xiaomi, Samsung) when exact alarm permissions are restricted, alarm calls are wrapped in `try-catch` blocks with automatic fallback to `setAndAllowWhileIdle()` or standard `set()`.

4. **PDF Report Generation**:
   `PdfReportGenerator` instantiates an A4 `PdfDocument` canvas (`595x842` points), draws structured headers, active medicine tables, stock counts, and hydration totals using `Paint`, writes the buffer to `cacheDir`, and shares it safely via `FileProvider`.

---

## 5. System Architecture

Pillora follows the standard **Model-View-ViewModel (MVVM)** architecture paired with a modular package layout:

- **UI Layer (`dev.ell.pillora.ui`)**: Declarative composables separated into feature packages (`home`, `medicines`, `history`, `reports`, `settings`, `water`). UI elements rely on immutable state parameters and pass user events up via lambda callbacks.
- **ViewModel Layer (`dev.ell.pillora.viewmodel`)**: Holds UI state in `StateFlow` streams using `stateIn()` with `SharingStarted.WhileSubscribed(5000)`.
- **Data Layer (`dev.ell.pillora.data` & `dev.ell.pillora.water`)**: Repository classes (`MedicineRepository`, `WaterRepository`) that abstract Room DAOs and provide single sources of truth.
- **Background Layer (`dev.ell.pillora.notifications`)**: Handlers for alarms, boot persistence, and system notifications.

---

## 6. Database Design

Pillora uses **Room SQLite Database** (`PilloraDatabase`) version `3` with non-destructive fallback migration support.

```
┌──────────────────────────────────┐        ┌──────────────────────────────────┐
│            medicines             │        │           dose_records           │
├──────────────────────────────────┤        ├──────────────────────────────────┤
│ id: Int (PK, AutoGen)            │        │ id: Int (PK, AutoGen)            │
│ name: String                     │        │ medicineId: Int                  │
│ dosage: String                   │        │ medicineName: String             │
│ type: String                     │        │ dosage: String                   │
│ reminderTime: String             │        │ scheduledTime: String            │
│ reminderTimes: String            │        │ actionTime: Long                 │
│ stock: Int                       │        │ status: String                   │
│ foodInstruction: String          │        │ profileId: Int                   │
│ notes: String                    │        │ note: String                     │
│ isActive: Boolean                │        └──────────────────────────────────┘
│ shape: String                    │
│ colorHex: String                 │        ┌──────────────────────────────────┐
│ isPRN: Boolean                   │        │          water_entries           │
│ expiryDate: Long                 │        ├──────────────────────────────────┤
│ doctorName: String               │        │ id: Int (PK, AutoGen)            │
│ warningNotes: String             │        │ amountMl: Int                    │
│ profileId: Int                   │        │ dateKey: String                  │
└──────────────────────────────────┘        │ timestamp: Long                  │
                                            └──────────────────────────────────┘
```

---

## 7. Reminder & Alarm Workflow

```
User Adds/Edits Medicine ──► ReminderScheduler.scheduleReminder()
                                    │
                                    ▼
                          AlarmManager.setExactAndAllowWhileIdle()
                                    │
                                    ▼ (Fires at Scheduled Time)
                          ReminderReceiver.onReceive()
                                    │
       ┌────────────────────────────┴────────────────────────────┐
       ▼                                                         ▼
Build Notification Channel                               Show High-Priority Notification
(Custom Sound & Vibration)                               (Content Intent -> MainActivity)
                                                                 │
                                                                 ▼
                                                    Device Reboot Event (BOOT_COMPLETED)
                                                                 │
                                                                 ▼
                                                     ReminderBootReceiver
                                                                 │
                                                                 ▼
                                                  Reschedules Active Alarms in Room
```

---

## 8. Project Structure

```text
dev.ell.pillora/
│
├── MainActivity.kt                       # Entry Activity initializing Theme & Navigation
│
├── navigation/
│   ├── AppNavigation.kt                  # Main Scaffold & Tab View Switcher
│   └── Screen.kt                         # Sealed Navigation Destinations & Icons
│
├── ui/
│   ├── theme/
│   │   ├── Color.kt                      # Application Color Tokens
│   │   ├── Theme.kt                      # PilloraTheme Dynamic Palette Wrapper
│   │   └── Type.kt                       # Material 3 Typography Scale
│   │
│   ├── components/
│   │   ├── AppBottomBar.kt               # Material 3 Bottom Navigation Bar
│   │   ├── AppCard.kt                    # Standardized Flat Surface Card Wrapper
│   │   └── EmptyState.kt                 # Reusable Empty List Placeholder
│   │
│   └── screens/
│       ├── home/                         # Home Dashboard Screen & Components
│       ├── medicines/                    # Medicine Inventory Screen, Dialogs & Pickers
│       ├── history/                      # Dose Log History Screen & Summaries
│       ├── reports/                      # Analytics Screen & Weekly Bar Charts
│       ├── settings/                     # Settings Sub-modules (About, Appearance, Notifications)
│       └── water/                        # Hydration Dashboard & Water History Screen
│
├── data/                                 # Room Entities, DAOs, Database & Repository
├── notifications/                        # Alarm Schedulers & Broadcast Receivers
├── preferences/                          # PilloraPreferences (SharedPreferences Flow)
├── utils/                                # BackupManager, BiometricLockManager, PdfReportGenerator
├── viewmodel/                            # MedicineViewModel State Holder
└── water/                                # Water Intake Entity, DAO, Repository & ViewModel
```

---

## 9. Technology Stack & Dependencies

### Core Environment:
- **Language**: Kotlin `2.4.20`
- **Build Tool**: Gradle `9.1.1` (Android Gradle Plugin `9.1.1`, KSP `2.0.21-1.0.27`)
- **Target SDK**: Android 37 (`minSdk = 26`, `targetSdk = 37`)

### AndroidX & Jetpack Libraries:
- **UI Framework**: Jetpack Compose (`1.12.1`)
- **Design System**: Compose Material 3 (`1.12.0-alpha03`) & Material Icons Extended (`1.7.8`)
- **Database**: Room Database (`2.7.0-alpha13`)
- **Lifecycle & State**: Lifecycle Runtime Compose & ViewModel Compose (`2.11.0`)
- **Security**: AndroidX Biometric (`1.1.0`)
- **Core KTX**: AndroidX Core KTX (`1.19.1`) & Activity Compose (`1.13.0`)

---

## 10. Setup and Build Instructions

### Prerequisites:
- **Android Studio**: Ladybug (2024.2.1) or newer
- **JDK**: Java 11 or higher
- **Android SDK**: API 37 installed

### Building from Source:
1. **Clone Repository**:
   ```bash
   git clone https://github.com/your-username/Pillora.git
   cd Pillora
   ```

2. **Sync Gradle**:
   Open the project in Android Studio and trigger a Gradle sync.

3. **Build Debug APK**:
   ```bash
   ./gradlew androidApp:assembleDebug
   ```

4. **Run on Emulator / Device**:
   Select the `androidApp` run configuration in Android Studio and press **Run (Shift + F10)**.

---

## 11. Learning Outcomes

This project demonstrates advanced native Android software engineering concepts:

1. **Architecture & State Management**: Implementing Clean Architecture with MVVM, decoupling UI state from ViewModels using `StateFlow` and immutable state parameters.
2. **Offline Data Persistence**: Designing Room SQLite databases with custom entities, reactive DAOs, type converters, and non-destructive database migrations.
3. **Background Alarm Systems**: Mastering exact alarms via `AlarmManager`, notification channels, high-priority alerts, and device reboot persistence using `BroadcastReceiver`.
4. **Declarative UI**: Building modular UI components with Jetpack Compose, Material 3 design tokens, outline navigation icons, and custom composables.
5. **Android System Interop**: Leveraging hardware biometric authentication (`BiometricPrompt`), canvas PDF generation (`PdfDocument`), and secure file sharing with `FileProvider`.
6. **Code Quality & Testing**: Structuring multi-package Kotlin projects with zero linter warnings, robust error handling, and Android Studio `@Preview` composable support.

---

*Pillora — Reliable, Private, and Offline-First Healthcare Companion.*
