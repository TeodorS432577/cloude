# NonClient – launcher + mod HUD

![Menu główne NonClient](zdjecia/1_menu_glowne.png)

| | |
|---|---|
| ![Lista modów](zdjecia/2_mody.png) | ![Optymalizacja gry](zdjecia/3_optymalizacja.png) |
| Lista modów (MODY) | Mod „Optymalizacja gry” |
| ![HUD w grze](zdjecia/4_hud_w_grze.png) | ![Launcher](zdjecia/5_launcher.png) |
| HUD w grze | Launcher |
| ![Pobieranie modów](zdjecia/6_launcher_mody.png) | ![Wybór wersji](zdjecia/8_launcher_wersje.png) |
| Pobieranie modów z Modrinth | Wybór wersji jak w Lunar |

**Pobierz:** [NonClient.zip](NonClient.zip)


`NonClient.exe` / `NonClient.zip` – launcher zbudowany lokalnie przez użytkownika z HUD dla wszystkich 44 wersji
(Fabric: 1.16–1.21.11 i 26.1–26.4.1; Forge: 1.7.10, 1.8.9, 1.12.2). Źródła portów na nowe wersje nie są w repo.

## Zmiany w wersji 2.1.0
- „Moduły” → „Mody”, czytelniejsze menu (większe napisy, jaśniejszy tekst pomocniczy).
- HUD dla wszystkich modów: Zoom, Fullbright, Niski ogień, Bez bujania, Celownik, Waypointy (najbliższy punkt)
  i Optymalizacja mają wskaźnik w edytorze HUD (opcja „Pokaż na HUD”).
- Nowy mod **Optymalizacja gry**: ukrywa dalekie przedmioty, kule XP, pociski, ramki/obrazy/stojaki
  (moby i gracze zawsze widoczne), ogranicza cząsteczki, obniża FPS przy alt+tab, przycisk „Zoptymalizuj”
  ustawia szybsze opcje grafiki.
- Menu główne: bez żółtego napisu i bez napisów na dole (wersja gry, prawa autorskie), ciemne kosmiczne tło, mniejsze zaokrąglenia przycisków,
  ostre logo i czytelny podtytuł (tekstury 4×).

## Launcher (2.1)
- Przycisk **MODY**: wyszukiwanie modów z Modrinth (kategorie: Popularne, Wydajność, Narzędzia, Wygląd, Rozgrywka, Biblioteki),
  instalacja jednym kliknięciem z wymaganymi zależnościami i weryfikacją SHA1, zakładka „Zainstalowane” z usuwaniem.
  Mody trafiają do `data\mods-user\<wersja>` (launcher już je ładuje przez Fabric).
- **Wybór wersji jak w Lunar**: kliknięcie listy wersji otwiera okno z głównymi wersjami i kafelkami podwersji
  (oznaczenia FABRIC + HUD / FABRIC / VANILLA).
- Naprawiony błąd: instalacja modów nie działała (parser JSON nie obsługiwał tablic z Modrinth).
- „HUD” wykrywany na podstawie jarów wbudowanych w exe (nowe wersje wystarczy dodać do `launcher/jars`).
- Źródło: `launcher/` (dekompilacja + zmiany); build: `dotnet build -c Release` z jarami w `launcher/jars/`.

## Budowanie (dla kolejnych zmian)
- `mod/src` – wspólny kod moda (identyczny dla wszystkich wersji), `mod/compat/<grupa>` – mixiny zależne od wersji,
  `mod/res` – zasoby nadpisujące jar.
- `tools/setup_mc.py` pobiera klienta MC + mappingi, `tools/build.py` buduje 12 jarów
  (oryginalne klasy `compat` i `MinimapModule` są brane z jarów w oryginalnym exe),
  `tools/repack` (Mono.Cecil) podmienia jary w exe. Ścieżki w skryptach wskazują katalog roboczy sesji – do dostosowania.

## SmartScreen
Exe nie ma podpisu cyfrowego (oryginał też nie miał). Po pobraniu z internetu Windows go blokuje:
Właściwości pliku/zipa → zaznacz „Odblokuj” → OK (albo „Więcej informacji” → „Uruchom mimo to”).
