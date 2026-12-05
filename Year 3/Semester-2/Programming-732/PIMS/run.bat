@echo off
REM Runs PIMS. Make sure MySQL is running and database.sql has been imported.
java -cp "pims.jar;lib\mysql-connector-j.jar" pims.Main
if errorlevel 1 pause
