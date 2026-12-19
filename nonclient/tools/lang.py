#!/usr/bin/env python3
import json
L = "/tmp/claude-0/s/505476917136/scratchpad/nc/res/assets/pvphud/lang/"
pl = json.load(open(L + "pl_pl.json", encoding="utf-8"))
en = json.load(open(L + "en_us.json", encoding="utf-8"))
pl.update({
    "pvphud.modules": "MODY",
    "pvphud.search": "Szukaj modów i opcji…",
    "pvphud.module_count": "Modów: %s",
    "pvphud.preview_disabled": "Mod jest wyłączony",
    "pvphud.no_settings": "Ten mod nie ma ustawień.",
    "pvphud.tab.mods": "MODY",
    "pvphud.help.eye": "Oko – pokaż wyłączone mody",
})
new = {
    # HUD dla wszystkich modow
    "pvphud.setting.show_hud": ("Pokaż na HUD", "Show on HUD"),
    "pvphud.hud.zoom": ("Zoom %s", "Zoom %s"),
    "pvphud.hud.fullbright": ("Jasność %s", "Brightness %s"),
    "pvphud.hud.low_fire": ("Niski ogień %s", "Low fire %s"),
    "pvphud.hud.no_hurt_cam": ("Bez bujania", "No hurt cam"),
    "pvphud.hud.crosshair": ("Celownik: %s", "Crosshair: %s"),
    "pvphud.hud.waypoint": ("%s • %s m", "%s • %s m"),
    "pvphud.hud.optimization": ("Ukryte byty: %s", "Hidden entities: %s"),
    "pvphud.setting.marker_scale": ("Rozmiar znaczników", "Marker size"),
    "pvphud.setting.marker_opacity": ("Krycie znaczników", "Marker opacity"),
    # Optymalizacja gry
    "pvphud.module.optimization": ("Optymalizacja gry", "Game Optimization"),
    "pvphud.module.optimization.desc": ("Więcej FPS: mniej bytów, cząsteczek i FPS w tle",
                                        "More FPS: fewer entities, particles and background FPS"),
    "pvphud.setting.entity_distance": ("Zasięg bytów", "Entity distance"),
    "pvphud.setting.always_players": ("Zawsze pokazuj graczy", "Always show players"),
    "pvphud.setting.particle_amount": ("Ilość cząsteczek", "Particle amount"),
    "pvphud.setting.background_fps": ("FPS w tle (alt+tab)", "Background FPS (alt+tab)"),
    "pvphud.setting.optimize_vanilla": ("Ustawienia gry", "Game settings"),
    "pvphud.optimize.apply": ("Zoptymalizuj", "Optimize"),
    "pvphud.optimize.applied": ("Zastosowano szybsze ustawienia gry", "Faster game settings applied"),
    "pvphud.off": ("Wył.", "Off"),
    "pvphud.blocks": ("%s bl.", "%s bl."),
    # menu glowne
    "pvphud.setting.hide_splash": ("Ukryj żółty napis w menu", "Hide yellow splash text"),
}
for k, (p, e) in new.items():
    pl[k] = p
    en[k] = e
json.dump(pl, open(L + "pl_pl.json", "w", encoding="utf-8"), ensure_ascii=False, indent=2)
json.dump(en, open(L + "en_us.json", "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print(len(pl), len(en))
