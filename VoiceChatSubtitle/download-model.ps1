$ErrorActionPreference = 'Stop'
$base = Join-Path $env:APPDATA '.minecraft\config\voicechat_subtitle'
New-Item -ItemType Directory -Force -Path $base | Out-Null
$zip = Join-Path $env:TEMP 'vosk-model-small-cn-0.22.zip'
$url = 'https://alphacephei.com/vosk/models/vosk-model-small-cn-0.22.zip'
Write-Host 'Downloading the Vosk Chinese offline model (about 42 MB)...'
Invoke-WebRequest -Uri $url -OutFile $zip
Expand-Archive -LiteralPath $zip -DestinationPath $base -Force
Remove-Item $zip -Force
Write-Host "Model installed to: $base\vosk-model-small-cn-0.22"
