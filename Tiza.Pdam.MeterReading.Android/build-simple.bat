@echo off
echo Building Android APK...
echo Current directory: %CD%

echo Step 1: Checking Gradle wrapper...
if exist gradlew.bat (
    echo Gradle wrapper found
) else (
    echo Gradle wrapper not found!
    exit /b 1
)

echo Step 2: Attempting build...
gradlew.bat assembleDebug --no-daemon --info

echo Build completed. Check app\build\outputs\apk\debug\ for APK file.
pause
