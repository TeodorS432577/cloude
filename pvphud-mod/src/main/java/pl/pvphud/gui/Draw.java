package pl.pvphud.gui;

import net.minecraft.text.Text;
import net.minecraft.util.Util;
import pl.pvphud.compat.Gfx;

import java.util.IdentityHashMap;
import java.util.Map;

/** Rysowanie elementów menu: zaokrąglone prostokąty, przełączniki, przyciski. */
public final class Draw {
    private static final Map<Object, float[]> ANIM = new IdentityHashMap<>();
    private static long lastFrame = Util.getMeasuringTimeNano();
    private static float frameStep;

    private Draw() {
    }

    /** Wywoływane raz na klatkę: krok animacji zależny od czasu. */
    public static void frame() {
        int accent = pl.pvphud.module.Modules.GENERAL.accent.argb();
        Theme.ACCENT = accent;
        Theme.ACCENT_HOVER = lerp(accent, 0xFFFFFFFF, 0.2f);
        long now = Util.getMeasuringTimeNano();
        frameStep = Math.min(1f, (now - lastFrame) / 1_000_000_000f * 14f);
        lastFrame = now;
    }

    /** Płynnie zmienia wartość 0..1 przypisaną do obiektu. */
    public static float anim(Object key, boolean target) {
        float[] v = ANIM.computeIfAbsent(key, k -> new float[]{target ? 1f : 0f});
        v[0] += ((target ? 1f : 0f) - v[0]) * frameStep;
        return v[0];
    }

    /** Prostokąt z zaokrąglonymi rogami (promień w pikselach GUI). */
    public static void rect(Gfx g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Zaokrąglony prostokąt z ramką. */
    public static void panel(Gfx g, int x, int y, int w, int h, int r, int fill, int border) {
        rect(g, x, y, w, h, r, border);
        rect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    public static void outline(Gfx g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** Przełącznik 20x10. */
    public static void toggle(Gfx g, int x, int y, Object key, boolean on) {
        float t = anim(key, on);
        rect(g, x, y, 20, 10, 5, lerp(Theme.SWITCH_OFF, Theme.ON, t));
        int knob = x + 1 + Math.round(t * 10);
        rect(g, knob, y + 1, 8, 8, 4, 0xFFFFFFFF);
    }

    public static void button(Gfx g, int x, int y, int w, int h, Text label, boolean hover, boolean primary) {
        int color = primary ? (hover ? Theme.ACCENT_HOVER : Theme.ACCENT) : (hover ? Theme.BUTTON_HOVER : Theme.BUTTON);
        rect(g, x, y, w, h, 3, color);
        centered(g, label, x + w / 2, y + (h - 8) / 2, Theme.TEXT, false);
    }

    public static void centered(Gfx g, Text t, int cx, int y, int color, boolean shadow) {
        g.text(t, cx - Gfx.textWidth(t) / 2, y, color, shadow);
    }

    public static void centered(Gfx g, String s, int cx, int y, int color, boolean shadow) {
        g.text(s, cx - Gfx.textWidth(s) / 2, y, color, shadow);
    }

    /** Mała lupa 7x7. */
    public static void magnifier(Gfx g, int x, int y, int color) {
        g.fill(x + 1, y, x + 4, y + 1, color);
        g.fill(x + 1, y + 4, x + 4, y + 5, color);
        g.fill(x, y + 1, x + 1, y + 4, color);
        g.fill(x + 4, y + 1, x + 5, y + 4, color);
        g.fill(x + 4, y + 4, x + 5, y + 5, color);
        g.fill(x + 5, y + 5, x + 6, y + 6, color);
        g.fill(x + 6, y + 6, x + 7, y + 7, color);
    }

    /** Ikona zębatki 7x7 (ustawienia). */
    public static void gear(Gfx g, int x, int y, int color) {
        g.fill(x + 2, y + 1, x + 5, y + 6, color);
        g.fill(x + 1, y + 2, x + 6, y + 5, color);
        g.fill(x + 3, y, x + 4, y + 7, color);
        g.fill(x, y + 3, x + 7, y + 4, color);
        g.fill(x + 3, y + 3, x + 4, y + 4, Theme.CARD);
    }

    /** Tekst z odstępami między literami (jak w nagłówkach menu). */
    public static void spaced(Gfx g, String s, int x, int y, int color, boolean shadow) {
        if (!pl.pvphud.module.Modules.GENERAL.letterSpacing.on()) {
            g.text(s, x, y, color, shadow);
            return;
        }
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            g.text(ch, cx, y, color, shadow);
            cx += Gfx.textWidth(ch) + 2;
        }
    }

    public static int spacedWidth(String s) {
        if (!pl.pvphud.module.Modules.GENERAL.letterSpacing.on()) return Gfx.textWidth(s);
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += Gfx.textWidth(String.valueOf(s.charAt(i))) + 2;
        return Math.max(0, w - 2);
    }

    /** Tekst z odstępami, wyśrodkowany, w skali (np. 0.75). */
    public static void spacedCentered(Gfx g, String s, float cx, float y, float scale, int color) {
        g.push();
        g.translate(cx, y);
        g.scale(scale);
        spaced(g, s, -spacedWidth(s) / 2, 0, color, false);
        g.pop();
    }

    /** Linia od (x1, y1) do (x2, y2) w pikselach GUI; grubość w pikselach ekranu. */
    public static void line(Gfx g, float x1, float y1, float x2, float y2, int thickness, int color) {
        float dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 0.01f) return;
        float gs = g.guiScale();
        g.push();
        g.translate(x1, y1);
        g.scale(1f / gs);
        g.rotate((float) Math.toDegrees(Math.atan2(dy, dx)));
        int half = Math.max(1, thickness) / 2;
        g.fill(-half, -half, Math.round(len * gs) + Math.max(1, thickness) - half, Math.max(1, thickness) - half, color);
        g.pop();
    }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static int lerp(int from, int to, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = Math.round((from >>> 24) + ((to >>> 24) - (from >>> 24)) * t);
        int r = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
        int gr = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
        int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return a << 24 | r << 16 | gr << 8 | b;
    }

    /** Kolor tęczy (ARGB) przesunięty o offset (0..1 = pełny obrót). */
    public static int chroma(float offset) {
        float hue = ((Util.getMeasuringTimeMs() % 4000L) / 4000f - offset) % 1f;
        if (hue < 0) hue += 1f;
        return 0xFF000000 | hsv(hue, 0.65f, 1f);
    }

    private static int hsv(float h, float s, float v) {
        int i = (int) (h * 6f) % 6;
        float f = h * 6f - (int) (h * 6f);
        float p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        float r, gg, b;
        switch (i) {
            case 0 -> { r = v; gg = t; b = p; }
            case 1 -> { r = q; gg = v; b = p; }
            case 2 -> { r = p; gg = v; b = t; }
            case 3 -> { r = p; gg = q; b = v; }
            case 4 -> { r = t; gg = p; b = v; }
            default -> { r = v; gg = p; b = q; }
        }
        return Math.round(r * 255) << 16 | Math.round(gg * 255) << 8 | Math.round(b * 255);
    }
}
