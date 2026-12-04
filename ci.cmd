@echo off
rem Startet ci.ps1 ohne Probleme mit der PowerShell-Ausfuehrungsrichtlinie.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0ci.ps1" %*
exit /b %ERRORLEVEL%
