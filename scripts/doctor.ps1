$ErrorActionPreference = "Continue"
$Pass = 0
$Warn = 0
$Fail = 0

function Check-Req($Label, [scriptblock]$Test) {
    if (& $Test) {
        Write-Host "[PASS] (required) $Label"
        $script:Pass++
    } else {
        Write-Host "[FAIL] (required) $Label"
        $script:Fail++
    }
}

function Check-Opt($Label, [scriptblock]$Test) {
    if (& $Test) {
        Write-Host "[PASS] (optional) $Label"
        $script:Pass++
    } else {
        Write-Host "[WARN] (optional) $Label not found"
        $script:Warn++
    }
}

Write-Host "TaskFlow Android SDET Sandbox - Workstation Doctor (Windows)"
Write-Host "------------------------------------------------------------"

Check-Req "Java (JDK 17+) installed" {
    $ver = & java -version 2>&1 | Out-String
    $ver -match 'version "(1[7-9]|[2-9][0-9])'
}
Check-Req "Gradle wrapper (gradlew.bat) present" { Test-Path ".\gradlew.bat" }
Check-Req "Android app module present" { Test-Path "app\build.gradle.kts" }

$SdkDir = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { "$env:LOCALAPPDATA\Android\Sdk" }
Check-Req "Android SDK directory exists" { Test-Path $SdkDir }
Check-Req "adb available" { (Get-Command adb -ErrorAction SilentlyContinue) -or (Test-Path "$SdkDir\platform-tools\adb.exe") }
if (-not (Get-Command adb -ErrorAction SilentlyContinue) -and (Test-Path "$SdkDir\platform-tools\adb.exe")) {
    Write-Host "[WARN] (optional) adb found in $SdkDir\platform-tools but missing from PATH; add it to PATH before running adb commands"
    $script:Warn++
}

Check-Opt "Windows Hypervisor Platform (WHPX) feature enabled" {
    $whpx = Get-WindowsOptionalFeature -Online -FeatureName HypervisorPlatform -ErrorAction SilentlyContinue
    [bool]($whpx -and $whpx.State -eq "Enabled")
}
Check-Opt "Android Emulator binary available" { (Get-Command emulator -ErrorAction SilentlyContinue) -or (Test-Path "$SdkDir\emulator\emulator.exe") }
Check-Opt "At least one local AVD configured" {
    $emu = if (Get-Command emulator -ErrorAction SilentlyContinue) { "emulator" } else { "$SdkDir\emulator\emulator.exe" }
    if ((Test-Path $emu) -or (Get-Command $emu -ErrorAction SilentlyContinue)) {
        [bool](& $emu -list-avds 2>$null)
    } else { $false }
}
Check-Opt "GitHub CLI (gh) installed" { [bool](Get-Command gh -ErrorAction SilentlyContinue) }

Write-Host "------------------------------------------------------------"
Write-Host "Summary: pass=$Pass optional_warnings=$Warn required_failures=$Fail"
if ($Fail -ne 0) {
    Write-Host "Required checks failed. See README.md for local install steps or use the GitHub Actions KVM CI PR fallback."
    exit 1
}
Write-Host "Tip: Open Android Studio > View > Tool Windows > Device Manager to create or boot an emulator."
