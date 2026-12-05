#!/bin/bash
# Builds PIMS on macOS or Linux. Put mysql-connector-j.jar inside lib/
set -e
rm -rf bin && mkdir -p bin
find src -name "*.java" > sources.txt
javac -d bin -cp "lib/mysql-connector-j.jar" @sources.txt
rm sources.txt
printf 'Main-Class: pims.Main\nClass-Path: lib/mysql-connector-j.jar\n' > manifest.txt
jar cfm pims.jar manifest.txt -C bin .
rm manifest.txt
echo "Build successful. Run with: java -cp pims.jar:lib/mysql-connector-j.jar pims.Main"
