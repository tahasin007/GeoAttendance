# GeoAttendance

GeoAttendance is a native Android geo-fenced attendance application. It saves an office location locally, observes the device's foreground location, calculates the distance to the office, and validates user-triggered attendance attempts against a 50-meter radius and a 6:00 AM–11:00 AM local-time window.

The application stores the office configuration and complete attendance-attempt history on the device. It has no server, authentication, background tracking, automatic daily records, holiday rules, or leave management.

## Technology Stack

- Kotlin
- Jetpack Compose and Material 3
- MVVM with immutable `StateFlow`
- Clean layered architecture
- Room with SQLite
- `FusedLocationProviderClient`
- Hilt dependency injection
- Navigation Compose
- Kotlin Coroutines and Flow

The minimum supported Android version is Android 7.0 (API 24). A device or emulator with Google Play services is required for fused location.

## Architecture and Approach

GeoAttendance uses MVVM with a layered Clean Architecture approach. Presentation depends on domain use cases, domain declares framework-independent models and repository contracts, and the data layer implements those contracts with Room and Google Play services.

`AttendanceViewModel` combines the saved office, permission state, current location, eligibility, submission state, and daily-success state into `AttendanceUiState`. `AttendanceHistoryViewModel` exposes the Room-backed attendance history as an immutable `StateFlow`.

Route composables contain Android/ViewModel integration, while screen composables remain stateless:

- `AttendanceRoute` handles ViewModel collection, runtime permissions, lifecycle observation, snackbar messages, and settings intents.
- `AttendanceScreen` renders `AttendanceUiState` and emits callbacks.
- `AttendanceHistoryRoute` collects history from its ViewModel.
- `AttendanceHistoryScreen` renders the history list and navigation callback.

The domain layer does not depend on Android framework classes, Room, Compose, or the data layer. Compose screens never call repositories or data sources directly.

## Project Structure

```text
app/src/main/java/com/android/geoattendance/
├── data/
│   ├── local/          Room entities, DAO, and database
│   ├── mapper/         Data-to-domain and domain-to-data mapping
│   └── repository/     Room and fused-location repository implementations
├── di/                 Hilt providers and interface bindings
├── domain/
│   ├── model/          Framework-independent models and result types
│   ├── repository/     Repository interfaces
│   ├── time/           Injectable clock and time-zone abstraction
│   └── usecase/        Attendance business rules and application operations
├── presentation/
│   ├── attendance/     Route, screen, ViewModel, state, actions, and UI mappers
│   ├── history/        History route, screen, and ViewModel
│   ├── components/     Reusable Compose components
│   └── navigation/     Two-screen Navigation Compose graph
└── ui/theme/           Material color and typography configuration
```

Important domain use cases include:

- `SetOfficeLocationUseCase`
- `ObserveOfficeLocationUseCase`
- `ObserveCurrentLocationUseCase`
- `CheckAttendanceEligibilityUseCase`
- `MarkAttendanceUseCase`
- `HasMarkedAttendanceTodayUseCase`
- `ObserveAttendanceHistoryUseCase`

## Attendance Validation

The office location is stored as a singleton Room record. Attendance history is append-only and contains only attempts explicitly triggered by tapping **Mark Attendance**.

An attempt is evaluated in this order:

1. Location permission must be granted.
2. Device location must be enabled and a current location must be available.
3. Device-local time must be at or after 6:00 AM and before 11:00 AM.
4. The calculated office distance must be 50 meters or less.
5. The user must not already have a successful attendance record for the current local calendar day.

Distance is calculated in the domain layer using the Haversine formula. The 50-meter boundary is inclusive.

The persisted statuses are:

- `SUCCESS`
- `FAILED_OUT_OF_RANGE`
- `FAILED_LOCATION_UNAVAILABLE`
- `FAILED_PERMISSION_DENIED`
- `FAILED_OUTSIDE_ALLOWED_TIME`

Failed user-triggered attempts remain in history. After one successful attendance on a local calendar day, the button is disabled and the domain use case also rejects another successful submission. A new day does not create a record automatically; it only makes submission available again.

## Location Updates and Permissions

`FusedLocationRepositoryImpl` exposes location updates through a cold `callbackFlow`. It requests high-accuracy foreground updates with:

- Preferred interval: 5 seconds
- Minimum accepted interval: 2 seconds
- Initial-fix timeout: 15 seconds
- Permission/provider-state check: every 1 second while observation is active

Android determines the actual delivery frequency based on GPS signal, approximate versus precise permission, device conditions, and Play services. If a new stream receives no fix within 15 seconds, the UI reports that the current location is unavailable.

The application requests `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`. Approximate location is accepted when it supplies usable coordinates. Background location permission is neither requested nor used.

## Generative AI Usage

Generative AI was used as a development assistant for architecture planning, implementation review, Compose UI structure, Room and Hilt integration, location-flow troubleshooting, refactoring, and technical documentation. The generated work was compiled and checked with Android lint after implementation changes.

Essential prompts included:

- “Implement a native Android geo-fenced attendance system using Kotlin, Jetpack Compose, MVVM, Clean Architecture, Room, FusedLocationProviderClient, Hilt, Flow, and Navigation Compose.”
- “Keep repository interfaces in the domain layer and repository implementations in the data layer.”
- “Store only user-triggered attendance attempts and enforce the required failure statuses.”
- “Use a 50-meter office radius and allow attendance from 6:00 AM until 11:00 AM local device time.”
- “Investigate transient current-location unavailable states and avoid restarting a healthy location stream.”
- “Prevent more than one successful attendance submission per local calendar day.”
- “Separate route composables from stateless screen composables and review the project for MVVM Clean Architecture.”

## How to Run

### Prerequisites

- Android Studio with JDK 17 or newer
- Android SDK/API 24 or newer installed
- An Android device or emulator with Google Play services
- Device location enabled

### Clone and build

```bash
git clone <repository-url>
cd GeoAttendance
```

Open the project directory in Android Studio, allow Gradle sync to complete, select the `app` run configuration, and run it on a device or emulator.

Alternatively, build the debug APK from the terminal:

```bash
# macOS or Linux
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

## Screenshots

<p align="center">
  <img src="./assets/attendance_main.png" alt="Home screen showing scheduled apps" width="200" height="420"/>
  <img src="./assets/attendance_history.png" alt="Edit screen for modifying a scheduled app" width="200" height="420"/> 
</p>
