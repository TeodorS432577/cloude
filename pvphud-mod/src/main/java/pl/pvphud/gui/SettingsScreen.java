package pl.pvphud.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.Config;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Module;
import pl.pvphud.setting.ActionSetting;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

import java.util.ArrayList;
import java.util.List;

/** Ustawienia jednego modułu z podglądem na żywo. */
public class SettingsScreen extends BaseScreen {
    private static final int HEADER = 34;
    private static final int FOOTER = 28;
    private static final int ROW = 20;
    private static final int SECTION = 16;
    private static final int CONTROL_W = 118;
    private static final int PREVIEW_MAX_H = 70;

    private final Module module;
    private final Screen parent;
    private final List<Object> rows = new ArrayList<>(); // Setting.Section (nagłówek) albo Setting
    private double scroll, targetScroll;
    private SliderSetting dragging;

    private int px, py, pw, ph;
    private MenuFrame frame;
    private int cx, cy, cw, ch;

    public SettingsScreen(Module module, Screen parent) {
        super(module.name());
        this.module = module;
        this.parent = parent;
        for (Setting.Section section : Setting.Section.values()) {
            boolean header = false;
            for (Setting<?> s : module.settings()) {
                if (s.section != section) continue;
                if (!header) {
                    rows.add(section);
                    header = true;
                }
                rows.add(s);
            }
        }
    }

    @Override
    protected boolean blurBackground() {
        return MenuFrame.blur();
    }

    private boolean general() {
        return module == pl.pvphud.module.Modules.GENERAL;
    }

    private int tab() {
        return general() ? MenuFrame.SETTINGS : MenuFrame.MODS;
    }

    @Override
    protected void init() {
        frame = new MenuFrame(width, height);
        pw = frame.w;
        px = frame.x;
        py = frame.bodyY() - 2;
        ph = frame.y + frame.h - py;
        cx = px + 10;
        cy = py + HEADER + 4;
        cw = pw - 20;
        ch = ph - HEADER - 4 - FOOTER;
    }

    private int boxHeight() {
        return module instanceof HudModule ? PREVIEW_MAX_H : module.previewHeight();
    }

    private int previewHeight() {
        int b = boxHeight();
        return b > 0 ? b + 8 : 0;
    }

    private int contentHeight() {
        int h = previewHeight();
        for (Object r : rows) h += r instanceof Setting.Section ? SECTION : ROW;
        return h;
    }

    private double maxScroll() {
        return Math.max(0, contentHeight() - ch);
    }

    private int controlX() {
        return cx + cw - 10 - CONTROL_W;
    }

    // ---------- rysowanie ----------

    @Override
    protected void draw(Gfx g, int mx, int my, float delta) {
        Draw.frame();
        scroll += (targetScroll - scroll) * 0.4;
        if (Math.abs(scroll - targetScroll) < 0.5) scroll = targetScroll;

        frame.draw(g, tab(), mx, my);

        // nagłówek modułu
        if (!general()) {
            boolean hb = Draw.inside(mx, my, px + 8, py + 9, 16, 16);
            Draw.rect(g, px + 8, py + 9, 16, 16, 3, hb ? Theme.BUTTON_HOVER : Theme.BUTTON);
            Draw.centered(g, "‹", px + 16, py + 13, Theme.TEXT, false);
        }
        g.icon(module.id, general() ? px + 12 : px + 30, py + 9, 16, 0xFFFFFFFF);
        int titleMax = pw - 50 - 70;
        g.text(Text.literal(Gfx.trim(module.name().getString(), titleMax)).formatted(Formatting.BOLD), px + 50, py + 8, Theme.TEXT, false);
        g.push();
        g.translate(px + 50, py + 20);
        g.scale(0.75f);
        g.text(Gfx.trim(module.description().getString(), (int) (titleMax / 0.75f)), 0, 0, Theme.TEXT_DIM, false);
        g.pop();
        if (!general()) {
            Text state = Text.translatable(module.isEnabled() ? "pvphud.enabled_short" : "pvphud.disabled_short");
            int swX = px + pw - 12 - 20;
            Draw.toggle(g, swX, py + 12, module, module.isEnabled());
            g.text(state, swX - 5 - Gfx.textWidth(state), py + 13, Theme.TEXT_DIM, false);
        }
        g.fill(px + 1, py + HEADER, px + pw - 1, py + HEADER + 1, Theme.PANEL_BORDER);

        // zawartość
        g.scissor(cx, cy, cx + cw, cy + ch);
        int y = cy - (int) Math.round(scroll);
        if (previewHeight() > 0) {
            drawPreview(g, y);
            y += previewHeight();
        }
        if (rows.isEmpty()) {
            Draw.centered(g, I18n.translate("pvphud.no_settings"), cx + cw / 2, cy + ch / 2 - 4, Theme.TEXT_DIM, false);
        }
        for (Object r : rows) {
            if (r instanceof Setting.Section section) {
                Text t = Text.translatable("pvphud.section." + section.name().toLowerCase()).formatted(Formatting.BOLD);
                g.push();
                g.translate(cx + 4, y + 6);
                g.scale(0.75f);
                g.text(t, 0, 0, Theme.ACCENT, false);
                g.pop();
                y += SECTION;
            } else {
                Setting<?> s = (Setting<?>) r;
                boolean hover = Draw.inside(mx, my, cx, y, cw, ROW) && Draw.inside(mx, my, cx, cy, cw, ch);
                if (hover) Draw.rect(g, cx, y, cw - 4, ROW, 3, 0x12FFFFFF);
                g.text(Gfx.trim(s.name().getString(), controlX() - cx - 16), cx + 6, y + 6, Theme.TEXT, false);
                drawControl(g, s, controlX(), y, mx, my);
                y += ROW;
            }
        }
        g.noScissor();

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
        Draw.button(g, px + 10, by, 70, 16, Text.translatable("pvphud.reset"), Draw.inside(mx, my, px + 10, by, 70, 16), false);
        Draw.button(g, px + pw - 70, by, 60, 16, Text.translatable("gui.done"), Draw.inside(mx, my, px + pw - 70, by, 60, 16), true);
    }

