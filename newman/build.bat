@echo off
setlocal

set IMAGE_NAME=loesterbotelho/gmud-newman

echo.
echo ==========================================
echo   gmud - Newman Build & Push
echo ==========================================
echo.

echo [1/4] Building PRD image...
docker build -t %IMAGE_NAME%:v1.0.0-prd .

if errorlevel 1 goto error

echo.
echo [2/4] Building DEV image...
docker build -t %IMAGE_NAME%:v1.0.0-dev .

if errorlevel 1 goto error

echo.
echo [3/4] Logging in to Docker Hub...
docker login

if errorlevel 1 goto error

echo.
echo [4/4] Pushing images...
docker push %IMAGE_NAME%:v1.0.0-prd

if errorlevel 1 goto error

docker push %IMAGE_NAME%:v1.0.0-dev

if errorlevel 1 goto error

echo.
echo ==========================================
echo   BUILD AND PUSH COMPLETED!
echo ==========================================
echo %IMAGE_NAME%:v1.0.0-prd
echo %IMAGE_NAME%:v1.0.0-dev
echo.

endlocal
pause
exit /b 0

:error
echo.
echo ERROR: Operation failed!
endlocal
pause
exit /b 1