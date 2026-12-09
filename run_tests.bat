@echo off
setlocal
set "JAVA_HOME=C:\Users\OS\tools\jdk-17"
set "MAVEN_HOME=C:\Users\OS\tools\maven"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
cd /d "%~dp0"
mvn test
pause
endlocal