    private void drawPreview(Gfx g, int y) {
        int boxH = boxHeight();
        Draw.rect(g, cx, y, cw - 6, boxH, 4, 0xFF0A0C10);
        // kratka w tle, żeby było widać przezroczystość
        for (int gx = 0; gx < cw - 6; gx += 8) {
            for (int gy = 0; gy < boxH; gy += 8) {
                if (((gx + gy) / 8) % 2 == 0) g.fill(cx + gx, y + gy, Math.min(cx + gx + 8, cx + cw - 6), Math.min(y + gy + 8, y + boxH), 0x0CFFFFFF);
            }
        }
        g.text(Text.translatable("pvphud.preview"), cx + 5, y + 4, Theme.TEXT_FAINT, false);
        if (!(module instanceof HudModule hud)) {
            module.renderPreview(g, cx + (cw - 6) / 2, y + boxH / 2 + 4);
            return;
        }
        if (!hud.isEnabled()) {
            Draw.centered(g, I18n.translate("pvphud.preview_disabled"), cx + (cw - 6) / 2, y + boxH / 2 - 4, Theme.TEXT_FAINT, false);
            return;
        }
        hud.prepare(true);
        if (!hud.visible(true)) return;
        float s = hud.scale.f();
        int w = hud.width(true), h = hud.height(true);
        float fit = Math.min(1f, Math.min((cw - 26) / (w * s), (boxH - 16) / (h * s)));
        float total = s * fit;
        g.push();
        g.translate(cx + (cw - 6) / 2f - w * total / 2f, y + 8 + (boxH - 8) / 2f - h * total / 2f);
        g.scale(total);
        hud.render(g, true);
        g.pop();
    }

