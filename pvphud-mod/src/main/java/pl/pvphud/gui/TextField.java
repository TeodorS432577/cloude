package pl.pvphud.gui;

import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.compat.Gfx;

/** Proste pole tekstowe (np. zmiana nazwy waypointa). */
public class TextField {
    public int x, y, w, h;
    private String text;
    private final int max;

    public TextField(String text, int max) {
        this.text = text;
        this.max = max;
    }

    public String text() {
        return text;
    }

    public void render(Gfx g) {
        Draw.panel(g, x, y, w, h, 3, Theme.FIELD, Theme.ACCENT);
        int maxW = w - 8;
        String shown = text;
        while (Gfx.textWidth(shown) > maxW && shown.length() > 1) shown = shown.substring(1);
        int ty = y + (h - 8) / 2;
        g.text(shown, x + 4, ty, Theme.TEXT, false);
        if ((Util.getMeasuringTimeMs() / 500) % 2 == 0) {
            int cx = x + 4 + Gfx.textWidth(shown);
            g.fill(cx + 1, ty - 1, cx + 2, ty + 9, Theme.TEXT);
        }
    }

    public boolean key(int key, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!text.isEmpty()) {
                boolean ctrl = (mods & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0;
                text = ctrl ? "" : text.substring(0, text.length() - 1);
            }
            return true;
        }
        return false;
    }

    public boolean type(char c) {
        if (c < 32 || c == 127 || text.length() >= max) return false;
        text += c;
        return true;
    }
}
