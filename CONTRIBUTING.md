# Contributing

This sandbox is maintained upstream as part of the `training-library` curriculum and mirrored cleanly via `git subtree`.

- Report bugs or lab friction using `.github/ISSUE_TEMPLATE/lab-issue.md`.
- Keep changes minimal, verified with `scripts/audit-r3.sh`, `./gradlew testDebugUnitTest`, `./gradlew assembleRelease`, and instrumented smoke tests.
- Do not commit real credentials, signing keystores (`*.jks`), `google-services.json`, or raw PII/Logcat dumps.
- Avoid automated dependency-bump PRs on mirrored template copies to keep subtree history clean.
