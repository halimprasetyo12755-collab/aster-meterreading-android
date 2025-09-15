@echo off
echo Starting Android API 33 Build Test...

set GRADLE_PATH=C:\Users\Edityo\.gradle\wrapper\dists\gradle-7.6-all\9f832ih6bniajn45pbmqhk2cw\gradle-7.6\bin\gradle.bat

echo Using Gradle: %GRADLE_PATH%

echo.
echo === CLEANING PROJECT ===
"%GRADLE_PATH%" clean

echo.
echo === COMPILING JAVA ===
"%GRADLE_PATH%" compileDebugJavaWithJavac

echo.
echo === BUILDING APK ===
"%GRADLE_PATH%" assembleDebug

echo.
echo Build completed. Check for APK in app\build\outputs\apk\debug\
pause
