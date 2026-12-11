@echo off
setlocal EnableExtensions

chcp 65001 >nul

set "PYTHONUTF8=1"

pushd "%~dp0" || exit /b 1

if exist "%~dp0config.bat" call "%~dp0config.bat"

if not defined POSTMAN_COLLECTION set "POSTMAN_COLLECTION=gmud.postman_collection.json"

if not defined POSTMAN_BASE_URL (
    if defined GITHUB_ACTIONS (
        set "POSTMAN_BASE_URL=http://backend:8080"
    ) else (
        set "POSTMAN_BASE_URL=http://localhost:8080"
    )
)

if not defined LOG_FILE set "LOG_FILE=%~dp0newman_execucao_%RANDOM%.log"

if not "%LOG_FILE:~1,1%"==":" (
    set "LOG_FILE=%~dp0%LOG_FILE%"
)

echo.
echo ============================================================
echo   gmud - Newman Installation and Tests
echo ============================================================
echo.

echo [1/5] Checking Node.js installation...

where node >nul 2>&1

if errorlevel 1 (
    echo [ERROR] Node.js was not found.
    echo Please install Node.js: https://nodejs.org/
    goto :error
)

echo [OK] Node.js detected.
node -v

if errorlevel 1 goto :error

echo.

echo [2/5] Checking npm installation...

where npm >nul 2>&1

if errorlevel 1 (
    echo [ERROR] npm was not found.
    goto :error
)

echo [OK] npm detected.
call npm -v

if errorlevel 1 goto :error

echo.

echo [3/5] Checking Newman installation...

where newman >nul 2>&1

if errorlevel 1 (
    echo Newman not found. Installing globally...

    call npm install -g newman

    if errorlevel 1 (
        echo [ERROR] Newman installation failed.
        goto :error
    )
) else (
    echo [OK] Newman is already installed.
)

echo.

echo [4/5] Validating Newman installation...

call newman --version

if errorlevel 1 (
    echo [ERROR] Newman validation failed.
    goto :error
)

echo [OK] Newman is ready.
echo.

echo [5/5] Executing gmud Postman collection...
echo Target URL: %POSTMAN_BASE_URL%
echo.

if not exist "%~dp0%POSTMAN_COLLECTION%" (
    echo [ERROR] Collection not found:
    echo %~dp0%POSTMAN_COLLECTION%
    goto :error
)

if not defined JWT_SECRET_BASE64 (
    if defined JWT_SECRET (
        for /f "usebackq delims=" %%A in (`powershell -NoProfile -Command "$secret = $env:JWT_SECRET; if ($secret) { $b = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($secret)).TrimEnd('='); [Console]::Write($b.Replace('+','-').Replace('/','_')) }"`) do (
            set "JWT_SECRET_BASE64=%%A"
        )
    )
)

if not defined JWT_SECRET_BASE64 (
    echo [INFO] Searching JWT_SECRET in Docker Compose...

    for /f "usebackq delims=" %%A in (`powershell -NoProfile -Command "$ErrorActionPreference = 'SilentlyContinue'; $project = [IO.Path]::GetFullPath((Join-Path '%~dp0' '..')); $file = Join-Path $project 'docker-compose.yml'; $secret = $null; if (Get-Command docker -ErrorAction SilentlyContinue) { $id = docker compose --project-directory $project -f $file ps -q backend 2>$null | Select-Object -First 1; if ($id) { $items = docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' $id 2>$null; $line = $items | Where-Object { $_ -match '^JWT_SECRET=' } | Select-Object -First 1; if ($line) { $secret = $line.Substring('JWT_SECRET='.Length) } }; if (-not $secret) { $json = docker compose --project-directory $project -f $file config --format json 2>$null; if ($json) { $cfg = $json | ConvertFrom-Json; $secret = $cfg.services.backend.environment.JWT_SECRET } } }; if ($secret) { $b = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$secret)).TrimEnd('='); [Console]::Write($b.Replace('+','-').Replace('/','_')) }"`) do (
        set "JWT_SECRET_BASE64=%%A"
    )
)

if not defined JWT_SECRET_BASE64 (
    echo [ERROR] JWT_SECRET is missing.
    echo Configure JWT_SECRET or JWT_SECRET_BASE64 in config.bat or Docker Compose.
    goto :error
)

echo [OK] JWT secret successfully resolved.
echo.
echo Log file: %LOG_FILE%
echo.

call newman run "%~dp0%POSTMAN_COLLECTION%" ^
    --env-var "baseUrl=%POSTMAN_BASE_URL%" ^
    --env-var "jwtSecretBase64=%JWT_SECRET_BASE64%" ^
    > "%LOG_FILE%" 2>&1

set "NEWMAN_EXIT_CODE=%ERRORLEVEL%"

if not exist "%LOG_FILE%" (
    echo [ERROR] Newman could not create its log file.
    goto :error
)

echo ============================================================
echo   NEWMAN EXECUTION REPORT
echo ============================================================
echo.

powershell -NoProfile -Command "$OutputEncoding = [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false); [Console]::InputEncoding = [System.Text.UTF8Encoding]::new($false); Get-Content -LiteralPath '%LOG_FILE%' -Encoding UTF8"

echo.

if not "%NEWMAN_EXIT_CODE%"=="0" (
    echo ============================================================
    echo   [ERROR] Postman tests failed!
    echo   Exit code: %NEWMAN_EXIT_CODE%
    echo   Log saved: %LOG_FILE%
    echo ============================================================
    goto :error
)

echo.
echo ============================================================
echo   SUCCESS: All Postman tests passed!
echo   Log saved: %LOG_FILE%
echo ============================================================
echo.

popd
endlocal
pause
exit /b 0

:error
echo.
echo ============================================================
echo   ERROR: Installation or test execution failed!
echo ============================================================
echo.

popd
endlocal
pause
exit /b 1