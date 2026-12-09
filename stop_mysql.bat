@echo off
setlocal
set "MYSQL_HOME=C:\Users\OS\tools\mysql"
echo Stopping MySQL 8.4 Server...
"%MYSQL_HOME%\bin\mysqladmin.exe" -u root shutdown
echo MySQL Server stopped.
endlocal
