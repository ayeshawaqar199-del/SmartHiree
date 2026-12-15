@echo off
setlocal
cd /d "%~dp0\.."

if not exist "socketprogramminglab\out\socketprogramminglab\Client.class" (
  echo Compile and start the server first with socketprogramminglab\run-server.bat.
  pause
  exit /b 1
)
java -cp socketprogramminglab\out socketprogramminglab.Client
