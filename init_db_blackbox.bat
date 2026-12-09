@echo off
setlocal
cd /d "%~dp0"

if defined MYSQL_HOME set "PATH=%MYSQL_HOME%\bin;%PATH%"
if not defined MYSQL_USER set "MYSQL_USER=root"

where mysql >nul 2>&1
if errorlevel 1 (
    echo [ERROR] mysql client not found. Please install MySQL or set MYSQL_HOME.
    pause
    exit /b 1
)

set "PASS_ARG="
if defined MYSQL_PASSWORD set "PASS_ARG=-p%MYSQL_PASSWORD%"

echo Importing schema and Blackbox test dataset into MySQL...
mysql -u "%MYSQL_USER%" %PASS_ARG% --default-character-set=utf8mb4 < "sql\hotel_schema.sql"
if errorlevel 1 goto :fail
mysql -u "%MYSQL_USER%" %PASS_ARG% --default-character-set=utf8mb4 < "sql\hotel_data_blackbox.sql"
if errorlevel 1 goto :fail

echo Done! Database is ready for Blackbox GUI testing (run_app.bat).
pause
exit /b 0

:fail
echo [ERROR] Failed to import database. Check that MySQL server is running and credentials are valid.
pause
exit /b 1
