
$ErrorActionPreference = 'Stop'

$version = '8.8'
$sha256 = 'a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612'

# 自动获取项目根目录（tools 的上一级目录）
$ProjectRoot = Split-Path -Parent $PSScriptRoot

# 获取 Windows 用户目录
$userProfile = [Environment]::GetFolderPath('UserProfile')

if ([string]::IsNullOrWhiteSpace($ProjectRoot)) {
    throw 'Cannot determine project root directory.'
}

if ([string]::IsNullOrWhiteSpace($userProfile)) {
    throw 'Cannot determine Windows user profile directory.'
}

$base = Join-Path $userProfile '.gradle\wrapper\dists\gradle-8.8-bin\voicechat-subtitle'
$gradleHome = Join-Path $base 'gradle-8.8'
$zip = Join-Path $base 'gradle-8.8-bin.zip'
$localZip = Join-Path $ProjectRoot 'gradle-8.8-bin.zip'

Write-Host "[VoiceChatSubtitle] Project: $ProjectRoot"
Write-Host "[VoiceChatSubtitle] User profile: $userProfile"

if (Test-Path (Join-Path $gradleHome 'bin\gradle.bat')) {
    Write-Host '[VoiceChatSubtitle] Gradle 8.8 is already installed.'
    exit 0
}

New-Item -ItemType Directory -Force -Path $base | Out-Null

if (Test-Path -LiteralPath $localZip) {
    Write-Host '[VoiceChatSubtitle] Using local Gradle ZIP.'
    Copy-Item -LiteralPath $localZip -Destination $zip -Force
}
else {
    Write-Host '[VoiceChatSubtitle] Local ZIP not found. Trying online download.'

    $urls = @(
        'https://mirrors.aliyun.com/gradle/gradle-8.8-bin.zip',
        'https://services.gradle.org/distributions/gradle-8.8-bin.zip'
    )

    $downloaded = $false

    foreach ($url in $urls) {
        try {
            Write-Host "[VoiceChatSubtitle] Downloading: $url"
            Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
            $downloaded = $true
            break
        }
        catch {
            Write-Warning "Download failed: $_"
            Remove-Item $zip -Force -ErrorAction SilentlyContinue
        }
    }

    if (-not $downloaded) {
        throw 'Could not download Gradle 8.8.'
    }
}

$actual = (Get-FileHash -Algorithm SHA256 -LiteralPath $zip).Hash.ToLowerInvariant()

if ($actual -ne $sha256) {
    Remove-Item $zip -Force -ErrorAction SilentlyContinue
    throw "SHA-256 mismatch. Actual: $actual"
}

Write-Host '[VoiceChatSubtitle] SHA-256 verification passed.'

Expand-Archive -LiteralPath $zip -DestinationPath $base -Force
Remove-Item $zip -Force

if (-not (Test-Path (Join-Path $gradleHome 'bin\gradle.bat'))) {
    throw 'Gradle extraction failed.'
}

Write-Host '[VoiceChatSubtitle] Gradle 8.8 is ready.'
