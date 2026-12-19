param([string]$SigningDirectory = (Join-Path $env:USERPROFILE '.qadb/signing'))
$ErrorActionPreference = 'Stop'
$keystore = Join-Path $SigningDirectory 'qadb-helper-release.p12'
$credentialFile = Join-Path $SigningDirectory 'helper-password.xml'
if ((Test-Path -LiteralPath $keystore) -or (Test-Path -LiteralPath $credentialFile)) {
    throw 'Signing material already exists. Reuse it; never replace a published helper signing key.'
}
New-Item -ItemType Directory -Path $SigningDirectory -Force | Out-Null
$identity = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
& icacls $SigningDirectory /inheritance:r /grant:r "${identity}:(OI)(CI)F" 'SYSTEM:(OI)(CI)F' | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Unable to restrict signing directory permissions.' }
$randomBytes = New-Object byte[] 48
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($randomBytes) } finally { $rng.Dispose() }
$password = [Convert]::ToBase64String($randomBytes)
$credential = [PSCredential]::new('qadb-helper', (ConvertTo-SecureString $password -AsPlainText -Force))
# Export-Clixml encrypts the password with this Windows user's DPAPI key.
$credential | Export-Clixml -LiteralPath $credentialFile
$env:QADB_KEYTOOL_PASSWORD = $password
try {
    $keytool = Join-Path $env:JAVA_HOME 'bin/keytool.exe'
    & $keytool -genkeypair -alias qadb-helper -keyalg RSA -keysize 3072 -validity 10000 -storetype PKCS12 -keystore $keystore -storepass:env QADB_KEYTOOL_PASSWORD -keypass:env QADB_KEYTOOL_PASSWORD -dname 'CN=QADB Android Helper, OU=Release, O=QADB' -noprompt
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed. Inspect the signing directory before retrying.' }
} finally {
    Remove-Item Env:QADB_KEYTOOL_PASSWORD -ErrorAction SilentlyContinue
    $password = $null
}
Write-Output "Created persistent helper signing material in $SigningDirectory. Back up the keystore and password securely before publishing."
