# Notatki techniczne (dla kolejnej sesji Claude)

Gałąź robocza: `claude/bold-fermat-4x6d72`. Mod nazywa się **NonClient** (id `nonclient`, zasoby `assets/nonclient`, config `nonclient.json` z migracją z `pvphud.json`). Pakiety Javy zostały `pl.pvphud` (wewnętrzne).

## Struktura
- `pvphud-mod/` – mod Fabric (Yarn mappings). Kod wspólny: `src/main/java/pl/pvphud/` (moduły, GUI, config).
  Kod zależny od wersji gry: `src/compat/<wariant>/java/pl/pvphud/compat/` (Gfx = rysowanie, BaseScreen = zdarzenia ekranu,
  Compat = klawisze/HUD/kamera, mixin/ = mixiny). Warianty: v1_21_1 (1.21–1.21.1), v1_21_2 (1.21.2–1.21.3),
  v1_21_4 (1.21.4–1.21.5), v1_21_6 (1.21.6–1.21.8), v1_21_9 (1.21.9–1.21.11). Mixin wspólny: `src/main/java/pl/pvphud/compat/mixin/AttackMixin.java`.
- `pvphud-mod/versions/<mc>.properties` – yarn, fabric_version, compat, opcjonalnie `loom` (1.21.11 używa Loom 1.13.6, reszta 1.11.8).
- Moduły Fabric API wbudowane jako jar-in-jar (build.gradle: `apiModules`) – użytkownik nie potrzebuje Fabric API.
- `pvphud-mod/tools/make_icons.py` – generuje białe ikony 64x64 i logo (Pillow) do `assets/pvphud/textures/gui/sprites/icon/`.
- Czcionka Poppins (OFL) w `assets/pvphud/font/` (`smooth.json`, provider ttf + reference do minecraft:default).
- `launcher/` – launcher Swing (Java 8, bez zależności): instaluje Fabric Loader + mod do `.minecraft/pvphud/<mc>`,
  dopisuje profil do `launcher_profiles.json` (i `_microsoft_store`), otwiera oficjalny Minecraft Launcher. Budowanie: `launcher/build.sh`.
- Gotowe pliki: `pvphud-jars/`, `pvphud-2.0.0.zip`, `pvphud-launcher.zip`.

## Budowanie i testy (w kontenerze)
- Maven Central bywa limitowany (429): używaj init-skryptu z lustrem Google:
  `def MIRROR='https://maven-central.storage-download.googleapis.com/maven2/'` (podmiana repo.maven.apache.org w repozytoriach) i
  `./gradlew -I mirror.gradle ...`.
- Jedna wersja: `cd pvphud-mod && ./gradlew build -Pmc=1.21.4`; wszystkie: `./build-all.sh` (wynik w `dist/`).
- Test w grze: Xvfb `:99` 1280x720, `LIBGL_ALWAYS_SOFTWARE=1 ./gradlew runClient -Pmc=<mc> --args="--quickPlaySingleplayer test --username Tester"`,
  sterowanie `xdotool`, zrzuty `import -window root`. Świat testowy tworzy `./gradlew runServer` (eula=true), potem kopia do `run/saves/`.
- Sygnatury metod do mixinów sprawdzaj `javap` na `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/<mc>-...yarn.../*.jar`.

## Zrobione ostatnio
- Obramowanie bloku waypointa, zmiana nazwy na NonClient (logo „N” z gradientem), minimapa z buforem kolumn
  (liczy tylko nowe kolumny, lista prostokątów liczona tylko po zmianie) – mniej lagów.
- Launcher w nowym wyglądzie (karta, lista rozwijana wersji, GRAJ z gradientem) + `NonClient.exe`
  (`launcher/exe/stub.c` kompilowany MinGW, do niego doklejony JAR + `zip -A`). Exe nietestowany na Windowsie.
- Gotowe pliki: `nonclient-jars/`, `nonclient-2.0.0.zip`, `nonclient-launcher.zip`.
- ODMÓWIONO: launcher „non-premium” (gra z samym nickiem bez konta Microsoft) – pozwalałby grać bez kupionej gry.

## Do zrobienia (prośby użytkownika)
1. Własne **menu główne** zamiast ekranu tytułowego (w stylu menu głównego Lunar Client, ale bez ich logo/sklepu/kalendarza):
   rozmyta panorama, logo + „NONCLIENT” na środku, ciemne zaokrąglone przyciski z ikonami: Tryb jednoosobowy, Tryb wieloosobowy,
   rząd Mody (menu NonClient) / Realms, na dole rząd ikon: ustawienia, język, dostępność, wyjście; nick gracza w lewym górnym rogu,
   wyjście w prawym górnym, wersja w lewym dolnym, „Nie jest powiązany z Mojang ani Microsoft” w prawym dolnym.
   Pomysł: mixin na `MinecraftClient.setScreen` podmieniający `TitleScreen` na własny ekran; opcja wyłączenia w ustawieniach ogólnych.
2. Po słowach użytkownika **„wersje start”**: przeniesienie na pozostałe wersje (wybrał „wszystkie”): 1.20.x, potem 26.x
   (gra bez zaciemnienia, nazwy Mojang – praktycznie osobny kod), 1.17–1.19.4, 1.14–1.16.5 (Java 8), 1.8.9 (Legacy Fabric/Forge).
   Tabela yarn/Fabric API dla wszystkich wersji: meta.fabricmc.net/v2/versions/yarn i maven-metadata fabric-api.

## Styl pracy z użytkownikiem
Odpowiadać po polsku, krótko. Użytkownik gra na Windowsie (ma też Lunar Client 1.21.11 i Forge 1.21.11). Wysyłać gotowe pliki (zip),
commitować i wypychać na gałąź po każdym etapie.
