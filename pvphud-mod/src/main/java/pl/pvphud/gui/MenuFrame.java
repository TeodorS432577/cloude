package pl.pvphud.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Modules;

/** Wspólna ramka menu: nagłówek z nazwą, zakładkami MODUŁY / USTAWIENIA / WAYPOINTY i przyciskiem zamknięcia. */
public final class MenuFrame {
    public static final int HEADER = 30;
    public static final int MODS = 0, SETTINGS = 1, WAYPOINTS = 2;
    private static final String[] TABS = {"pvphud.tab.mods", "pvphud.tab.settings", "pvphud.tab.waypoints"};

    public final int x, y, w, h;

    public MenuFrame(int screenW, int screenH) {
        w = Math.min(screenW - 16, 520);
        h = Math.min(screenH - 16, 310);
        x = (screenW - w) / 2;
        y = (screenH - h) / 2;
    }

    /** Górna krawędź obszaru pod nagłówkiem. */
    public int bodyY() {
        return y + HEADER;
    }

    private int tabX(int i) {
        int total = 0;
        for (String t : TABS) total += tabW(t) + 6;
        int x0 = x + w / 2 - (total - 6) / 2 + 20;
        for (int k = 0; k < i; k++) x0 += tabW(TABS[k]) + 6;
        return x0;
    }

    private static int tabW(String key) {
        return Math.round(Draw.spacedWidth(I18n.translate(key)) * 0.75f) + 16;
    }

    private int closeX() {
        return x + w - 8 - 16;
    }

    public void draw(Gfx g, int active, int mx, int my) {
        Draw.panel(g, x, y, w, h, 5, Theme.PANEL, Theme.PANEL_BORDER);
        Draw.rect(g, x + 1, y + 1, w - 2, HEADER - 1, 4, Theme.HEADER);
        g.fill(x + 1, y + HEADER - 4, x + w - 1, y + HEADER, Theme.HEADER);
        g.fill(x + 1, y + HEADER, x + w - 1, y + HEADER + 1, Theme.PANEL_BORDER);

        // znak i nazwa
        int lx = x + 10, ly = y + HEADER / 2;
        for (int i = -4; i <= 4; i++) {
            int half = 4 - Math.abs(i);
            g.fill(lx + 4 - half, ly + i, lx + 5 + half, ly + i + 1, Theme.ACCENT);
        }
        g.fill(lx + 4, ly - 2, lx + 5, ly + 3, 0xFFFFFFFF);
        Draw.spaced(g, "PVP HUD", lx + 14, ly - 4, Theme.TEXT, false);

        // zakładki
        for (int i = 0; i < TABS.length; i++) {
            int tx = tabX(i), tw = tabW(TABS[i]);
            int ty = y + 8, th = 14;
            boolean hover = Draw.inside(mx, my, tx, ty, tw, th);
            boolean on = i == active;
            Draw.rect(g, tx, ty, tw, th, 2, on ? Theme.ACCENT : (hover ? 0xFF3A3F4B : 0xFF2A2E37));
            if (!on) Draw.outline(g, tx, ty, tw, th, 0xFF3D424E);
            Draw.spacedCentered(g, I18n.translate(TABS[i]), tx + tw / 2f, ty + 4, 0.75f, on ? Theme.TEXT : 0xFFB8BDC7);
        }

        // zamknij
        boolean hc = Draw.inside(mx, my, closeX(), y + 7, 16, 16);
        Draw.rect(g, closeX(), y + 7, 16, 16, 3, hc ? Theme.OFF : 0xFF2A2E37);
        Draw.centered(g, "×", closeX() + 8, y + 11, Theme.TEXT, false);
    }

    /** Obsługuje klik w nagłówek: zmiana zakładki albo zamknięcie. */
    public boolean click(double mx, double my, int active, Screen current) {
        if (Draw.inside(mx, my, closeX(), y + 7, 16, 16)) {
            BaseScreen.open(null);
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            if (i != active && Draw.inside(mx, my, tabX(i), y + 8, tabW(TABS[i]), 14)) {
                switch (i) {
                    case MODS -> BaseScreen.open(new ModsScreen());
                    case SETTINGS -> BaseScreen.open(new SettingsScreen(Modules.GENERAL, current));
                    case WAYPOINTS -> BaseScreen.open(new WaypointsScreen(current));
                }
                return true;
            }
        }
        return false;
    }

    public static boolean blur() {
        return Modules.GENERAL.menuBlur.on();
    }
}
