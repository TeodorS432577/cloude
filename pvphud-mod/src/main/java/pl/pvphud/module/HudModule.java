package pl.pvphud.module;

import net.minecraft.item.Item;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;

/** Moduł rysowany na ekranie, który można przesuwać i skalować. */
public abstract class HudModule extends Module {
    public static final int MARGIN = 2;
    public static final int LEFT = 0, CENTER = 1, RIGHT = 2;

    private final Pos defaultPos;

    public final SliderSetting scale = add(new SliderSetting("scale", Section.STYLE, 0.5, 2.0, 0.05, 1.0, SliderSetting::times));
    public final ColorSetting textColor = add(new ColorSetting("text_color", Section.STYLE, 0xFFFFFF));
    public final BoolSetting chroma = add(new BoolSetting("chroma", Section.STYLE, false));
    public final BoolSetting shadow = add(new BoolSetting("shadow", Section.STYLE, true));
    public final BoolSetting background = add(new BoolSetting("background", Section.STYLE, true));
    public final SliderSetting backgroundOpacity = add(new SliderSetting("background_opacity", Section.STYLE, 0, 100, 5, 30, SliderSetting::percent));
    public final BoolSetting rounded = add(new BoolSetting("rounded", Section.STYLE, true));

    protected HudModule(String id, Category category, Item icon, boolean defaultEnabled, Pos defaultPos) {
        super(id, category, icon, defaultEnabled);
        this.defaultPos = defaultPos;
    }

    /** Liczy dane na tę klatkę (wywoływane przed width/height/render). */
    public void prepare(boolean preview) {
    }

    public boolean visible(boolean preview) {
        return true;
    }

    public abstract int width(boolean preview);

    public abstract int height(boolean preview);

    /** Rysuje moduł w punkcie (0, 0), bez skali. preview = w edytorze, z przykładowymi danymi. */
    public abstract void render(Gfx g, boolean preview);

    public int anchorX() {
        Integer a = data().anchorX;
        return a != null ? a : defaultPos.anchorX();
    }

    public int anchorY() {
        Integer a = data().anchorY;
        return a != null ? a : defaultPos.anchorY();
    }

    public int offsetX() {
        Integer o = data().offsetX;
        return o != null ? o : defaultPos.offsetX();
    }

    public int offsetY() {
        Integer o = data().offsetY;
        return o != null ? o : defaultPos.offsetY();
    }

    /** Wyrównanie tekstu: do krawędzi, do której moduł jest przyczepiony. */
    public int align() {
        return anchorX();
    }

    public void setPosition(int anchorX, int offsetX, int anchorY, int offsetY) {
        data().anchorX = anchorX;
        data().offsetX = offsetX;
        data().anchorY = anchorY;
        data().offsetY = offsetY;
    }

    public void resetPosition() {
        data().anchorX = null;
        data().offsetX = null;
        data().anchorY = null;
        data().offsetY = null;
    }

    /** Pozycja x w tej kolumnie: tekst o szerokości w wyrównany w ramce o szerokości boxW. */
    public int alignX(int boxW, int w, int pad) {
        return switch (align()) {
            case LEFT -> pad;
            case RIGHT -> boxW - pad - w;
            default -> (boxW - w) / 2;
        };
    }

    // ---- pomocnicze do rysowania ----

    /** Kolor tekstu (z tęczą, jeśli włączona) dla znaku na pozycji x. */
    public int colorAt(int x) {
        return chroma.on() ? Draw.chroma(x * 0.012f) : textColor.argb();
    }

    public void drawText(Gfx g, String s, int x, int y) {
        drawText(g, s, x, y, -1);
    }

    /** color = -1: kolor modułu. */
    public void drawText(Gfx g, String s, int x, int y, int color) {
        if (color == -1 && chroma.on()) {
            s = net.minecraft.util.Formatting.strip(s);
            int cx = x;
            for (int i = 0; i < s.length(); ) {
                int cp = s.codePointAt(i);
                String ch = new String(Character.toChars(cp));
                g.text(ch, cx, y, colorAt(cx), shadow.on());
                cx += Gfx.textWidth(ch);
                i += Character.charCount(cp);
            }
        } else {
            g.text(s, x, y, color == -1 ? textColor.argb() : color, shadow.on());
        }
    }

    public int backgroundColor() {
        int alpha = (int) Math.round(backgroundOpacity.get() / 100.0 * 255);
        return alpha << 24;
    }

    public void drawBackground(Gfx g, int x, int y, int w, int h) {
        if (!background.on() || backgroundOpacity.get() <= 0) return;
        Draw.rect(g, x, y, w, h, rounded.on() ? 3 : 0, backgroundColor());
    }
}
