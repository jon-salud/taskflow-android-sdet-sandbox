# Security Policy

## Educational / Intentional-Bug Disclaimer
`TaskFlowMobile` includes **intentional opt-in bug modes** (such as `sensitive-log-leak`, `cross-tenant-deeplink`, `auth-expiry`, and `api-500`) strictly for hands-on QA and test-automation training. All test-only launch extras (`bug_modes`, `reset_state`, `session_id`, `api_base_url`), bug-mode toggles, role quick-fill chips, biometric stub login, and `WebView` remote debugging live strictly inside `app/src/debug/` (with a clean no-op `PlatformHooks` implementation in `app/src/release/`). Release builds omit cleartext HTTP (`usesCleartextTraffic`), test backdoors, and hardcoded test credentials. Never copy intentional-bug patterns into production software.

## Reporting Issues
To report an unintended vulnerability or security issue in this template repository, email **me@jonsalud.net** with reproduction steps and expected behavior.
