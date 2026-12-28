# Architecture

GeoAttendance is a single-module app with three layers. For what the app does and how to run it, see the [README](../README.md).

## Layers

```mermaid
flowchart LR
    presentation["presentation<br/>Compose screens, ViewModels"] --> domain["domain<br/>rules, models, repository interfaces"]
    data["data<br/>Room, location services"] --> domain
```

`domain` has no Android code, so the attendance rules can be tested without a device. It declares the repository interfaces, `data` implements them, and Hilt connects the two in `di/`.

In `presentation`, each screen has two parts. The *Route* handles the ViewModel, permissions, and settings screens. The *Screen* only draws the state it is given.

## How the home screen stays up to date

`ObserveAttendanceSnapshotUseCase` combines four sources into one `AttendanceSnapshot`:

```mermaid
flowchart LR
    office[Saved office] --> snapshot[AttendanceSnapshot]
    location[Live location] --> snapshot
    today[Today's check-in] --> snapshot
    clock[Clock, every 30 s] --> snapshot
    snapshot --> vm[AttendanceViewModel] --> screen[AttendanceScreen]
```

When any source changes, eligibility is worked out again and the screen updates.

## How a check-in works

1. The user taps **Mark Attendance**, which is only enabled when they are eligible.
2. `MarkAttendanceUseCase` asks for a fresh location instead of reusing the one on screen.
3. `CheckAttendanceEligibilityUseCase` finds the first problem, in this order: no office, already checked in today, no location, outside check-in hours, too far away.
4. The result is saved. If the user already checked in today, nothing is saved.

An attempt can still fail after the button was enabled, for example if the user has just walked out of range. It is then saved in history as failed.

## Why it works this way

- **One policy object.** `AttendancePolicy` holds the hours and radius, so the rules and the on-screen text cannot disagree.
- **Location access is checked every second.** Android does not notify apps when a permission changes. Checking also picks up location being turned on from quick settings.
- **Location stops when the home screen is hidden.** Updates end five seconds after the screen goes away. The delay avoids a restart when the device rotates.
- **Weak accuracy warns but does not block.** Approximate location is accepted, so a check-in can succeed with a poor GPS fix.
- **History is excluded from cloud backup.** It contains the user's location.

## Where to change things

Paths are relative to `app/src/main/java/com/android/geoattendance/`.

| To change | Edit |
|---|---|
| Check-in hours or radius | `domain/model/AttendancePolicy.kt` |
| Eligibility rules | `AttendanceEligibilityReason.kt` and `CheckAttendanceEligibilityUseCase.kt` in `domain/`, then the message in `presentation/attendance/AttendanceEligibilityUiMapper.kt` |
| Location update speed or timeout | `data/repository/FusedLocationRepositoryImpl.kt` |
| Fields saved with each check-in | `AttendanceRecord`, `AttendanceRecordEntity`, and their mapper. Raise the database version and add a Room migration, or existing installs will crash. |

Unit tests are in `app/src/test`. They use the fake repositories and clock in `Fakes.kt`.
