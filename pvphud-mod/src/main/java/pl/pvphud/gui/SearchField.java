package pl.pvphud.gui;

import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.compat.Gfx;

/** Pole wyszukiwania (własne, żeby wyglądało tak samo na każdej wersji gry). */
public class SearchField {
    private static final int MAX = 32;

    public int x, y, w, h;
    public boolean focused = true;
    private String text = "";
    private final Runnable onChange;

    public SearchField(Runnable onChange) {
        this.onChange = onChange;
    }

    public String text() {
        return text;
    }

    public String query() {
        return Search.normalize(text);
    }

    public void setText(String t) {
        text = t.length() > MAX ? t.substring(0, MAX) : t;
        onChange.run();
    }

    public void render(Gfx g, int mouseX, int mouseY) {
        boolean hover = Draw.inside(mouseX, mouseY, x, y, w, h);
        Draw.panel(g, x, y, w, h, 3, Theme.FIELD, focused ? Theme.ACCENT : (hover ? Theme.BUTTON_HOVER : Theme.PANEL_BORDER));
        Draw.magnifier(g, x + 5, y + (h - 7) / 2, focused ? Theme.TEXT : Theme.TEXT_DIM);
        int tx = x + 16;
        int ty = y + (h - 8) / 2;
        int maxW = w - 16 - 14;
        if (text.isEmpty()) {
            g.text(Gfx.trim(I18n.translate("pvphud.search"), maxW), tx, ty, Theme.TEXT_FAINT, false);
        } else {
            String shown = text;
            while (Gfx.textWidth(shown) > maxW && shown.length() > 1) shown = shown.substring(1);
            g.text(shown, tx, ty, Theme.TEXT, false);
            tx += Gfx.textWidth(shown);
            // przycisk czyszczenia
            boolean hx = Draw.inside(mouseX, mouseY, x + w - 12, y, 12, h);
            g.text("×", x + w - 10, ty, hx ? Theme.TEXT : Theme.TEXT_DIM, false);
        }
        if (focused && (Util.getMeasuringTimeMs() / 500) % 2 == 0) {
            g.fill(tx + 1, ty - 1, tx + 2, ty + 9, Theme.TEXT);
        }
    }

    public boolean click(double mx, double my) {
        if (!Draw.inside(mx, my, x, y, w, h)) {
            return false;
        }
        if (!text.isEmpty() && mx >= x + w - 12) setText("");
        focused = true;
        return true;
    }

    public boolean key(int key, int mods) {
        if (!focused) return false;
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!text.isEmpty()) {
                boolean ctrl = (mods & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0;
                if (ctrl) {
                    String t = text.stripTrailing();
                    int cut = t.lastIndexOf(' ');
                    setText(cut < 0 ? "" : t.substring(0, cut + 1));
                } else {
                    setText(text.substring(0, text.length() - 1));
                }
            }
            return true;
        }
        return false;
    }

    public boolean type(char c) {
        if (!focused || c < 32 || c == 127 || text.length() >= MAX) return false;
        setText(text + c);
        return true;
    }
}
