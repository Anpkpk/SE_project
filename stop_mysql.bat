@echo off
setlocal
if defined MYSQL_HOME set "PATH=%MYSQL_HOME%\bin;%PATH%"
if not defined MYSQL_USER set "MYSQL_USER=root"

where mysqladmin >nul 2>&1
if errorlevel 1 (
    echo [ERROR] mysqladmin not found. Please install MySQL or set MYSQL_HOME.
    pause
    exit /b 1
)

set "PASS_ARG="
if defined MYSQL_PASSWORD set "PASS_ARG=-p%MYSQL_PASSWORD%"

echo Stopping MySQL Server...
mysqladmin -u "%MYSQL_USER%" %PASS_ARG% shutdown
if errorlevel 1 (
    echo [ERROR] Failed to stop MySQL Server.
    exit /b 1
)
echo MySQL Server stopped.
endlocal
