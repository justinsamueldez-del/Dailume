$ErrorActionPreference = 'Stop'
$Version = '8.13'
$CacheRoot = Join-Path $env:USERPROFILE '.gradle\dailume-bootstrap'
$DistDir = Join-Path $CacheRoot "gradle-$Version"
$Archive = Join-Path $CacheRoot "gradle-$Version-bin.zip"
$Url = "https://services.gradle.org/distributions/gradle-$Version-bin.zip"
$ExpectedSha256 = "20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78"

New-Item -ItemType Directory -Force -Path $CacheRoot | Out-Null
if (-not (Test-Path (Join-Path $DistDir 'bin\gradle.bat'))) {
    Write-Host "Downloading Gradle $Version from the official Gradle distribution service..."
    Invoke-WebRequest -Uri $Url -OutFile $Archive
    $ActualSha256 = (Get-FileHash -Path $Archive -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($ActualSha256 -ne $ExpectedSha256) {
        Remove-Item $Archive -Force
        throw 'Gradle archive checksum did not match the official Gradle 8.13 checksum.'
    }
    Expand-Archive -Path $Archive -DestinationPath $CacheRoot -Force
    Remove-Item $Archive -Force
}

$ProjectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
& (Join-Path $DistDir 'bin\gradle.bat') -p $ProjectDir wrapper --gradle-version $Version --distribution-type bin
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host 'Gradle wrapper generated. Next run: .\gradlew.bat :app:assembleDebug'
