
@echo off
setlocal
cls

net session >nul 2>&1

if %errorlevel% neq 0 (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
    exit /b
)

set "REG_FILE=%~dp0Configure-DevelopmentEnvironment.reg"

if not exist "%REG_FILE%" goto error

reg import "%REG_FILE%"
if errorlevel 1 goto error

set "NODE_HOME=C:\dev\node-v26.15.0-win-x64"
set "JAVA_HOME=C:\dev\jdk-25.0.5.1"
set "MAVEN_HOME=C:\dev\apache-maven-3.10.3"
set "NPM_REPOSITORY=C:\dev\node_repository"
set "MAVEN_REPOSITORY=C:\dev\maven_repository"
set "NPM_CONFIG_USERCONFIG=%NPM_REPOSITORY%\.npmrc"

set "PATH=%NODE_HOME%;%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%NPM_REPOSITORY%\global;%PATH%"

if not exist "%NPM_REPOSITORY%" mkdir "%NPM_REPOSITORY%"
if errorlevel 1 goto error

if not exist "%NPM_REPOSITORY%\cache" mkdir "%NPM_REPOSITORY%\cache"
if errorlevel 1 goto error

if not exist "%NPM_REPOSITORY%\global" mkdir "%NPM_REPOSITORY%\global"
if errorlevel 1 goto error

if not exist "%MAVEN_REPOSITORY%" mkdir "%MAVEN_REPOSITORY%"
if errorlevel 1 goto error

echo -------------------------------------------------------------------------------------------------------------------------
echo JAVA
echo -------------------------------------------------------------------------------------------------------------------------
java -version
if errorlevel 1 goto error
echo.

echo -------------------------------------------------------------------------------------------------------------------------
echo MAVEN
echo -------------------------------------------------------------------------------------------------------------------------
call mvn -Dmaven.repo.local="%MAVEN_REPOSITORY%" -v
if errorlevel 1 goto error
echo.

echo -------------------------------------------------------------------------------------------------------------------------
echo NODE.JS
echo -------------------------------------------------------------------------------------------------------------------------
node -v
if errorlevel 1 goto error
echo.

echo -------------------------------------------------------------------------------------------------------------------------
echo NPM
echo -------------------------------------------------------------------------------------------------------------------------
call npm -v
if errorlevel 1 goto error
echo.

echo -------------------------------------------------------------------------------------------------------------------------
echo NPM CONFIGURATION
echo -------------------------------------------------------------------------------------------------------------------------

call npm config set cache "%NPM_REPOSITORY%\cache"
if errorlevel 1 goto error

call npm config set prefix "%NPM_REPOSITORY%\global"
if errorlevel 1 goto error

echo.
echo NPM CACHE:
call npm config get cache

echo.
echo NPM PREFIX:
call npm config get prefix

echo.
echo NPM USER CONFIG:
call npm config get userconfig

echo.
echo -------------------------------------------------------------------------------------------------------------------------
echo MAVEN REPOSITORY
echo -------------------------------------------------------------------------------------------------------------------------
echo %MAVEN_REPOSITORY%

echo.
echo -------------------------------------------------------------------------------------------------------------------------
echo CONFIGURATION COMPLETED
echo -------------------------------------------------------------------------------------------------------------------------

where java
where javac

pause
exit /b 0

:error
echo.
echo -------------------------------------------------------------------------------------------------------------------------
echo ERROR: CONFIGURATION FAILED.
echo -------------------------------------------------------------------------------------------------------------------------
pause
exit /b 1
