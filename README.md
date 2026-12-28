# GeoAttendance

An Android app for checking in at the office. You can mark attendance once a day, between **6:00 AM and 11:00 AM**, while you are within **50 meters** of your saved office location.

There is no server or account, and location is only used while the app is open. Records stay on the device and are left out of cloud backups.

<p align="center">
  <img src="./assets/attendance_main.png" alt="Home screen with office distance and check-in button" width="200"/>
  <img src="./assets/attendance_history.png" alt="Attendance history screen" width="200"/>
</p>

## How to use

1. Tap **Set Office Location** while at the office, and allow location access.
2. Tap **Mark Attendance** when the app says you are ready. The home screen then shows your check-in time.
3. Tap the clock icon to see your history.

If something blocks check-in, the home screen says what. It also warns you when GPS accuracy is too weak to trust the distance.

## Run the app

You need Android Studio, JDK 17 or newer, and a device or emulator with Android 7.0 or newer and Google Play services.

Open the project in Android Studio and run the `app` configuration, or use the terminal:

```bash
./gradlew assembleDebug       # build the APK
./gradlew testDebugUnitTest   # run the unit tests
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## How the code is organized

Built with Kotlin, Jetpack Compose, Hilt, Room, Coroutines/Flow, and the fused location provider.

```text
app/src/main/java/com/android/geoattendance/
├── presentation/   Compose screens and ViewModels
├── domain/         Attendance rules, models, and repository interfaces
├── data/           Room database and location services
├── di/             Hilt modules
└── ui/theme/       Colors and typography
```

`presentation` and `data` both depend on `domain`, which has no Android code.

To change the check-in hours or radius, edit [AttendancePolicy.kt](app/src/main/java/com/android/geoattendance/domain/model/AttendancePolicy.kt). The rules and on-screen text both follow it.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for how the app works and why.
