# usage: powershell -ExecutionPolicy Bypass -File scripts/harness.ps1        unit tests and build
#        powershell -ExecutionPolicy Bypass -File scripts/harness.ps1 ui     plus emulator tests
param([string]$mode = "")
Set-Location (Join-Path $PSScriptRoot "..")
$windows = $env:OS -eq "Windows_NT"
$jbr = "C:\Program Files\Android\Android Studio\jbr"
if ($windows -and -not $env:JAVA_HOME -and (Test-Path $jbr)) { $env:JAVA_HOME = $jbr }

New-Item -ItemType Directory -Force build | Out-Null
New-Item -ItemType File -Force build/harness.started | Out-Null   # when this check began
$log = Join-Path "build" "harness.log"
$tasks = @("testDebugUnitTest", "assembleDebug")
if ($mode -eq "ui") { $tasks += "connectedDebugAndroidTest" }

# keep test names readable: Gradle writes UTF-8, cmd redirects the bytes as they are
$env:GRADLE_OPTS = "$env:GRADLE_OPTS -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8".Trim()
try { [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false) } catch { }
if ($windows) {
    cmd /c ".\gradlew.bat $tasks --console=plain > $log 2>&1"
} else {
    bash -c "./gradlew $tasks --console=plain > $log 2>&1"
}
if ($LASTEXITCODE -eq 0) {
    Move-Item -Force build/harness.started build/harness.pass   # the stop hook looks for files changed after this
    Write-Output "HARNESS PASS ($tasks)"
    exit 0
}
Write-Output "HARNESS FAIL. log: $log"
Select-String -CaseSensitive -Encoding UTF8 -Path $log -Pattern "^e: |FAILED|Error: |Exception: |expected:|went wrong|SDK location|JAVA_HOME|Could not |No connected devices" |
    Select-Object -First 20 | ForEach-Object { $_.Line }
exit 1
