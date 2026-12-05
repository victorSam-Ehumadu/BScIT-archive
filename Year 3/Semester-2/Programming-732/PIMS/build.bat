@echo off
REM ====================================================================
REM  Builds PIMS into the /bin folder and packages it as pims.jar
REM  Requires: JDK 17 or newer on the PATH, and the MySQL Connector/J
REM  jar saved in the /lib folder as lib\mysql-connector-j.jar
REM ====================================================================

echo Cleaning...
if exist bin rmdir /s /q bin
mkdir bin

echo Compiling...
dir /s /b src\*.java > sources.txt
javac -d bin -cp "lib\mysql-connector-j.jar" @sources.txt
if errorlevel 1 (
    echo.
    echo BUILD FAILED - see the messages above.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo Creating the manifest...
(
echo Main-Class: pims.Main
echo Class-Path: lib/mysql-connector-j.jar
) > manifest.txt

echo Packaging pims.jar...
jar cfm pims.jar manifest.txt -C bin .
del manifest.txt

echo.
echo BUILD SUCCESSFUL. Run the program with run.bat
pause
