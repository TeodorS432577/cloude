# NonClient – mody bez launchera (obejście blokady Windows)

`NonClient.exe` nie ma podpisu cyfrowego, więc **Inteligentna kontrola aplikacji** w Windows 11 go blokuje.
Te same mody, które są wbudowane w exe, leżą tutaj jako zwykłe pliki `.jar`.
Uruchamiasz je w oficjalnym launcherze Minecraft (jest podpisany), więc nic nie trzeba wyłączać.

## Fabric (1.16 – 26.4) – HUD, minimapa, waypointy, zoom, fullbright, celownik
1. Pobierz **Fabric Installer** ze strony fabricmc.net → zainstaluj Fabric Loader (min. 0.16.0) dla swojej wersji gry.
2. Wrzuć `NonClient-2.1.0-fabric-<wersja>.jar` (dokładnie Twoja wersja) do:
   `%appdata%\.minecraft\mods`
3. Odpal w launcherze profil **fabric-loader-…**.

Fabric API **nie jest potrzebne** – potrzebne moduły są już w środku pliku.
Wymagana Java: ta, której używa dana wersja gry (launcher dobiera ją sam).

## Forge (1.7.10, 1.8.9, 1.12.2) – FPS, CPS, keystrokes, zbroja, efekty, koordynaty
1. Zainstaluj **Forge** dla swojej wersji (files.minecraftforge.net).
2. Wrzuć `NonClient-HUD-2.0.0-forge-<wersja>.jar` do `%appdata%\.minecraft\mods`.
3. Odpal profil **forge** w launcherze.

## Jeśli chcesz jednak używać NonClient.exe
Zabezpieczenia Windows → Kontrola aplikacji i przeglądarki → Ustawienia Inteligentnej kontroli aplikacji → **Wyłączone**.
Uwaga: na starszych wersjach Windows 11 włączenie jej z powrotem wymaga reinstalacji systemu.
Docelowo exe trzeba podpisać zaufanym certyfikatem (np. Azure Trusted Signing) – certyfikat samopodpisany nie wystarczy.
