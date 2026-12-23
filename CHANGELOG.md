# Changelog

All notable changes to `taskflow-android-sdet-sandbox` are documented in this file.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and Semantic Versioning.

## [1.0.0] - 2026-12-23

### Added
- Kotlin + Jetpack Compose port of `TaskFlowMobile` with Login, Tasks (`LazyColumn`), Dialogs/Permissions, and hybrid `AndroidView` `WebView` Report tabs.
- Strict `src/debug/` vs `src/release/` hook isolation (`PlatformHooks.kt`) with opt-in bug modes, intent/deep-link controls, role quick-fill, and WebView debugging confined strictly to `debug`.
- JVM unit tests (`TaskIdValidatorTest`), coroutine tests (`TaskRepositoryCoroutinesTest`), OkHttp `mockwebserver3` tests (`MockWebServerTaskRepositoryTest`), and Robolectric Compose tests (`TaskFlowRobolectricTest`).
- Instrumented UI suites using Compose UI Test v2 APIs (`androidx.compose.ui.test.junit4.v2.*`), Robot DSL helpers, `mainClock`/`waitUntil` synchronization, Espresso-Web hybrid assertions, UI Automator permission/system-dialog checks, and state-isolation tests.
- Preflight `scripts/doctor.sh` (and `scripts/doctor.ps1`) plus Pathway A R3 hygiene verifier `scripts/audit-r3.sh`.
- GitHub Actions Linux KVM workflow (`.github/workflows/android-ci.yml`) with actions pinned to verified 40-char commit SHAs.
