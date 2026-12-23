#!/usr/bin/env bash
set -euo pipefail

ERRORS=0
fail() {
  echo "[FAIL] $1"
  ERRORS=$((ERRORS + 1))
}
pass() {
  echo "[PASS] $1"
}

echo "TaskFlow Android SDET Sandbox - R3 Hygiene Audit (Pathway A non-certifying)"
echo "-------------------------------------------------------------------------"

# 1. Keep test backdoors, bug modes, and hardcoded role passwords out of src/main and src/release
BACKDOOR_RE='BugModesDialog|SeededDebugTaskRepository|sensitive-log-leak|cross-tenant-deeplink|auth-expiry|TaskFlow-.*-Pass1!|setWebContentsDebuggingEnabled\(true\)|bug-mode'
if grep -rnE "$BACKDOOR_RE" app/src/main/ app/src/release/ >/dev/null 2>&1; then
  grep -rnE "$BACKDOOR_RE" app/src/main/ app/src/release/
  fail "Found debug/test-only hook token inside app/src/main/ or app/src/release/"
else
  pass "Zero debug-hook or hardcoded-credential tokens in app/src/main/ and app/src/release/"
fi

# 2. Keep cleartext HTTP disabled in main and release manifests
if grep -rnE 'usesCleartextTraffic="true"' app/src/main/AndroidManifest.xml app/src/release/ >/dev/null 2>&1; then
  grep -rnE 'usesCleartextTraffic="true"' app/src/main/AndroidManifest.xml app/src/release/ || true
  fail "app/src/main or app/src/release manifest permits cleartext traffic"
else
  pass "app/src/main and app/src/release do not permit cleartext HTTP"
fi

# 3. Forbid Thread.sleep / sleep() in instrumented UI tests
if grep -rnE 'Thread\.sleep|\bsleep\s*\(' app/src/androidTest/ >/dev/null 2>&1; then
  grep -rnE 'Thread\.sleep|\bsleep\s*\(' app/src/androidTest/
  fail "Found Thread.sleep/sleep() in app/src/androidTest/"
else
  pass "Zero Thread.sleep()/sleep() calls in app/src/androidTest/"
fi

# 4. Flag un-ticketed @Ignore / @FlakyTest suppression in tests
if grep -rnE '@(Ignore|FlakyTest)\b' app/src/androidTest/ app/src/test/ 2>/dev/null | grep -vE 'TODO\([A-Z]+-[0-9]+\)|JIRA|GH-[0-9]+|#[0-9]+' | grep -q .; then
  grep -rnE '@(Ignore|FlakyTest)\b' app/src/androidTest/ app/src/test/ 2>/dev/null | grep -vE 'TODO\([A-Z]+-[0-9]+\)|JIRA|GH-[0-9]+|#[0-9]+'
  fail "Found @Ignore or @FlakyTest without an owner/ticket reference"
else
  pass "No un-ticketed @Ignore/@FlakyTest annotations in tests"
fi

# 5. Ensure CI workflow does not mask failing UI checks with continue-on-error: true
if [ -d ".github/workflows" ] && grep -rnE 'continue-on-error:\s*true' .github/workflows/ >/dev/null 2>&1; then
  grep -rnE 'continue-on-error:\s*true' .github/workflows/
  fail "CI workflow contains continue-on-error: true"
else
  pass "No continue-on-error: true masking failures in .github/workflows/"
fi

# 6. Flag obvious credential or token logging in androidTest and CI workflows
CRED_LOG_RE='(Log\.[diewv]|println|echo).*(password|token|authorization|bearer|secret|api[_-]?key)'
if grep -rniE "$CRED_LOG_RE" app/src/androidTest/ .github/workflows/ 2>/dev/null | grep -vE 'redact|mask|grep|CRED_LOG_RE|check' | grep -q .; then
  grep -rniE "$CRED_LOG_RE" app/src/androidTest/ .github/workflows/ 2>/dev/null | grep -vE 'redact|mask|grep|CRED_LOG_RE|check'
  fail "Potential credential/token logging found in app/src/androidTest/ or .github/workflows/"
else
  pass "No obvious credential/token logging patterns in app/src/androidTest/ or .github/workflows/"
fi

# 7. Confirm no accidental secrets/keystores committed
if find . -maxdepth 4 \( -name '*.jks' -o -name '*.keystore' -o -name 'google-services.json' \) -not -path './.git/*' | grep -q .; then
  fail "Found committed signing keystore or google-services.json"
else
  pass "No signing keystores or google-services.json committed"
fi

echo "-------------------------------------------------------------------------"
if [ "$ERRORS" -ne 0 ]; then
  echo "R3 static hygiene audit failed with $ERRORS issue(s)."
  exit 1
fi
echo "R3 static hygiene audit passed (static checks only; run Gradle tests for runtime isolation and Pathway B/C human review for R3 certification)."
