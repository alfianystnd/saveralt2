param(
    [string]$BaseUrl = "https://savera_api.ungguldinamika.com/api",
    [string]$Company = "SAVERA",
    [string]$Email = "admin",
    [string]$Password = "admin"
)

$ErrorActionPreference = "Stop"

function Write-Section {
    param([string]$Title)
    Write-Host ""
    Write-Host ("=== {0} ===" -f $Title)
}

function Invoke-ApiRequest {
    param(
        [string]$Method,
        [string]$Url,
        [hashtable]$Headers,
        [object]$Body = $null
    )

    try {
        $response = Invoke-WebRequest -UseBasicParsing -Method $Method -Uri $Url -Headers $Headers -Body $Body -TimeoutSec 30
        return [pscustomobject]@{
            StatusCode = [int]$response.StatusCode
            Body = $response.Content
        }
    }
    catch {
        if ($_.Exception.Response) {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $body = $reader.ReadToEnd()
            return [pscustomobject]@{
                StatusCode = [int]$_.Exception.Response.StatusCode
                Body = $body
            }
        }

        throw
    }
}

$loginUrl = $BaseUrl.TrimEnd('/') + "/login"
$profileUrl = $BaseUrl.TrimEnd('/') + "/profile"

$loginHeaders = @{
    Accept = "application/json"
    "Content-Type" = "application/json"
}
if (-not [string]::IsNullOrWhiteSpace($Company)) {
    $loginHeaders["company"] = $Company
}

$loginBody = @{
    email = $Email
    password = $Password
} | ConvertTo-Json -Compress

Write-Section "LOGIN"
Write-Host ("POST {0}" -f $loginUrl)
Write-Host ("company={0}" -f $Company)

$loginResponse = Invoke-ApiRequest -Method "Post" -Url $loginUrl -Headers $loginHeaders -Body $loginBody
Write-Host ("status={0}" -f $loginResponse.StatusCode)
Write-Host $loginResponse.Body

if ($loginResponse.StatusCode -ne 200) {
    Write-Error "Login gagal, validasi berhenti."
}

$loginJson = $loginResponse.Body | ConvertFrom-Json
$token = $loginJson.token

if ([string]::IsNullOrWhiteSpace($token)) {
    Write-Error "Token tidak ditemukan di response login."
}

$profileHeadersWithCompany = @{
    Accept = "application/json"
    Authorization = "Bearer $token"
}
if (-not [string]::IsNullOrWhiteSpace($Company)) {
    $profileHeadersWithCompany["company"] = $Company
}

$profileHeadersNoCompany = @{
    Accept = "application/json"
    Authorization = "Bearer $token"
}

Write-Section "PROFILE WITH COMPANY"
Write-Host ("GET {0}" -f $profileUrl)
Write-Host ("company={0}" -f $Company)

$profileWithCompany = Invoke-ApiRequest -Method "Get" -Url $profileUrl -Headers $profileHeadersWithCompany
Write-Host ("status={0}" -f $profileWithCompany.StatusCode)
Write-Host $profileWithCompany.Body

Write-Section "PROFILE WITHOUT COMPANY"
Write-Host ("GET {0}" -f $profileUrl)

$profileNoCompany = Invoke-ApiRequest -Method "Get" -Url $profileUrl -Headers $profileHeadersNoCompany
Write-Host ("status={0}" -f $profileNoCompany.StatusCode)
Write-Host $profileNoCompany.Body

Write-Section "SUMMARY"
if ($profileWithCompany.StatusCode -eq 200) {
    Write-Host "Profile dengan header company berhasil. Hotfix backend kemungkinan aktif."
} else {
    Write-Host "Profile dengan header company belum berhasil. Periksa deploy file controller, cache Laravel, dan mapping employee/company di production."
}