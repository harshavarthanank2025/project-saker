# Live Location Tracker

A minimal Android app that displays the current device's location while the app is visible. Location updates stop automatically when the app is no longer visible. Nothing is uploaded or shared with a server.

## Build and run

Install Android Studio with Android SDK 35 and JDK 17. Install Gradle 8.11.1, open a terminal in this folder, and generate the Gradle wrapper once:

```powershell
gradle wrapper --gradle-version 8.11.1
```

Then open this folder in Android Studio and run the `app` configuration on an Android device or emulator. The device/emulator must have location enabled. Tap **Start** and grant location permission when prompted; tap **Stop** to end updates.

The project uses Android Gradle Plugin 8.10.1 and Kotlin 2.1.20.