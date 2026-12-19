# NonClient – budowanie lokalne (bez SmartScreen)

Exe zbudowany na tym komputerze nie ma znacznika „pobrano z internetu”, więc Windows SmartScreen go nie blokuje.

## Szybko
1. Zainstaluj .NET SDK 8 (jeśli `dotnet --version` nie działa).
2. Uruchom `ZBUDUJ.bat` → powstanie `NonClient.exe` obok.

## Ręcznie
```
dotnet build launcher\nc.csproj -c Release -o bin
```
Wynik: `bin\NonClient-new.exe` (zmień nazwę na `NonClient.exe`).

## Co jest w środku
- `launcher\` – kod launchera (C# 11, cel .NET Framework 4.5, WinForms). Nowości: okno MODY (`ModsForm.cs`,
  Modrinth), wybór wersji jak w Lunar (`VersionForm.cs`), naprawa parsowania tablic JSON (`Json.ParseAny`),
  HUD wykrywany z wbudowanych jarów (`Installer.HasHud`), wydawca TeodorS432577 (`Properties\AssemblyInfo.cs`).
- `launcher\jars\NonClient.Mod.<wersja>.jar` – mod HUD 2.1.0 osadzany w exe jako zasoby
  (nazwa zasobu = nazwa pliku). Żeby dodać wersję, wrzuć jar o takiej nazwie i zbuduj ponownie.

## Jeśli budujesz starym csc.exe (C# 5) z własnych źródeł
Wystarczy podmienić pliki `NonClient.Mod.*.jar` (zasoby osadzone) na te z `launcher\jars` – sam mod
(HUD, Mody, Optymalizacja, menu) jest w jarach. Okno MODY i wybór wersji wymagają kodu z `launcher\`.
