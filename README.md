# 🌊 Powódź – datapack do Minecraft 1.21+

Woda stopniowo podnosi się w całym świecie (wokół wszystkich graczy w Overworldzie), towarzyszy jej burza.

## Instalacja
1. Pobierz `powodz.zip` (albo skopiuj folder `powodz`).
2. Wrzuć do `.minecraft/saves/<twój_świat>/datapacks/`.
3. W grze wpisz `/reload` (potrzebne cheaty / uprawnienia OP).

## Komendy
| Komenda | Działanie |
|---|---|
| `/function powodz:start` | start powodzi od poziomu Twoich stóp |
| `/function powodz:auto` | **tryb pogodowy** – włącz/wyłącz (patrz niżej) |
| `/function powodz:stop` | zatrzymanie podnoszenia wody |
| `/function powodz:wznow` | wznowienie od obecnego poziomu |
| `/function powodz:szybciej` / `wolniej` | 2× szybciej / wolniej |
| `/function powodz:osusz` | usuwa wodę powodziową wokół Ciebie |
| `/function powodz:reset` | ustawienia domyślne |
| `/function powodz:pomoc` | lista komend w grze |

## 🌧 Tryb pogodowy (`/function powodz:auto`)
Powódź zależy od pogody (poziom bazowy = Twoje Y w chwili włączenia):
- **deszcz** – woda rośnie o 1 blok co `#predkosc` ticków,
- **burza** – woda rośnie 2× szybciej,
- **brak opadów** – woda powoli opada, aż wróci do poziomu bazowego.

Pogodę można wymusić: `/weather rain`, `/weather thunder`, `/weather clear`.
Woda opada tylko w promieniu `#promien` od graczy – w dalszych, niewczytanych miejscach może zostać.

## Ustawienia
`/scoreboard players set <nazwa> powodz <wartość>`

| Nazwa | Domyślnie | Opis |
|---|---|---|
| `#predkosc` | 200 | co ile ticków woda rośnie o 1 blok (20 = 1 s) |
| `#max` | 200 | maksymalny poziom wody (Y) |
| `#promien` | 32 | promień zalewania wokół gracza (max 48) |
| `#poziom` | – | obecny poziom wody (można zmienić ręcznie) |

## Jak to działa
Co `#predkosc` ticków poziom rośnie o 1, a co 2 sekundy datapack wypełnia wodą powietrze, trawę, kwiaty itp.
w kwadracie wokół każdego gracza (3 najwyższe warstwy powodzi). Dzięki temu woda pojawia się też tam,
gdzie gracz dopiero dojdzie. Bloki stałe nie są niszczone.

---

# 🌧 Mod „Powódź” (Fabric, Minecraft 1.21.1) – prawdziwa fizyka wody

Plik: `powodz-mod-1.1.0-mc1.21.1.jar` (kod w `powodz-mod/`).

