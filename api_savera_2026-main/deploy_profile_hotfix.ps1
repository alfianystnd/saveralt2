param(
    [string]$ProjectRoot = (Split-Path -Parent $MyInvocation.MyCommand.Path),
    [string]$ServerRoot = "D:\APPS\savera-api\savera-api",
    [string]$PhpExe = "C:\xampp\php\php.exe"
)

$ErrorActionPreference = "Stop"

function Require-Path {
    param(
        [string]$Path,
        [string]$Label
    )

    if (-not (Test-Path $Path)) {
        throw ("{0} tidak ditemukan: {1}" -f $Label, $Path)
    }
}

function Copy-HotfixFile {
    param(
        [string]$RelativePath
    )

    $source = Join-Path $ProjectRoot $RelativePath
    $target = Join-Path $ServerRoot $RelativePath
    $targetDir = Split-Path -Parent $target

    Require-Path -Path $source -Label "Source file"
    Require-Path -Path $targetDir -Label "Target directory"

    Copy-Item -Path $source -Destination $target -Force
    Write-Host ("Copied: {0}" -f $RelativePath)
}

Require-Path -Path $ProjectRoot -Label "Project root"
Require-Path -Path $ServerRoot -Label "Server root"
Require-Path -Path $PhpExe -Label "PHP executable"
Require-Path -Path (Join-Path $ServerRoot "artisan") -Label "Laravel artisan"

Write-Host "=== Copy hotfix files ==="
Copy-HotfixFile -RelativePath "app\Http\Controllers\AuthController.php"
Copy-HotfixFile -RelativePath "app\Http\Controllers\ApiController.php"

Write-Host ""
Write-Host "=== Clear Laravel caches ==="
Push-Location $ServerRoot
try {
    & $PhpExe artisan optimize:clear
}
finally {
    Pop-Location
}

Write-Host ""
Write-Host "Deploy hotfix selesai. Lanjutkan dengan validate_profile_hotfix.ps1 untuk verifikasi login/profile production."