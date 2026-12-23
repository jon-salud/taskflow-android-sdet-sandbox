# TaskFlow Android SDET Sandbox

Hands-on Kotlin + Jetpack Compose template repository for the **Android UI Automation with Kotlin & Jetpack Compose for SDETs** course.

## Training Setup

Click **Use this template** on GitHub to create your own clean repository copy so you can run GitHub Actions Linux KVM CI and adjust repo settings freely.

### Option 1: GitHub Codespaces (Zero Local Install)
1. Open your template copy on GitHub, click **Code > Codespaces > Create codespace on main** (free GitHub account; no paid cloud account or credit card required).
2. In Codespaces, edit Kotlin tests, Robot DSLs, and workflows, and run fast static/JVM checks:
   ```sh
   bash scripts/audit-r3.sh
   ./gradlew testDebugUnitTest
   ```
3. Push a branch or open a pull request to run the full Android Emulator instrumented suite on GitHub Actions Linux KVM runners (`.github/workflows/android-ci.yml`).

*Note: Codespaces does not run the interactive Android Emulator UI or Layout Inspector; use Option 2 for local visual debugging.*

### Option 2: Local Android Studio + Emulator / `adb` (Recommended for Full Labs)
1. Install **Android Studio**, **JDK 17+**, and **Git**.
2. Clone your template copy:
   ```sh
   git clone https://github.com/<your-user>/taskflow-android-sdet-sandbox.git
   cd taskflow-android-sdet-sandbox
   ```
3. Run the workstation preflight and R3 hygiene audit:
   - macOS / Linux:
     ```sh
     bash scripts/doctor.sh
     bash scripts/audit-r3.sh
     ```
   - Windows PowerShell:
     ```powershell
     .\scripts\doctor.ps1
     ```
4. Open the folder in **Android Studio**, sync Gradle, and create/boot an AVD via **View > Tool Windows > Device Manager**.
5. Run checks from Terminal:
   - Unit, coroutine, `mockwebserver3`, and Robolectric tests: `./gradlew testDebugUnitTest` (Windows: `.\gradlew.bat testDebugUnitTest`)
   - Release isolation build check: `./gradlew assembleRelease` (Windows: `.\gradlew.bat assembleRelease`)
   - All instrumented tests on a booted emulator or USB device: `./gradlew connectedDebugAndroidTest`
   - Smoke subset only: `./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.annotation=com.taskflow.mobile.annotations.SmokeTest`
   - Layout Inspector: in Android Studio, open **Running Devices** and click **Toggle Layout Inspector**; open logs via **View > Tool Windows > Logcat**.

### If `doctor` fails
- **Required failures** (JDK `< 17`, missing `ANDROID_HOME` / `ANDROID_SDK_ROOT`, or missing `adb`): install the missing tool and reopen your terminal before continuing local Emulator labs (or switch to the GitHub Actions CI-PR workflow above).
- **Optional warnings** (no local AVD yet, missing `gh` CLI): safe to ignore until you need that specific tool.

## Repository Layout
- `app/src/main/` - Production Kotlin + Jetpack Compose app (`LoginScreen`, `TasksScreen` with `LazyColumn`, `DialogsScreen`, `ReportWebViewScreen` using `AndroidView` + `WebView`) plus `TaskIdValidator`, `TaskRepository`, and `HttpTaskRepository`.
- `app/src/debug/` - Debug-only `PlatformHooks` (`BugModesDialog`, opt-in bug modes, intent extras, role quick-fill, biometric stub, `SeededDebugTaskRepository`, `WebView` remote debugging, and `usesCleartextTraffic="true"`).
- `app/src/release/` - Production no-op `PlatformHooks` (zero test backdoors, bug modes, or hardcoded credentials).
- `app/src/test/` - Fast JVM unit tests, coroutine tests (`runTest`), OkHttp `mockwebserver3` tests, and Robolectric Compose tests.
- `app/src/androidTest/` - Instrumented tests using Compose UI Test v2 APIs (`androidx.compose.ui.test.junit4.v2.*`), Robot DSLs (`robots/TaskFlowRobots.kt`), `waitUntil` synchronization, Espresso-Web, UI Automator, and state-isolation checks.
- `scripts/` - `doctor.sh`, `doctor.ps1`, and `audit-r3.sh` (non-certifying Pathway A self-check).

## License
MIT (see [LICENSE](LICENSE)). See [SECURITY.md](SECURITY.md) for intentional-bug disclaimers.
