@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 --release 17 -d out src\*.java
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp out WebServer %*
