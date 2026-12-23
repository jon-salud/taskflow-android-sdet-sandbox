#!/usr/bin/env bash
set -euo pipefail

PASS=0
WARN=0
FAIL=0

check_req() {
  local label="$1"
  shift
  if "$@" >/dev/null 2>&1; then
    echo "[PASS] (required) $label"
    PASS=$((PASS + 1))
  else
    echo "[FAIL] (required) $label"
    FAIL=$((FAIL + 1))
  fi
}

check_opt() {
  local label="$1"
  shift
  if "$@" >/dev/null 2>&1; then
    echo "[PASS] (optional) $label"
    PASS=$((PASS + 1))
  else
    echo "[WARN] (optional) $label not found"
    WARN=$((WARN + 1))
  fi
}

echo "TaskFlow Android SDET Sandbox - Workstation Doctor"
echo "--------------------------------------------------"
check_req "Java (JDK 17+) installed" bash -c 'java -version 2>&1 | grep -Eq "version \"(1[7-9]|[2-9][0-9])"'
check_req "Gradle wrapper present" test -f "./gradlew"
check_req "Android app module present" test -f "app/build.gradle.kts"
check_req "ANDROID_HOME or ANDROID_SDK_ROOT set" bash -c 'test -n "${ANDROID_HOME:-}" || test -n "${ANDROID_SDK_ROOT:-}"'

SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
check_req "adb available (PATH or Android SDK)" bash -c 'command -v adb >/dev/null 2>&1 || (test -n "'"$SDK_DIR"'" && test -x "'"$SDK_DIR"'/platform-tools/adb")'
if ! command -v adb >/dev/null 2>&1 && [ -n "$SDK_DIR" ] && [ -x "$SDK_DIR/platform-tools/adb" ]; then
  echo "[WARN] (optional) adb found in $SDK_DIR/platform-tools but missing from PATH; add it to PATH before running adb commands"
  WARN=$((WARN + 1))
fi

OS_NAME="$(uname -s)"
if [ "$OS_NAME" = "Darwin" ]; then
  check_opt "macOS Hypervisor.Framework available" sysctl -n kern.hv_support
elif [ "$OS_NAME" = "Linux" ]; then
  check_opt "Linux KVM device (/dev/kvm) accessible" test -r /dev/kvm -a -w /dev/kvm
fi

check_opt "Android Emulator binary available" bash -c 'command -v emulator >/dev/null 2>&1 || (test -n "'"$SDK_DIR"'" && test -x "'"$SDK_DIR"'/emulator/emulator")'
check_opt "At least one local AVD configured" bash -c '
  EMU="$(command -v emulator 2>/dev/null || echo "'"$SDK_DIR"'/emulator/emulator")"
  test -x "$EMU" && test -n "$("$EMU" -list-avds 2>/dev/null)"
'
check_opt "GitHub CLI (gh) installed" command -v gh

echo "--------------------------------------------------"
echo "Summary: pass=$PASS optional_warnings=$WARN required_failures=$FAIL"
if [ "$FAIL" -ne 0 ]; then
  echo "Required checks failed. See README.md for local install steps or use the GitHub Actions KVM CI PR fallback."
  exit 1
fi
echo "Tip: Open Android Studio > View > Tool Windows > Device Manager to create or boot an emulator."
