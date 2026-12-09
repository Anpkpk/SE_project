@echo off
setlocal
set "JAVA_HOME=C:\Users\OS\tools\jdk-17"
set "MAVEN_HOME=C:\Users\OS\tools\maven"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
cd /d "%~dp0"
if not exist "target\classes\view\user\LoginFrm.class" (
    echo Compiling project...
    call mvn -q compile
)
echo Launching Hotel Management System (LoginFrm)...
"%JAVA_HOME%\bin\java.exe" -cp "target\classes;lib\mysql-connector-j-8.4.0.jar" view.user.LoginFrm
endlocal
