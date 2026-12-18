package pl.pvphud.gui;

import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.Config;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;
import pl.pvphud.setting.Setting;

import java.util.ArrayList;
import java.util.List;

/** Menu modułów: profile po lewej, filtry kategorii i wyszukiwarka, karty z paskami OPCJE i WŁĄCZONY/WYŁĄCZONY. */
public class ModsScreen extends BaseScreen {
    private static final int GAP = 6;
    private static final int CARD_MIN_W = 88;
    private static final int CARD_H = 80;
    private static final int ROW = 16;

    private static Category lastTab;

    private final SearchField search = new SearchField(this::refresh);
    private Category tab = lastTab;
    private List<Module> shown = new ArrayList<>();
    private double scroll, targetScroll;

    private MenuFrame frame;
    private int sideX, sideY, sideW, sideH;
    private int cx, cy, cw, ch, cols, cardW, chipsY;

    private String renaming;
    private TextField renameField;
    private Module hovered;
    private long hoverStart;

    public ModsScreen() {
        super(Text.translatable("pvphud.menu.title"));
    }

    @Override
    protected boolean blurBackground() {
        return MenuFrame.blur();
    }

    @Override
    protected void init() {
        frame = new MenuFrame(width, height);
        sideX = frame.x + 8;
        sideY = frame.bodyY() + 8;
        sideW = Math.max(96, Math.min(124, frame.w / 4));
        sideH = frame.h - MenuFrame.HEADER - 16;
        int contentX = sideX + sideW + 8;
        cw = frame.x + frame.w - 8 - contentX;
        cx = contentX;
        chipsY = sideY;
        cy = chipsY + 14 + 6;
        ch = frame.y + frame.h - 8 - cy;
        cols = Math.max(2, (cw - 6 + GAP) / (CARD_MIN_W + GAP));
        cardW = (cw - 6 - GAP * (cols - 1)) / cols;
        search.h = 14;
        search.w = Math.max(70, Math.min(130, cw - chipsWidth() - 8));
        search.x = cx + cw - search.w;
        search.y = chipsY;
        refresh();
    }

