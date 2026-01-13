@echo off
echo Fixing build errors...
echo.

echo Step 1: Stopping Gradle daemons...
call gradlew --stop
timeout /t 2 /nobreak > nul

echo Step 2: Cleaning build directories...
if exist build rmdir /s /q build
if exist app\build rmdir /s /q app\build
if exist provider\build rmdir /s /q provider\build
if exist shared\build rmdir /s /q shared\build
if exist .gradle rmdir /s /q .gradle

echo Step 3: Cleaning Gradle user cache...
if exist "%USERPROFILE%\.gradle\caches" rmdir /s /q "%USERPROFILE%\.gradle\caches"
if exist "%USERPROFILE%\.gradle\daemon" rmdir /s /q "%USERPROFILE%\.gradle\daemon"

echo Step 4: Cleaning Android build cache...
if exist "%USERPROFILE%\.android\build-cache" rmdir /s /q "%USERPROFILE%\.android\build-cache"

echo Step 5: Rebuilding project...
call gradlew clean build --no-daemon --refresh-dependencies

echo.
echo Done! Check the output above for any remaining errors.
pause
