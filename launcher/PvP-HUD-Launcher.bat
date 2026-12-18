@echo off
rem Uruchamia PvP HUD Launcher. Szuka Javy: najpierw w systemie, potem tej z oficjalnego Minecraft Launchera.
setlocal
set "JAR=%~dp0pvphud-launcher.jar"
where javaw >nul 2>nul && (start "" javaw -jar "%JAR%" & exit /b)
for /d %%R in ("%APPDATA%\.minecraft\runtime\*") do (
  for /r "%%R" %%J in (javaw.exe) do if exist "%%J" (start "" "%%J" -jar "%JAR%" & exit /b)
)
for /d %%R in ("%LOCALAPPDATA%\Packages\Microsoft.4297127D64EC6_8wekyb3d8bbwe\LocalCache\Local\runtime\*") do (
  for /r "%%R" %%J in (javaw.exe) do if exist "%%J" (start "" "%%J" -jar "%JAR%" & exit /b)
)
echo Nie znaleziono Javy.
echo Uruchom raz oficjalny Minecraft Launcher (on pobiera Jave) albo zainstaluj Jave z https://adoptium.net
pause
