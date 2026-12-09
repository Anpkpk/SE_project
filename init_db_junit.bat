@echo off
setlocal
set "MYSQL_HOME=C:\Users\OS\tools\mysql"
cd /d "%~dp0"
echo Importing schema and JUnit test dataset into MySQL...
"%MYSQL_HOME%\bin\mysql.exe" -u root --default-character-set=utf8mb4 < "sql\hotel_schema.sql"
"%MYSQL_HOME%\bin\mysql.exe" -u root --default-character-set=utf8mb4 < "sql\hotel_data_junit.sql"
echo Done! Database is ready for JUnit tests (run_tests.bat).
pause
endlocal
