@echo off
setlocal
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"

where java >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java not found. Please install JDK 17+ and set JAVA_HOME or add java to PATH.
    pause
    exit /b 1
)

if not exist "target\classes\view\user\LoginFrm.class" (
    echo Compiling project...
    where mvn >nul 2>&1
    if not errorlevel 1 (
        call mvn -q compile
    ) else (
        if not exist "target\classes" mkdir "target\classes"
        for /f "delims=" %%f in ('dir /b /s src\*.java ^| findstr /v /i "\\src\\test\\"') do (
            echo %%f>>target\sources.txt
        )
        javac -encoding UTF-8 -d target\classes -cp "lib\*" @target\sources.txt
        del /q target\sources.txt 2>nul
    )
    if errorlevel 1 (
        echo [ERROR] Compilation failed.
        pause
        exit /b 1
    )
)

echo Launching Hotel Management System (LoginFrm)...
java -cp "target\classes;lib\mysql-connector-j-8.4.0.jar" view.user.LoginFrm
endlocal