## Instalacja
1. Zainstaluj [Fabric Loader](https://fabricmc.net/use/) dla **1.21.1**.
2. Do `.minecraft/mods/` wrzuć `powodz-mod-1.1.0-mc1.21.1.jar` oraz **Fabric API** (dla 1.21.1).

## Co robi
- **Woda jest skończona** – ma 8 warstw (po 1/8 bloku = „piksele”). Nie tworzy się z niczego; spływa w dół i wyrównuje się na boki.
- **Deszcz** dolewa po 1/8 bloku w losowych miejscach wokół graczy (w każdym biomie, gdzie pada), **burza 3× więcej**.
- **Słońce** – cienkie warstwy powoli parują (morza i jeziora zostają).
- **Kanały** – woda sama szuka spadku do 6 bloków i spływa do rowów.
- **Odpływ** (nowy blok) – połyka wodę, która na niego spłynie. Postaw go na dnie kanału.
  Crafting: kraty żelazne w rogach + lej na środku → 2 odpływy.

- **Błotnista rzeka** – podczas burzy woda w biomach rzek robi się brązowa (mod musi być też u gracza).
- **Erozja (tylko przy rzekach)** – podczas burzy woda wypłukuje brzegi (ziemia, piasek, żwir) i porywa
  kawałki domów (deski, drewno, szkło, drzwi, płoty, wełna, pochodnie…). Bloki wypadają jako przedmioty
  i płyną z nurtem rzeki. Kamień, cegły i beton są odporne. Lista bloków: tag `powodz:wymywalne`.

![Błotnista rzeka](zrzut-blotnista-rzeka.png)

## Komendy (`/powodz`, wymaga OP)
| Komenda | Działanie |
|---|---|
| `/powodz` lub `/powodz pomoc` | lista komend |
| `/powodz status` | obecne ustawienia i pogoda |
| `/powodz burza [sekundy]` | wielka burza: woda rośnie 3×, rzeka brązowa, erozja |
| `/powodz deszcz [sekundy]` | zwykły deszcz |
| `/powodz slonce` | koniec opadów – woda paruje |
| `/powodz sila <krople>` | siła deszczu (domyślnie 8) |
| `/powodz erozja <siła>` / `wylacz` | siła porywania bloków przy rzece (domyślnie 10) |
| `/powodz bloto burza\|zawsze\|nigdy` | kiedy rzeka jest brązowa |
| `/powodz parowanie <ile>` | parowanie przy słońcu (domyślnie 2) |
| `/powodz promien <bloki>` | zasięg deszczu i erozji wokół gracza |
| `/powodz fizyka wlacz\|wylacz` | skończona fizyka wody |
| `/powodz osusz [promień]` | usuwa całą wodę powyżej poziomu morza wokół Ciebie |

## Gamerule
| Gamerule | Domyślnie | Opis |
|---|---|---|
| `powodzFizyka` | true | włącza całą fizykę (false = zwykła woda) |
| `powodzDeszcz` | 8 | krople na tick wokół gracza podczas deszczu (burza = 3×) |
| `powodzParowanie` | 2 | ile miejsc na tick paruje przy ładnej pogodzie (0 = wyłączone) |
| `powodzPromien` | 64 | promień deszczu wokół gracza |
| `powodzErozja` | 10 | siła erozji przy rzekach podczas burzy (0 = wyłączona) |
| `powodzBloto` | 0 | brązowa rzeka: 0 = przy burzy, 1 = zawsze, 2 = nigdy |

⚠ Uwaga: z włączoną fizyką woda z wiadra rozlewa się w cienką kałużę (nie ma nieskończonych źródeł).

---

# ⚔ Mod „NonClient” 2.0 (Fabric, Minecraft 1.21–1.21.11) – klient PvP

Działa **tylko u gracza**, nie trzeba go instalować na serwerze. Wszystkie wersje w jednym archiwum: `nonclient-2.0.0.zip`. Gotowe pliki są też w folderze `nonclient-jars/`,
po jednym na każdą wersję gry (np. `nonclient-2.0.0+mc1.21.4.jar`). Kod jest w `pvphud-mod/`.

## Instalacja
1. Zainstaluj [Fabric Loader](https://fabricmc.net/use/) dla swojej wersji gry (1.21–1.21.11).
2. Do `.minecraft/mods/` wrzuć plik z `nonclient-jars/` **dla tej samej wersji** i **Fabric API** dla tej wersji.

## Sterowanie
| Klawisz | Działanie |
|---|---|
| **Prawy Shift** | edytor HUD (drugi raz zamyka): przeciągasz elementy myszką, kółko zmienia rozmiar, PPM otwiera ustawienia; na środku **MODUŁY** (menu), obok waypointy i ustawienia; w rogu **?** (lista klawiszy) i **oko** (pokazuje wyłączone moduły – klik włącza) |
| **C** (przytrzymaj) | zoom (kółkiem zmieniasz przybliżenie) |
| **G** | fullbright wł./wył. |
| **B** | dodaj waypoint w miejscu gracza |
| **N** | lista waypointów |

Klawisze zmienisz w *Opcje → Sterowanie → NonClient*.

## Menu
- Zakładki **MODUŁY / USTAWIENIA / WAYPOINTY**.
- **Profile** po lewej (Domyślny, PvP, Survival, Minimalny + własne): każdy ma swój zestaw modułów, opcji i układ HUD.
  Ołówek zmienia nazwę, krzyżyk usuwa, „+ Nowy profil” kopiuje obecny.
- Filtry **WSZYSTKIE / HUD / PVP / GRAFIKA** i **wyszukiwarka** (szuka też po nazwach opcji, bez polskich znaków też działa).
- Karta modułu: własna biała ikona, pasek **OPCJE** otwiera ustawienia z podglądem na żywo, pasek **WŁĄCZONY/WYŁĄCZONY** przełącza.
  Ikony rysuje skrypt `pvphud-mod/tools/make_icons.py`.
- **USTAWIENIA**: gładka czcionka, kolor akcentu menu, rozmycie tła, rozstrzelone napisy.

## Moduły
| Kategoria | Moduły |
|---|---|
| HUD | FPS, Ping (kolor wg jakości), Koordynaty (kierunek, biom), **Minimapa** (kwadrat/koło, gracze, moby, waypointy), **Waypointy**, Zbroja, Efekty mikstur (ukrywa ikony gry), Zegar, Prędkość, Serwer |
| PvP | CPS, Klawisze, Toggle Sprint, Combo, Zasięg, Licznik przedmiotów (złote jabłka, perły, strzały, totemy) |
| Grafika | Zoom, Celownik (kształt, rozmiar, przerwa, kolor, obrys), Fullbright, Niski ogień, Bez bujania przy obrażeniach |

Każdy moduł HUD ma też: rozmiar, kolor tekstu, tęczę (chroma), cień, tło i jego krycie, zaokrąglone rogi.
Elementy przyczepiają się do najbliższej krawędzi ekranu i same wyrównują tekst do niej, więc trzymają układ przy każdej rozdzielczości.

**Waypointy** zapisują się osobno dla każdego świata i serwera (`config/nonclient-waypoints.json`); po śmierci dodaje się punkt „Śmierć”.
Ustawienia i profile: `config/nonclient.json`.

![HUD](zrzut-pvphud.png)
![Menu](zrzut-pvphud-menu.png)
![Minimapa](zrzut-pvphud-minimapa.png)
![Edytor](zrzut-pvphud-edytor.png)

## Budowanie ze źródeł
```bash
cd pvphud-mod
./build-all.sh            # wszystkie wersje -> dist/
./build-all.sh 1.21.4     # tylko jedna wersja
./gradlew runClient -Pmc=1.21.4   # gra z modem
```
Kod zależny od wersji gry (rysowanie, ekrany, mixiny) jest w `src/compat/<wariant>/`, a ustawienia wersji w `versions/<wersja>.properties`.

Czcionka Poppins: SIL Open Font License 1.1 (`assets/nonclient/font/ofl-poppins.txt`).

---

# 🚀 NonClient Launcher

Plik: `nonclient-launcher.zip` (kod w `launcher/`). Windows: rozpakuj i kliknij dwa razy `NonClient.exe`
(szuka Javy w systemie albo tej, którą pobrał oficjalny Minecraft Launcher). macOS/Linux: `java -jar nonclient-launcher.jar`.

- Wybierasz wersję gry i klikasz **GRAJ**: launcher instaluje Fabric Loader i NonClient do osobnego folderu
  (`.minecraft/nonclient/<wersja>`), dodaje profil **„NonClient <wersja>”** do oficjalnego Minecraft Launchera i go otwiera.
- Logowanie kontem Microsoft odbywa się w oficjalnym launcherze (Mojang nie pozwala innym programom logować się bez swojej zgody).
- Zakładka **Mody**: lista modów tej wersji, dodawanie i usuwanie plików, otwieranie folderu.
- Zakładka **Ustawienia**: folder Minecrafta, pamięć RAM dla gry, automatyczne otwieranie launchera, opcjonalnie pełne Fabric API.
- Tryb tekstowy: `java -jar nonclient-launcher.jar --install 1.21.4 [--dir <.minecraft>] [--ram 4] [--fabric-api] [--no-launch]`.

Budowanie: `pvphud-mod/build-all.sh`, potem `launcher/build.sh` (Java 8+, bez zależności).

![Launcher](zrzut-launcher.png)