    private void refresh() {
        String q = search.query();
        shown = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if ((tab == null || m.category == tab) && m.matches(q)) shown.add(m);
        }
        targetScroll = Math.min(targetScroll, maxScroll());
        if (!q.isEmpty()) targetScroll = 0;
    }

    private int contentHeight() {
        int rows = (shown.size() + cols - 1) / cols;
        return rows * (CARD_H + GAP) - GAP;
    }

    private double maxScroll() {
        return Math.max(0, contentHeight() - ch);
    }

    // ---------- filtry kategorii ----------

    private static final Category[] CHIP_CATS = {null, Category.HUD, Category.PVP, Category.VISUAL};

    private static String chipLabel(Category c) {
        return I18n.translate(c == null ? "pvphud.category.all" : "pvphud.category." + c.name().toLowerCase()).toUpperCase();
    }

    private static int chipColor(Category c) {
        if (c == null) return Theme.ACCENT;
        return switch (c) {
            case HUD -> Theme.CHIP_HUD;
            case PVP -> Theme.CHIP_PVP;
            case VISUAL -> Theme.CHIP_VISUAL;
        };
    }

    private static int chipW(Category c) {
        return Math.round(Draw.spacedWidth(chipLabel(c)) * 0.75f) + 14;
    }

    private int chipsWidth() {
        int w = 0;
        for (Category c : CHIP_CATS) w += chipW(c) + 4;
        return w;
    }

    // ---------- rysowanie ----------

    @Override
    protected void draw(Gfx g, int mx, int my, float delta) {
        Draw.frame();
        scroll += (targetScroll - scroll) * 0.4;
        if (Math.abs(scroll - targetScroll) < 0.5) scroll = targetScroll;

        frame.draw(g, MenuFrame.MODS, mx, my);
        drawSidebar(g, mx, my);

        // filtry
        int x = cx;
        for (Category c : CHIP_CATS) {
            int w = chipW(c);
            boolean on = c == tab;
            boolean hover = Draw.inside(mx, my, x, chipsY, w, 14);
            int color = chipColor(c);
            Draw.rect(g, x, chipsY, w, 14, 2, on ? color : Draw.lerp(0xFF23262E, color, hover ? 0.45f : 0.28f));
            Draw.spacedCentered(g, chipLabel(c), x + w / 2f, chipsY + 4, 0.75f, on ? Theme.TEXT : 0xFFD0D4DC);
            x += w + 4;
        }
        search.render(g, mx, my);

        // karty
        Module hover = null;
        g.scissor(cx, cy, cx + cw, cy + ch);
        if (shown.isEmpty()) {
            Draw.centered(g, Gfx.trim(I18n.translate("pvphud.no_results", search.text()), cw - 20), cx + cw / 2, cy + ch / 2 - 4, Theme.TEXT_DIM, false);
        }
        for (int i = 0; i < shown.size(); i++) {
            Module m = shown.get(i);
            int kx = cx + (i % cols) * (cardW + GAP);
            int ky = cy + (i / cols) * (CARD_H + GAP) - (int) Math.round(scroll);
            if (ky + CARD_H < cy || ky > cy + ch) continue;
            boolean h = Draw.inside(mx, my, kx, ky, cardW, CARD_H) && Draw.inside(mx, my, cx, cy, cw, ch);
            if (h) hover = m;
            drawCard(g, m, kx, ky, h, mx, my);
        }
        g.noScissor();

        if (maxScroll() > 0) {
            int barH = Math.max(20, ch * ch / contentHeight());
            int barY = cy + (int) Math.round((ch - barH) * (scroll / maxScroll()));
            Draw.rect(g, cx + cw - 3, cy, 3, ch, 1, 0x30FFFFFF);
            Draw.rect(g, cx + cw - 3, barY, 3, barH, 1, Theme.ACCENT);
        }

        // podpowiedź z opisem modułu po chwili najechania
        if (hover != hovered) {
            hovered = hover;
            hoverStart = Util.getMeasuringTimeMs();
        }
        if (hovered != null && Util.getMeasuringTimeMs() - hoverStart > 450) {
            String desc = hovered.description().getString();
            int tw = Gfx.textWidth(desc) + 10;
            int tx = Math.min(mx + 10, width - tw - 4), ty = my + 12;
            Draw.panel(g, tx, ty, tw, 14, 3, 0xF0101216, Theme.ACCENT);
            g.text(desc, tx + 5, ty + 3, Theme.TEXT, false);
        }
    }

    private void drawSidebar(Gfx g, int mx, int my) {
        Draw.rect(g, sideX, sideY, sideW, sideH, 3, 0x40000000);
        List<String> names = Config.profileNames();
        String active = Config.activeProfile();
        int y = sideY + 4;
        for (String name : names) {
            boolean on = name.equals(active);
            boolean hover = Draw.inside(mx, my, sideX + 4, y, sideW - 8, ROW);
            Draw.rect(g, sideX + 4, y, sideW - 8, ROW, 2, on ? 0xFF2C3446 : (hover ? 0xFF262A33 : 0xFF1C1F26));
            if (on) g.fill(sideX + 4, y + 2, sideX + 6, y + ROW - 2, Theme.ACCENT);
            if (name.equals(renaming)) {
                renameField.x = sideX + 8;
                renameField.y = y + 2;
                renameField.w = sideW - 16;
                renameField.h = ROW - 4;
                renameField.render(g);
            } else {
                g.push();
                g.translate(sideX + 10, y + 5);
                g.scale(0.75f);
                Draw.spaced(g, Gfx.trim(name, (int) ((sideW - 44) / 0.75f / 1.3f)), 0, 0, on ? Theme.TEXT : 0xFFB8BDC7, false);
                g.pop();
                if (hover) {
                    // ołówek (zmiana nazwy) i krzyżyk (usuń)
                    int px = sideX + sideW - 8 - 22;
                    pencil(g, px, y + 4, Draw.inside(mx, my, px - 1, y, 10, ROW) ? Theme.TEXT : Theme.TEXT_DIM);
                    if (names.size() > 1) {
                        boolean hd = Draw.inside(mx, my, px + 10, y, 10, ROW);
                        g.text("×", px + 12, y + 4, hd ? Theme.OFF : Theme.TEXT_DIM, false);
                    }
                }
            }
            y += ROW + 2;
            if (y > sideY + sideH - 50) break;
        }

        int by = sideY + sideH - 4 - 16;
        boolean he = Draw.inside(mx, my, sideX + 4, by, sideW - 8, 16);
        Draw.rect(g, sideX + 4, by, sideW - 8, 16, 2, he ? Theme.ACCENT_HOVER : Theme.ACCENT);
        Draw.spacedCentered(g, I18n.translate("pvphud.edit_hud").toUpperCase(), sideX + sideW / 2f, by + 5, 0.75f, Theme.TEXT);
        int ny = by - 4 - 14;
        boolean hn = Draw.inside(mx, my, sideX + 4, ny, sideW - 8, 14);
        Draw.rect(g, sideX + 4, ny, sideW - 8, 14, 2, hn ? 0xFF323847 : 0xFF23262E);
        Draw.outline(g, sideX + 4, ny, sideW - 8, 14, 0xFF3D424E);
        Draw.spacedCentered(g, I18n.translate("pvphud.profile.new").toUpperCase(), sideX + sideW / 2f, ny + 4, 0.65f, 0xFFB8BDC7);
    }

    private static void pencil(Gfx g, int x, int y, int color) {
        for (int i = 0; i < 6; i++) g.fill(x + 5 - i, y + i, x + 7 - i, y + i + 1, color);
        g.fill(x, y + 6, x + 2, y + 8, color);
    }

    private void drawCard(Gfx g, Module m, int x, int y, boolean hover, int mx, int my) {
        boolean on = m.isEnabled();
        Draw.rect(g, x, y, cardW, CARD_H, 3, hover ? 0xD02A2E37 : 0xB01E2128);

        g.icon(m.id, x + cardW / 2 - 13, y + 7, 26, on ? 0xFFFFFFFF : 0xFF8A909C);

        String name = Gfx.trim(m.name().getString(), cardW - 8);
        Draw.centered(g, name, x + cardW / 2, y + 38, on ? Theme.TEXT : 0xFF8A909C, false);

        Setting<?> match = m.matchingSetting(search.query());
        if (match != null) {
            g.push();
            String s = Gfx.trim("› " + match.name().getString(), (int) ((cardW - 8) / 0.7f));
            g.translate(x + cardW / 2f, y + 48);
            g.scale(0.7f);
            g.text(s, -Gfx.textWidth(s) / 2, 0, Theme.ACCENT, false);
            g.pop();
        }

        // pasek OPCJE z zębatką
        int oy = y + CARD_H - 28;
        boolean hasOptions = !m.settings().isEmpty();
        boolean ho = hover && hasOptions && Draw.inside(mx, my, x, oy, cardW, 13);
        g.fill(x, oy, x + cardW, oy + 13, ho ? 0xFF353A46 : 0xFF2A2E37);
        g.fill(x + cardW - 14, oy, x + cardW - 13, oy + 13, 0xFF1A1C22);
        Draw.spacedCentered(g, I18n.translate("pvphud.options").toUpperCase(), x + (cardW - 14) / 2f, oy + 4, 0.7f,
                hasOptions ? 0xFFD0D4DC : 0xFF5F6571);
        if (hasOptions) Draw.gear(g, x + cardW - 11, oy + 3, ho ? Theme.TEXT : 0xFFB8BDC7);

        // pasek stanu
        int sy = y + CARD_H - 14;
        float t = Draw.anim(m, on);
        boolean hs = hover && Draw.inside(mx, my, x, sy, cardW, 14);
        int color = Draw.lerp(0xFFB5263F, 0xFF2BB673, t);
        if (hs) color = Draw.lerp(color, 0xFFFFFFFF, 0.15f);
        Draw.rect(g, x, sy, cardW, 14, 2, color);
        g.fill(x, sy, x + cardW, sy + 2, color);
        Draw.spacedCentered(g, I18n.translate(on ? "pvphud.enabled" : "pvphud.disabled"), x + cardW / 2f, sy + 4, 0.7f, Theme.TEXT);
    }

    // ---------- zdarzenia ----------

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (renaming != null && !Draw.inside(mx, my, renameField.x, renameField.y, renameField.w, renameField.h)) finishRename();
        if (frame.click(mx, my, MenuFrame.MODS, this)) return true;
        if (search.click(mx, my)) return true;
        if (clickSidebar(mx, my)) return true;

        int x = cx;
        for (Category c : CHIP_CATS) {
            int w = chipW(c);
            if (Draw.inside(mx, my, x, chipsY, w, 14)) {
                tab = c;
                lastTab = c;
                targetScroll = 0;
                refresh();
                return true;
            }
            x += w + 4;
        }

        if (Draw.inside(mx, my, cx, cy, cw, ch)) {
            for (int i = 0; i < shown.size(); i++) {
                Module m = shown.get(i);
                int kx = cx + (i % cols) * (cardW + GAP);
                int ky = cy + (i / cols) * (CARD_H + GAP) - (int) Math.round(scroll);
                if (!Draw.inside(mx, my, kx, ky, cardW, CARD_H)) continue;
                boolean onStatus = my >= ky + CARD_H - 14;
                boolean onOptions = !onStatus && my >= ky + CARD_H - 28;
                if (onStatus) {
                    m.toggle();
                } else if ((onOptions || button == 1) && !m.settings().isEmpty()) {
                    open(new SettingsScreen(m, this));
                } else if (m.settings().isEmpty() || !onOptions) {
                    m.toggle();
                }
                return true;
            }
        }
        return false;
    }

    private boolean clickSidebar(double mx, double my) {
        if (!Draw.inside(mx, my, sideX, sideY, sideW, sideH)) return false;
        int by = sideY + sideH - 4 - 16;
        if (Draw.inside(mx, my, sideX + 4, by, sideW - 8, 16)) {
            open(new EditorScreen(this));
            return true;
        }
        if (Draw.inside(mx, my, sideX + 4, by - 18, sideW - 8, 14)) {
            String name = Config.createProfile(I18n.translate("pvphud.profile.default_name"));
            startRename(name);
            return true;
        }
        List<String> names = Config.profileNames();
        int y = sideY + 4;
        for (String name : names) {
            if (Draw.inside(mx, my, sideX + 4, y, sideW - 8, ROW)) {
                int px = sideX + sideW - 8 - 22;
                if (mx >= px - 1 && mx < px + 9) {
                    startRename(name);
                } else if (mx >= px + 10 && names.size() > 1) {
                    Config.delete(name);
                } else {
                    Config.switchTo(name);
                }
                refresh();
                return true;
            }
            y += ROW + 2;
        }
        return true;
    }

    private void startRename(String name) {
        renaming = name;
        renameField = new TextField(name, 20);
        search.focused = false;
    }

    private void finishRename() {
        if (renaming != null) {
            Config.rename(renaming, renameField.text());
            renaming = null;
            renameField = null;
            search.focused = true;
        }
    }

    @Override
    protected boolean onScroll(double mx, double my, double amount) {
        targetScroll = Math.max(0, Math.min(maxScroll(), targetScroll - amount * 24));
        return true;
    }

    @Override
    protected boolean onKey(int key, int mods) {
        if (renaming != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) finishRename();
            else if (key == GLFW.GLFW_KEY_ESCAPE) {
                renaming = null;
                renameField = null;
                search.focused = true;
            } else renameField.key(key, mods);
            return true;
        }
        if (pl.pvphud.compat.Compat.matches(pl.pvphud.PvpHudClient.menuKey, key) && search.text().isEmpty()) {
            close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && !search.text().isEmpty()) {
            search.setText("");
            return true;
        }
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) && !shown.isEmpty()) {
            Module m = shown.get(0);
            if (m.settings().isEmpty()) m.toggle();
            else open(new SettingsScreen(m, this));
            return true;
        }
        return search.key(key, mods);
    }

    @Override
    protected boolean onChar(char c) {
        if (renaming != null) return renameField.type(c);
        return search.type(c);
    }

    @Override
    protected void onClosed() {
        finishRename();
        Config.save();
    }

    public static final String VERSION = "2.0.0";
}
