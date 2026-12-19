# NonClient – launcher + mod HUD (Fabric 1.21–1.21.11)

`NonClient.exe` – launcher z wbudowanym modem dla 12 wersji (1.21–1.21.11).

## Zmiany w wersji 2.1.0
- „Moduły” → „Mody”, czytelniejsze menu (większe napisy, jaśniejszy tekst pomocniczy).
- HUD dla wszystkich modów: Zoom, Fullbright, Niski ogień, Bez bujania, Celownik, Waypointy (najbliższy punkt)
  i Optymalizacja mają wskaźnik w edytorze HUD (opcja „Pokaż na HUD”).
- Nowy mod **Optymalizacja gry**: ukrywa dalekie przedmioty, kule XP, pociski, ramki/obrazy/stojaki
  (moby i gracze zawsze widoczne), ogranicza cząsteczki, obniża FPS przy alt+tab, przycisk „Zoptymalizuj”
  ustawia szybsze opcje grafiki.
- Menu główne: bez żółtego napisu i bez napisów na dole (wersja gry, prawa autorskie), ciemne kosmiczne tło, mniejsze zaokrąglenia przycisków,
  ostre logo i czytelny podtytuł (tekstury 4×).

## Budowanie (dla kolejnych zmian)
- `mod/src` – wspólny kod moda (identyczny dla wszystkich wersji), `mod/compat/<grupa>` – mixiny zależne od wersji,
  `mod/res` – zasoby nadpisujące jar.
- `tools/setup_mc.py` pobiera klienta MC + mappingi, `tools/build.py` buduje 12 jarów
  (oryginalne klasy `compat` i `MinimapModule` są brane z jarów w oryginalnym exe),
  `tools/repack` (Mono.Cecil) podmienia jary w exe. Ścieżki w skryptach wskazują katalog roboczy sesji – do dostosowania.

## SmartScreen
Exe nie ma podpisu cyfrowego (oryginał też nie miał). Po pobraniu z internetu Windows go blokuje:
Właściwości pliku/zipa → zaznacz „Odblokuj” → OK (albo „Więcej informacji” → „Uruchom mimo to”).
