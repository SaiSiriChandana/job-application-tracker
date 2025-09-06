@echo off
echo ========================================
echo    Job Tracker - Notion Style App
echo ========================================
echo.

echo Compiling Java project...
javac -cp "lib\sqlite-jdbc-3.50.3.0.jar" -d out src\*.java

if %errorlevel% neq 0 (
    echo.
    echo ❌ Compilation failed!
    echo Please check for any errors above.
    pause
    exit /b 1
)

echo.
echo ✅ Compilation successful!
echo.
echo Starting server on http://localhost:8000
echo Open web/index.html in your browser to access the app
echo.
echo Press Ctrl+C to stop the server
echo ========================================
echo.

java -cp "out;lib\sqlite-jdbc-3.50.3.0.jar" JobTrackerServer
