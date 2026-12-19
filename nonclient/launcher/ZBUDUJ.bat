@echo off
chcp 65001 >nul
echo Budowanie NonClient.exe na tym komputerze...
where dotnet >nul 2>nul
if errorlevel 1 (
  echo Brak .NET SDK. Zainstaluj ".NET SDK 8" ze strony Microsoft i uruchom ponownie.
  pause
  exit /b 1
)
dotnet build "%~dp0launcher\nc.csproj" -c Release -o "%~dp0bin" || (pause & exit /b 1)
copy /y "%~dp0bin\NonClient-new.exe" "%~dp0NonClient.exe" >nul
echo.
echo Gotowe: %~dp0NonClient.exe
pause
