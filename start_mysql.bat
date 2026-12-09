@echo off
setlocal
set "MYSQL_HOME=C:\Users\OS\tools\mysql"
echo Starting MySQL 8.4 Server on port 3306...
start "MySQL 8.4 Server" /MIN "%MYSQL_HOME%\bin\mysqld.exe" --defaults-file="%MYSQL_HOME%\my.ini" --console
echo MySQL Server started in minimized window. Wait 2-3 seconds before running the app or tests.
endlocal
