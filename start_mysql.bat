@echo off
setlocal
if defined MYSQL_HOME set "PATH=%MYSQL_HOME%\bin;%PATH%"

where mysqld >nul 2>&1
if errorlevel 1 (
    echo [ERROR] mysqld not found. Please install MySQL or set MYSQL_HOME.
    pause
    exit /b 1
)

echo Starting MySQL Server...
if defined MYSQL_HOME if exist "%MYSQL_HOME%\my.ini" (
    start "MySQL Server" /MIN mysqld --defaults-file="%MYSQL_HOME%\my.ini" --console
) else (
    start "MySQL Server" /MIN mysqld --console
)
echo MySQL Server started in minimized window. Wait 2-3 seconds before running the app or tests.
endlocal
