param(
    [string]$Task = ":app:assembleMainlineRelease",
    [int]$MaxAttempts = 12
)

$ErrorActionPreference = "Stop"

function Get-JavaHome {
    $studioJbr = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path $studioJbr) {
        return $studioJbr
    }
    if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
        return $env:JAVA_HOME
    }
    throw "JAVA_HOME tidak ditemukan dan Android Studio JBR tidak tersedia."
}

function Fix-GradleTransformFolders {
    param(
        [string]$GradleHome
    )

    $transformsPath = Join-Path $GradleHome "caches\8.10.2\transforms"
    if (-not (Test-Path $transformsPath)) {
        return 0
    }

    $rx = "^(?<hash>[0-9a-f]{32})-(?<id>[0-9a-f\-]{36})$"
    $dirs = Get-ChildItem $transformsPath -Directory
    $groups = @{}

    foreach ($dir in $dirs) {
        if ($dir.Name -match $rx) {
            $hash = $Matches["hash"]
            if (-not $groups.ContainsKey($hash)) {
                $groups[$hash] = @()
            }
            $groups[$hash] += $dir
        }
    }

    $fixed = 0
    foreach ($hash in $groups.Keys) {
        $destination = Join-Path $transformsPath $hash
        $candidates = $groups[$hash] | Sort-Object LastWriteTime -Descending
        $promoted = $false

        foreach ($candidate in $candidates) {
            if (-not $promoted -and -not (Test-Path $destination)) {
                try {
                    Move-Item -Path $candidate.FullName -Destination $destination -ErrorAction Stop
                    $fixed++
                    $promoted = $true
                    continue
                } catch {
                    Write-Host ("[fix] gagal move hash {0}: {1}" -f $hash, $_.Exception.Message)
                }
            }

            if (Test-Path $candidate.FullName) {
                try {
                    Remove-Item -Path $candidate.FullName -Recurse -Force -ErrorAction Stop
                    $fixed++
                } catch {
                    Write-Host ("[fix] gagal cleanup temp {0}: {1}" -f $candidate.Name, $_.Exception.Message)
                }
            }
        }
    }

    return $fixed
}

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectRoot

$timestamp = Get-Date -Format "yyyyMMddHHmmss"
$runRoot = "D:\savera_release_run_$timestamp"
$gradleHome = Join-Path $runRoot "gradle-home"
$projectCache = Join-Path $runRoot "project-cache"
$javaTmp = Join-Path $runRoot "javatmp"
New-Item -ItemType Directory -Force -Path $gradleHome, $projectCache, $javaTmp | Out-Null

$javaHome = Get-JavaHome
$env:JAVA_HOME = $javaHome
$env:PATH = "$javaHome\bin;$env:PATH"
$env:GRADLE_USER_HOME = $gradleHome
$env:GRADLE_OPTS = "-Dorg.gradle.vfs.watch=false -Dorg.gradle.unsafe.watch-fs=false -Djava.io.tmpdir=$javaTmp -Dorg.gradle.internal.operations.max-workers=1 -Dorg.gradle.workers.max=1"

Write-Host ("[info] project={0}" -f $projectRoot)
Write-Host ("[info] task={0}" -f $Task)
Write-Host ("[info] run_root={0}" -f $runRoot)
Write-Host ("[info] java_home={0}" -f $javaHome)

$success = $false
for ($attempt = 1; $attempt -le $MaxAttempts; $attempt++) {
    Write-Host ("[build] attempt {0}/{1}" -f $attempt, $MaxAttempts)
    & .\gradlew.bat $Task --no-daemon --no-parallel --max-workers=1 --project-cache-dir $projectCache --no-build-cache
    if ($LASTEXITCODE -eq 0) {
        $success = $true
        break
    }

    $moved = Fix-GradleTransformFolders -GradleHome $gradleHome
    Write-Host ("[fix] moved_transform_dirs={0}" -f $moved)
    Start-Sleep -Seconds 2
}

if (-not $success) {
    throw "Build gagal setelah $MaxAttempts percobaan."
}

$apkCandidates = Get-ChildItem (Join-Path $projectRoot "app\build\outputs\apk") -Recurse -Filter "*.apk" -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending
if ($apkCandidates.Count -gt 0) {
    Write-Host ("[done] apk={0}" -f $apkCandidates[0].FullName)
} else {
    Write-Host "[done] build sukses, tapi file apk tidak ditemukan otomatis."
}
