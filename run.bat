@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
  echo Java not found. Install JDK 17 or later.
  pause
  exit /b 1
)
where mvn >nul 2>&1
if not errorlevel 1 (
  call mvn spring-boot:run
  if errorlevel 1 pause
  exit /b
)
if exist "%USERPROFILE%\maven\apache-maven-3.9.9\bin\mvn.cmd" (
  call "%USERPROFILE%\maven\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
  if errorlevel 1 pause
  exit /b
)
echo Maven was not found. Install Maven or use the setup instructions in README.md.
pause
