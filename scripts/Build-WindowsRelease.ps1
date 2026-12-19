param([string]$SigningDirectory = (Join-Path $env:USERPROFILE '.qadb/signing'))
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$protectedPassword = Join-Path $SigningDirectory 'helper-password.dpapi'
if (Test-Path -LiteralPath $protectedPassword) {
    Add-Type -AssemblyName System.Security
    $bytes = [Security.Cryptography.ProtectedData]::Unprotect(
        [IO.File]::ReadAllBytes($protectedPassword), $null, [Security.Cryptography.DataProtectionScope]::LocalMachine)
    $credential = [PSCredential]::new('qadb-helper', (ConvertTo-SecureString ([Convert]::ToBase64String($bytes)) -AsPlainText -Force))
    [Array]::Clear($bytes, 0, $bytes.Length)
} else {
    $credential = Import-Clixml -LiteralPath (Join-Path $SigningDirectory 'helper-password.xml')
}
$names = @('QADB_HELPER_KEYSTORE', 'QADB_HELPER_STORE_PASSWORD', 'QADB_HELPER_KEY_PASSWORD', 'QADB_HELPER_KEY_ALIAS')
$previous = @{}
foreach ($name in $names) { $previous[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
Push-Location $root
try {
    $env:QADB_HELPER_KEYSTORE = Join-Path $SigningDirectory 'qadb-helper-release.p12'
    $env:QADB_HELPER_STORE_PASSWORD = $credential.GetNetworkCredential().Password
    $env:QADB_HELPER_KEY_PASSWORD = $env:QADB_HELPER_STORE_PASSWORD
    $env:QADB_HELPER_KEY_ALIAS = $credential.UserName
    & ./gradlew.bat --no-daemon :composeApp:desktopTest :composeApp:packageReleaseMsi :composeApp:packageReleaseExe :composeApp:createReleaseDistributable
    if ($LASTEXITCODE -ne 0) { throw 'Release build failed.' }
    $version = [regex]::Match((Get-Content composeApp/build.gradle.kts -Raw), 'val appVersion = "([^"]+)"').Groups[1].Value
    if (-not $version) { throw 'App version missing.' }
    $binaryRoot = Join-Path $root 'composeApp/build/compose/binaries/main-release'
    $appDir = Join-Path $binaryRoot 'app/QADB'
    if (-not (Test-Path (Join-Path $appDir 'QADB.exe'))) { throw 'Release launcher missing.' }
    & python scripts/verify_distribution.py $appDir
    if ($LASTEXITCODE -ne 0) { throw 'Packaged database/resource smoke test failed.' }
    $destination = Join-Path $root "build/releases/$version"
    New-Item -ItemType Directory -Path $destination -Force | Out-Null
    Compress-Archive -Path "$appDir/*" -DestinationPath "$destination/QADB-$version-windows-x64-portable.zip" -Force
    Copy-Item "$binaryRoot/msi/*.msi", "$binaryRoot/exe/*.exe" -Destination $destination -Force
    Get-ChildItem -LiteralPath $destination -File | Where-Object Extension -In '.msi','.exe','.zip' | Sort-Object Name | ForEach-Object {
        '{0}  {1}' -f (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant(), $_.Name
    } | Set-Content -LiteralPath "$destination/SHA256SUMS.txt" -Encoding ascii
    Write-Output "Release artifacts: $destination"
} finally {
    foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process') }
    Pop-Location
}
