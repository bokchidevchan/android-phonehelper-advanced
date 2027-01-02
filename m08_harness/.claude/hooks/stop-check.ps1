# Runs when Claude Code is about to stop. exit 2 = keep working, stderr goes back to Claude.
$utf8 = [System.Text.UTF8Encoding]::new($false)
$json = [System.IO.StreamReader]::new([Console]::OpenStandardInput(), $utf8).ReadToEnd()
if ($json -match '"stop_hook_active"\s*:\s*true') { exit 0 }   # already sent back once: let it stop
Set-Location $env:CLAUDE_PROJECT_DIR
# nothing under app/src changed since the last HARNESS PASS: let it stop
$pass = Get-Item build/harness.pass -ErrorAction SilentlyContinue
if ($pass -and (Test-Path app/src)) {
    $changed = @(Get-ChildItem app/src -Recurse | Where-Object { $_.LastWriteTimeUtc -gt $pass.LastWriteTimeUtc })
    if ($changed.Count -eq 0) { exit 0 }
}

try { [Console]::OutputEncoding = $utf8 } catch { }
$ps = (Get-Process -Id $PID).Path
$result = & $ps -NoProfile -ExecutionPolicy Bypass -File scripts/harness.ps1
if ($LASTEXITCODE -ne 0) {
    $message = ($result -join "`n") + "`nHarness failed. Fix the app code, then finish. Do not edit test files.`n"
    $bytes = $utf8.GetBytes($message)
    $stderr = [Console]::OpenStandardError()
    $stderr.Write($bytes, 0, $bytes.Length); $stderr.Flush()
    Write-Output "HARNESS FAIL"   # with empty stdout, "No such file" in the log would let Claude stop
    exit 2
}
exit 0
