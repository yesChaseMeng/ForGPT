
@echo off
setlocal

set "ROOT=%~dp0"

if not defined JAVA_HOME (
    echo [VoiceChatSubtitle] JAVA_HOME is not set.
    echo Please set JAVA_HOME to your JDK 17 directory.
    exit /b 1
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [VoiceChatSubtitle] Invalid JAVA_HOME: %JAVA_HOME%
    exit /b 1
)

echo [VoiceChatSubtitle] Checking Java:
"%JAVA_HOME%\bin\java.exe" -version

powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%tools\bootstrap-gradle.ps1" -ProjectRoot "%ROOT%"
if errorlevel 1 exit /b 1

set "GRADLE_HOME=%USERPROFILE%\.gradle\wrapper\dists\gradle-8.8-bin\voicechat-subtitle"

if not exist "%GRADLE_HOME%\gradle-8.8\bin\gradle.bat" (
    echo [VoiceChatSubtitle] Gradle installation not found.
    exit /b 1
)

call "%GRADLE_HOME%\gradle-8.8\bin\gradle.bat" %*
exit /b %errorlevel%
