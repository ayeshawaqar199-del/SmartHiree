@echo off
setlocal
cd /d "%~dp0\.."

where javac >nul 2>nul
if errorlevel 1 (
  echo Java JDK is required. Install a JDK and make sure javac is on PATH.
  pause
  exit /b 1
)

if not exist "socketprogramminglab\out" mkdir "socketprogramminglab\out"
javac -encoding UTF-8 -d socketprogramminglab\out socketprogramminglab\Server.java socketprogramminglab\Client.java
if errorlevel 1 exit /b %errorlevel%
java -cp socketprogramminglab\out socketprogramminglab.Server
