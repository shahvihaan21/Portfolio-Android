param(
    [switch]$Serve,
    [switch]$Install
)

$ErrorActionPreference = "Stop"
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$adb = "$sdk\platform-tools\adb.exe"
$apksigner = "$sdk\build-tools\36.0.0\apksigner.bat"

Write-Host "==> Building Vihaan Portfolio (githubDebug)..." -ForegroundColor Cyan
.\gradlew.bat assembleGithubDebug --no-daemon --stacktrace
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$apk = "app\build\outputs\apk\github\debug\app-github-debug.apk"
Write-Host "==> Verifying APK signature..." -ForegroundColor Cyan
& $apksigner verify --verbose $apk
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$dest = "$env:USERPROFILE\Downloads\VihaanPortfolio-debug.apk"
Copy-Item $apk $dest -Force
Write-Host "==> Copied verified APK to: $dest" -ForegroundColor Green

if ($Install) {
    Write-Host "==> Installing on connected ADB device..." -ForegroundColor Cyan
    & $adb install -r $dest
}

if ($Serve) {
    $ip = (Get-NetIPAddress -AddressFamily IPv4 |
        Where-Object { $_.InterfaceAlias -notmatch 'Loopback|vEthernet|Cloudflare' -and $_.IPAddress -notmatch '^169\.254\.' } |
        Select-Object -First 1 -ExpandProperty IPAddress)
    Write-Host "==> Serving Downloads on http://${ip}:8000/VihaanPortfolio-debug.apk (Ctrl+C to stop)" -ForegroundColor Yellow
    python -m http.server 8000 --directory "$env:USERPROFILE\Downloads"
}
