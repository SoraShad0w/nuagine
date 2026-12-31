@echo off
cd /d "%~dp0"
title Nuagine
where java >nul 2>nul || (echo Java 21 est introuvable. Installe-le depuis https://adoptium.net puis relance. & pause & exit /b 1)
if not exist paper.jar (
  echo Telechargement de Paper...
  powershell -NoProfile -ExecutionPolicy Bypass -File telecharger.ps1 || (pause & exit /b 1)
)
java -Xms2G -Xmx4G -Dfile.encoding=UTF-8 -jar paper.jar nogui
pause
