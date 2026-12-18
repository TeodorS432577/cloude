package pl.pvphud.gui;

import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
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

/** Menu modułów: wyszukiwarka, zakładki kategorii i karty z przełącznikami. */
public class ModsScreen extends BaseScreen {
    private static final int HEADER = 30;
    private static final int TABS = 22;
    private static final int FOOTER = 28;
    private static final int GAP = 6;
    private static final int CARD_MIN_W = 92;
    private static final int CARD_H = 62;

    private static Category lastTab;

    private final SearchField search = new SearchField(this::refresh);
    private Category tab = lastTab;
    private List<Module> shown = new ArrayList<>();
    private double scroll, targetScroll;

    private int px, py, pw, ph;
    private int cx, cy, cw, ch, cols, cardW;

    public ModsScreen() {
        super(Text.translatable("pvphud.menu.title"));
    }

    @Override
    protected boolean blurBackground() {
        return true;
    }

    @Override
    protected void init() {
        pw = Math.min(width - 20, 460);
        ph = Math.min(height - 20, 290);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + 10;
        cy = py + HEADER + TABS + 4;
        cw = pw - 20;
        ch = ph - HEADER - TABS - 4 - FOOTER;
        cols = Math.max(2, (cw - 6 + GAP) / (CARD_MIN_W + GAP));
        cardW = (cw - 6 - GAP * (cols - 1)) / cols;
        search.w = Math.min(150, pw / 3);
        search.h = 16;
        search.x = px + pw - 10 - 16 - 6 - search.w;
        search.y = py + 7;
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

    // ---------- rysowanie ----------

    @Override
    protected void draw(Gfx g, int mx, int my, float delta) {
        Draw.frame();
        scroll += (targetScroll - scroll) * 0.4;
        if (Math.abs(scroll - targetScroll) < 0.5) scroll = targetScroll;

        Draw.panel(g, px, py, pw, ph, 6, Theme.PANEL, Theme.PANEL_BORDER);

        // nagłówek
        g.text(Text.literal("PvP HUD").formatted(Formatting.BOLD), px + 12, py + 11, Theme.ACCENT, false);
        g.text("v" + VERSION, px + 12 + Gfx.textWidth(Text.literal("PvP HUD").formatted(Formatting.BOLD)) + 4, py + 11, Theme.TEXT_FAINT, false);
        search.render(g, mx, my);
        int closeX = px + pw - 10 - 16, closeY = py + 7;
        boolean hc = Draw.inside(mx, my, closeX, closeY, 16, 16);
        Draw.rect(g, closeX, closeY, 16, 16, 3, hc ? Theme.OFF : Theme.BUTTON);
        Draw.centered(g, "×", closeX + 8, closeY + 4, Theme.TEXT, false);
        g.fill(px + 1, py + HEADER, px + pw - 1, py + HEADER + 1, Theme.PANEL_BORDER);

        // zakładki
        int tx = px + 12, ty = py + HEADER + 7;
        for (int i = -1; i < Category.values().length; i++) {
            Category c = i < 0 ? null : Category.values()[i];
            Text label = c == null ? Text.translatable("pvphud.category.all") : c.title();
            int w = Gfx.textWidth(label);
            boolean active = c == tab;
            boolean hover = Draw.inside(mx, my, tx - 4, ty - 4, w + 8, 16);
            g.text(label, tx, ty, active ? Theme.TEXT : (hover ? 0xFFCED3DC : Theme.TEXT_DIM), false);
            float t = Draw.anim(c == null ? (Object) ModsScreen.class : c, active);
            int lineW = Math.round(w * t);
            if (lineW > 0) Draw.rect(g, tx + (w - lineW) / 2, ty + 11, lineW, 2, 1, Theme.ACCENT);
            tx += w + 16;
        }
        String count = I18n.translate("pvphud.module_count", shown.size());
        g.text(count, px + pw - 12 - Gfx.textWidth(count), ty, Theme.TEXT_FAINT, false);

        // karty
        Module hovered = null;
        g.scissor(cx, cy, cx + cw, cy + ch);
        if (shown.isEmpty()) {
            String msg = I18n.translate("pvphud.no_results", search.text());
            Draw.centered(g, Gfx.trim(msg, cw - 20), cx + cw / 2, cy + ch / 2 - 4, Theme.TEXT_DIM, false);
        }
        for (int i = 0; i < shown.size(); i++) {
            Module m = shown.get(i);
            int x = cx + (i % cols) * (cardW + GAP);
            int y = cy + (i / cols) * (CARD_H + GAP) - (int) Math.round(scroll);
            if (y + CARD_H < cy || y > cy + ch) continue;
            boolean hover = Draw.inside(mx, my, x, y, cardW, CARD_H) && Draw.inside(mx, my, cx, cy, cw, ch);
            if (hover) hovered = m;
            drawCard(g, m, x, y, hover, mx, my);
        }
        g.noScissor();

        // pasek przewijania
        if (maxScroll() > 0) {
            int barH = Math.max(20, ch * ch / contentHeight());
            int barY = cy + (int) Math.round((ch - barH) * (scroll / maxScroll()));
            Draw.rect(g, cx + cw - 3, cy, 3, ch, 1, 0x30FFFFFF);
            Draw.rect(g, cx + cw - 3, barY, 3, barH, 1, Theme.ACCENT);
        }

        // stopka
        int fy = py + ph - FOOTER;
        g.fill(px + 1, fy, px + pw - 1, fy + 1, Theme.PANEL_BORDER);
        int by = fy + 6;
        Draw.button(g, px + 10, by, 80, 16, Text.translatable("pvphud.edit_hud"), Draw.inside(mx, my, px + 10, by, 80, 16), true);
        int doneX = px + pw - 10 - 60;
        Draw.button(g, doneX, by, 60, 16, Text.translatable("gui.done"), Draw.inside(mx, my, doneX, by, 60, 16), false);
        if (hovered != null) {
            String desc = Gfx.trim(hovered.description().getString(), doneX - (px + 100) - 10);
            Draw.centered(g, desc, (px + 100 + doneX) / 2, by + 4, Theme.TEXT_DIM, false);
        }
    }

    private void drawCard(Gfx g, Module m, int x, int y, boolean hover, int mx, int my) {
        boolean on = m.isEnabled();
        Draw.panel(g, x, y, cardW, CARD_H, 4, hover ? Theme.CARD_HOVER : Theme.CARD, on ? Theme.CARD_BORDER_ON : Theme.CARD_BORDER);

        g.push();
        g.translate(x + cardW / 2f - 12, y + 6);
        g.scale(1.5f);
        g.item(m.icon(), 0, 0);
        g.pop();

        String name = Gfx.trim(m.name().getString(), cardW - 8);
        Draw.centered(g, name, x + cardW / 2, y + 32, Theme.TEXT, false);

        Setting<?> match = m.matchingSetting(search.query());
        if (match != null) {
            g.push();
            String s = Gfx.trim("› " + match.name().getString(), (int) ((cardW - 8) / 0.75f));
            g.translate(x + cardW / 2f, y + 41.5f);
            g.scale(0.75f);
            g.text(s, -Gfx.textWidth(s) / 2, 0, Theme.ACCENT, false);
            g.pop();
        }

        int pillX = x + 6, pillY = y + CARD_H - 16, pillW = cardW - 12;
        float t = Draw.anim(m, on);
        boolean hp = Draw.inside(mx, my, pillX, pillY, pillW, 12) && hover;
        int color = Draw.lerp(Theme.OFF, Theme.ON, t);
        if (hp) color = Draw.lerp(color, 0xFFFFFFFF, 0.15f);
        Draw.rect(g, pillX, pillY, pillW, 12, 3, color);
        Text state = Text.translatable(on ? "pvphud.enabled" : "pvphud.disabled").formatted(Formatting.BOLD);
        g.push();
        g.translate(x + cardW / 2f, pillY + 3f);
        g.scale(0.75f);
        g.text(state, -Gfx.textWidth(state) / 2, 0, Theme.TEXT, false);
        g.pop();

        if (!m.settings().isEmpty()) {
            boolean hg = hover && Draw.inside(mx, my, x + cardW - 14, y + 2, 12, 12);
            Draw.gear(g, x + cardW - 11, y + 5, hg ? Theme.TEXT : Theme.TEXT_FAINT);
        }
    }

    // ---------- zdarzenia ----------

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (search.click(mx, my)) return true;
        if (Draw.inside(mx, my, px + pw - 26, py + 7, 16, 16)) {
            close();
            return true;
        }
        // zakładki
        int tx = px + 12, ty = py + HEADER + 7;
        for (int i = -1; i < Category.values().length; i++) {
            Category c = i < 0 ? null : Category.values()[i];
            int w = Gfx.textWidth(c == null ? Text.translatable("pvphud.category.all") : c.title());
            if (Draw.inside(mx, my, tx - 4, ty - 4, w + 8, 16)) {
                tab = c;
                lastTab = c;
                targetScroll = 0;
                refresh();
                return true;
            }
            tx += w + 16;
        }
        // karty
        if (Draw.inside(mx, my, cx, cy, cw, ch)) {
            for (int i = 0; i < shown.size(); i++) {
                Module m = shown.get(i);
                int x = cx + (i % cols) * (cardW + GAP);
                int y = cy + (i / cols) * (CARD_H + GAP) - (int) Math.round(scroll);
                if (!Draw.inside(mx, my, x, y, cardW, CARD_H)) continue;
                boolean onPill = Draw.inside(mx, my, x + 6, y + CARD_H - 16, cardW - 12, 12);
                if (onPill || m.settings().isEmpty() || button == 1) {
                    if (button == 1 && !m.settings().isEmpty() && !onPill) {
                        open(new SettingsScreen(m, this));
                    } else {
                        m.toggle();
                    }
                } else {
                    open(new SettingsScreen(m, this));
                }
                return true;
            }
        }
        // stopka
        int by = py + ph - FOOTER + 6;
        if (Draw.inside(mx, my, px + 10, by, 80, 16)) {
            open(new EditorScreen());
            return true;
        }
        if (Draw.inside(mx, my, px + pw - 70, by, 60, 16)) {
            close();
            return true;
        }
        return false;
    }

    @Override
    protected boolean onScroll(double mx, double my, double amount) {
        targetScroll = Math.max(0, Math.min(maxScroll(), targetScroll - amount * 24));
        return true;
    }

    @Override
    protected boolean onKey(int key, int mods) {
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
        return search.type(c);
    }

    @Override
    protected void onClosed() {
        Config.save();
    }

    public static final String VERSION = "2.0.0";
}
