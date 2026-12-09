@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"

where mvn >nul 2>&1
if not errorlevel 1 (
    call mvn test %*
    set "EXIT_CODE=!errorlevel!"
    pause
    exit /b !EXIT_CODE!
)

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Neither Maven nor javac was found in PATH. Please install JDK 17+ or Maven.
    pause
    exit /b 1
)

echo Maven not found, falling back to javac + JUnitCore...
if not exist "target\classes" mkdir "target\classes"
if not exist "target\test-classes" mkdir "target\test-classes"

del /q target\main_sources.txt target\test_sources.txt 2>nul
for /f "delims=" %%f in ('dir /b /s src\*.java ^| findstr /v /i "\\src\\test\\"') do echo %%f>>target\main_sources.txt
for /f "delims=" %%f in ('dir /b /s src\test\*.java') do echo %%f>>target\test_sources.txt

javac -encoding UTF-8 -d target\classes -cp "lib\*" @target\main_sources.txt
if errorlevel 1 goto :fail
javac -encoding UTF-8 -d target\test-classes -cp "target\classes;lib\*" @target\test_sources.txt
if errorlevel 1 goto :fail

set "TEST_CLASSES=%*"
if "!TEST_CLASSES!"=="" (
    set "TEST_CLASSES=test.unit.ModelCalculationTest test.unit.UserDaoTest test.unit.RoomDaoTest test.unit.ClientDaoTest test.unit.BookingDaoTest test.unit.RoomStatDaoTest test.unit.BillDaoTest test.unit.ConnectionPoolTest test.unit.ServiceTest"
)

java -cp "target\test-classes;target\classes;resources;lib\*" org.junit.runner.JUnitCore !TEST_CLASSES!
set "EXIT_CODE=!errorlevel!"
del /q target\main_sources.txt target\test_sources.txt 2>nul
pause
exit /b !EXIT_CODE!

:fail
del /q target\main_sources.txt target\test_sources.txt 2>nul
echo [ERROR] Compilation failed.
pause
exit /b 1