    private void drawControl(Gfx g, Setting<?> s, int x, int y, int mx, int my) {
        if (s instanceof BoolSetting b) {
            Draw.toggle(g, x + CONTROL_W - 20, y + 5, b, b.on());
        } else if (s instanceof ActionSetting a) {
            Draw.button(g, x, y + 3, CONTROL_W, 14, a.label(), Draw.inside(mx, my, x, y + 3, CONTROL_W, 14), true);
        } else if (s instanceof SliderSetting sl) {
            int trackW = CONTROL_W - 38;
            float f = (float) sl.fraction();
            Draw.rect(g, x, y + 8, trackW, 4, 2, 0xFF2E333F);
            Draw.rect(g, x, y + 8, Math.max(4, Math.round(trackW * f)), 4, 2, Theme.ACCENT);
            int knobX = x + Math.round((trackW - 6) * f);
            boolean hk = sl == dragging || Draw.inside(mx, my, x - 2, y + 2, trackW + 4, 16);
            Draw.rect(g, knobX, y + 5, 6, 10, 3, hk ? 0xFFFFFFFF : 0xFFDDE2EA);
            String v = sl.display();
            g.text(v, x + CONTROL_W - Gfx.textWidth(v), y + 6, Theme.TEXT_DIM, false);
        } else if (s instanceof ChoiceSetting c) {
            boolean hover = Draw.inside(mx, my, x, y + 3, CONTROL_W, 14);
            Draw.panel(g, x, y + 3, CONTROL_W, 14, 3, Theme.FIELD, hover ? Theme.ACCENT : Theme.PANEL_BORDER);
            g.text("‹", x + 5, y + 6, Theme.TEXT_DIM, false);
            g.text("›", x + CONTROL_W - 8, y + 6, Theme.TEXT_DIM, false);
            Draw.centered(g, Gfx.trim(c.label().getString(), CONTROL_W - 22), x + CONTROL_W / 2, y + 6, Theme.TEXT, false);
        } else if (s instanceof ColorSetting col) {
            int[] p = ColorSetting.PALETTE;
            for (int i = 0; i < p.length; i++) {
                int sx = x + i * 10, sy = y + 6;
                boolean sel = col.get() == p[i];
                boolean hover = Draw.inside(mx, my, sx, sy, 9, 9);
                if (sel || hover) Draw.outline(g, sx - 1, sy - 1, 10, 10, sel ? 0xFFFFFFFF : 0xFF8A909C);
                g.fill(sx, sy, sx + 8, sy + 8, 0xFF000000 | p[i]);
            }
        }
    }

    // ---------- zdarzenia ----------

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (frame.click(mx, my, tab(), this)) return true;
        if (!general() && Draw.inside(mx, my, px + 8, py + 9, 16, 16)) {
            back();
            return true;
        }
        if (!general() && Draw.inside(mx, my, px + pw - 34, py + 9, 26, 16)) {
            module.toggle();
            return true;
        }
        int by = py + ph - FOOTER + 6;
        if (Draw.inside(mx, my, px + 10, by, 70, 16)) {
            module.resetSettings();
            if (module instanceof HudModule hud) hud.resetPosition();
            return true;
        }
        if (Draw.inside(mx, my, px + pw - 70, by, 60, 16)) {
            back();
            return true;
        }
        if (!Draw.inside(mx, my, cx, cy, cw, ch)) return false;

        int y = cy - (int) Math.round(scroll) + previewHeight();
        for (Object r : rows) {
            int h = r instanceof Setting.Section ? SECTION : ROW;
            if (r instanceof Setting<?> s && my >= y && my < y + h) {
                return clickControl(s, controlX(), y, mx, my, button);
            }
            y += h;
        }
        return false;
    }

    private boolean clickControl(Setting<?> s, int x, int y, double mx, double my, int button) {
        if (s instanceof BoolSetting b) {
            b.toggle();
            return true;
        }
        if (s instanceof ActionSetting a) {
            if (Draw.inside(mx, my, x, y + 3, CONTROL_W, 14)) a.run();
            return true;
        }
        if (s instanceof SliderSetting sl) {
            int trackW = CONTROL_W - 38;
            if (Draw.inside(mx, my, x - 3, y, trackW + 6, ROW)) {
                dragging = sl;
                sl.setFraction((mx - x - 3) / (trackW - 6));
            }
            return true;
        }
        if (s instanceof ChoiceSetting c) {
            if (Draw.inside(mx, my, x, y + 3, CONTROL_W, 14)) {
                if (button == 1 || mx < x + 14) c.previous();
                else c.next();
            }
            return true;
        }
        if (s instanceof ColorSetting col) {
            int[] p = ColorSetting.PALETTE;
            for (int i = 0; i < p.length; i++) {
                if (Draw.inside(mx, my, x + i * 10 - 1, y + 5, 10, 10)) col.set(p[i]);
            }
            return true;
        }
        return false;
    }

    @Override
    protected boolean onDrag(double mx, double my, int button) {
        if (dragging != null) {
            int trackW = CONTROL_W - 38;
            dragging.setFraction((mx - controlX() - 3) / (trackW - 6));
            return true;
        }
        return false;
    }

    @Override
    protected boolean onRelease(double mx, double my, int button) {
        if (dragging != null) {
            dragging = null;
            return true;
        }
        return false;
    }

    @Override
    protected boolean onScroll(double mx, double my, double amount) {
        targetScroll = Math.max(0, Math.min(maxScroll(), targetScroll - amount * 20));
        return true;
    }

    @Override
    protected boolean onKey(int key, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            back();
            return true;
        }
        return false;
    }

    private void back() {
        open(parent);
    }

    @Override
    protected void onClosed() {
        Config.save();
    }
}
