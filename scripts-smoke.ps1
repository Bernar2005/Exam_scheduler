param(
    [Parameter(Mandatory = $true)]
    [string]$BaseUrl
)
$ErrorActionPreference = 'Stop'
$BaseUrl = $BaseUrl.TrimEnd('/')
$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
function Get-ApiJson([string]$Path) {
    Invoke-RestMethod -Uri "$BaseUrl$Path" -WebSession $session -Method Get -TimeoutSec 60
}
$entry = Get-ApiJson '/'
if (-not $entry.version) { throw 'API entry point did not return a version.' }
Write-Output "PASS API entry point: $($entry.version)"
$csrf = Get-ApiJson '/auth/csrf'
if (-not $csrf.csrfToken) { throw 'CSRF token missing.' }
Write-Output 'PASS CSRF endpoint'
try {
    $null = Get-ApiJson '/auth/me'
    Write-Output 'PASS authenticated profile'
} catch {
    if ([int]$_.Exception.Response.StatusCode -ne 401) { throw }
    Write-Output 'PASS protected endpoint rejects anonymous access'
}
if ($env:SMOKE_EMAIL -and $env:SMOKE_PASSWORD) {
    $body = @{email=$env:SMOKE_EMAIL; password=$env:SMOKE_PASSWORD} | ConvertTo-Json
    $null = Invoke-RestMethod -Uri "$BaseUrl/auth/login" -WebSession $session -Method Post -Headers @{'X-CSRF-Token'=$csrf.csrfToken} -ContentType 'application/json' -Body $body -TimeoutSec 60
    $null = Get-ApiJson '/auth/me'
    $null = Get-ApiJson '/subjects'
    $null = Get-ApiJson '/progress'
    Write-Output 'PASS login, profile, subjects and progress'
} else {
    Write-Output 'SKIP authenticated database checks (set SMOKE_EMAIL and SMOKE_PASSWORD to run)'
}
