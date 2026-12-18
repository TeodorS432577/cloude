package pl.pvphud.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.Config;
import pl.pvphud.PvpHudClient;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;

import java.util.ArrayList;
import java.util.List;

/**
 * Ekran pod prawym Shiftem: edycja układu HUD (przeciąganie, skalowanie kółkiem, przyciąganie do środka)
 * oraz na środku logo z przyciskiem MODUŁY i skrótami do waypointów i ustawień.
 */
public class EditorScreen extends BaseScreen {
    private static final int SNAP = 4;
    private static final int BUTTON_W = 100;
    private static final int BUTTON_H = 20;
    private static final int SQUARE = 20;
    private static final String[] HELP = {
            "pvphud.help.menu", "pvphud.help.drag", "pvphud.help.scroll", "pvphud.help.right_click",
            "pvphud.help.eye", "pvphud.help.zoom", "pvphud.help.fullbright", "pvphud.help.waypoint_add",
            "pvphud.help.waypoint_list"};

    /** Pokazywanie wyłączonych modułów (oko) – zapamiętane do końca gry. */
    private static boolean showHidden;

    private final Screen parent;
    private boolean showHelp;
    private HudModule dragging;
    private int offX, offY;
    private boolean snapX, snapY;

    public EditorScreen(Screen parent) {
        super(Text.translatable("pvphud.editor.title"));
        this.parent = parent;
    }

    private record Item(HudRenderer.Placed placed, boolean enabled) {
    }

    // ---------- układ środka ----------

    private int top() {
        return height / 2 - 46;
    }

    private int buttonX() {
        return width / 2 - BUTTON_W / 2;
    }

    private int rowY() {
        return top() + 60;
    }

    private int leftSquareX() {
        return buttonX() - 4 - SQUARE;
    }

    private int rightSquareX() {
        return buttonX() + BUTTON_W + 4;
    }

    private int helpY() {
        return height - 6 - 18;
    }

    /** Moduły do pokazania: włączone, a przy włączonym oku także wyłączone (przyciemnione). */
    private List<Item> items() {
        List<Item> list = new ArrayList<>();
        for (HudRenderer.Placed p : HudRenderer.layout(width, height, true)) list.add(new Item(p, true));
        if (showHidden) {
            for (Module m : Modules.ALL) {
                if (m instanceof HudModule hm && !hm.isEnabled()) {
                    HudRenderer.Placed p = HudRenderer.place(hm, width, height, true);
                    if (hm.visible(true)) list.add(new Item(p, false));
                }
            }
        }
        return list;
    }

    // ---------- rysowanie ----------

    @Override
    protected void draw(Gfx g, int mx, int my, float delta) {
        Draw.frame();
        g.fill(0, 0, width, height, 0x50000000);

        List<Item> items = items();
        Item hovered = dragging == null ? topAt(items, mx, my) : null;

        if (dragging != null) {
            if (snapX) g.fill(width / 2, 0, width / 2 + 1, height, Theme.ACCENT);
            if (snapY) g.fill(0, height / 2, width, height / 2 + 1, Theme.ACCENT);
        }

        for (Item it : items) {
            HudRenderer.Placed p = it.placed();
            HudRenderer.draw(g, p, true);
            if (!it.enabled()) {
                g.fill(p.x(), p.y(), p.x() + p.w(), p.y() + p.h(), 0xB0101216);
                Draw.centered(g, "+", p.x() + p.w() / 2, p.y() + p.h() / 2 - 4, Theme.TEXT_DIM, false);
            }
            boolean active = p.module() == dragging || it == hovered;
            int border = active ? Theme.ACCENT : (it.enabled() ? 0x70FFFFFF : 0x40FFFFFF);
            Draw.outline(g, p.x() - 1, p.y() - 1, p.w() + 2, p.h() + 2, border);
        }

        drawCenter(g, mx, my);

        // podpis nad wskazanym modułem
        Item label = dragging != null ? find(items, dragging) : hovered;
        if (label != null) {
            HudRenderer.Placed p = label.placed();
            String name = p.module().name().getString() + (label.enabled()
                    ? "  " + Math.round(p.module().scale.get() * 100) + "%"
                    : "  •  " + I18n.translate("pvphud.editor.click_to_enable"));
            int lw = Gfx.textWidth(name) + 8;
            int lx = Math.max(2, Math.min(width - lw - 2, p.x()));
            int ly = p.y() - 14 >= 0 ? p.y() - 14 : p.y() + p.h() + 3;
            Draw.rect(g, lx, ly, lw, 12, 3, label.enabled() ? Theme.ACCENT : 0xFF3A3F4B);
            g.text(name, lx + 4, ly + 2, Theme.TEXT, false);
        }

        drawCorner(g, mx, my);
    }

    private void drawCenter(Gfx g, int mx, int my) {
        int top = top();
        g.icon("logo", width / 2 - 20, top, 40, 0xFFFFFFFF);
        int nw = Draw.spacedWidth("NONCLIENT");
        Draw.spaced(g, "NONCLIENT", width / 2 - nw / 2, top + 46, Theme.TEXT, true);

        int y = rowY();
        boolean free = dragging == null;
        square(g, leftSquareX(), y, "waypoints", free && Draw.inside(mx, my, leftSquareX(), y, SQUARE, SQUARE));
        boolean hb = free && Draw.inside(mx, my, buttonX(), y, BUTTON_W, BUTTON_H);
        Draw.rect(g, buttonX(), y, BUTTON_W, BUTTON_H, 3, hb ? 0xE02A2F3A : 0xD01B1E25);
        Draw.outline(g, buttonX(), y, BUTTON_W, BUTTON_H, hb ? Theme.ACCENT : 0xFF3D424E);
        Draw.spacedCentered(g, I18n.translate("pvphud.modules"), width / 2f, y + 6, 1f, Theme.TEXT);
        square(g, rightSquareX(), y, "general", free && Draw.inside(mx, my, rightSquareX(), y, SQUARE, SQUARE));

        String hint = I18n.translate("pvphud.editor.hint");
        g.push();
        g.translate(width / 2f, y + BUTTON_H + 7);
        g.scale(0.75f);
        int hw = Gfx.textWidth(hint);
        Draw.rect(g, -hw / 2 - 6, -3, hw + 12, 14, 3, 0x90000000);
        g.text(hint, -hw / 2, 0, Theme.TEXT_DIM, false);
        g.pop();
    }

    private static void square(Gfx g, int x, int y, String icon, boolean hover) {
        Draw.rect(g, x, y, SQUARE, SQUARE, 3, hover ? 0xE02A2F3A : 0xD01B1E25);
        Draw.outline(g, x, y, SQUARE, SQUARE, hover ? Theme.ACCENT : 0xFF3D424E);
        g.icon(icon, x + 3, y + 3, SQUARE - 6, hover ? 0xFFFFFFFF : 0xFFC9CED8);
    }

    private void drawCorner(Gfx g, int mx, int my) {
        int y = helpY();
        boolean hq = Draw.inside(mx, my, 6, y, 18, 18);
        Draw.rect(g, 6, y, 18, 18, 3, showHelp ? Theme.ACCENT : (hq ? 0xE02A2F3A : 0xD01B1E25));
        g.icon("help", 9, y + 3, 12, 0xFFFFFFFF);
        boolean he = Draw.inside(mx, my, 28, y, 18, 18);
        Draw.rect(g, 28, y, 18, 18, 3, showHidden ? Theme.ACCENT : (he ? 0xE02A2F3A : 0xD01B1E25));
        g.icon("eye", 31, y + 3, 12, 0xFFFFFFFF);

        if (showHelp) {
            int lineH = 11;
            int w = 0;
            for (String k : HELP) w = Math.max(w, Gfx.textWidth(I18n.translate(k)));
            int ph = HELP.length * lineH + 10, pw = w + 16;
            int px = 6, py = y - 6 - ph;
            Draw.panel(g, px, py, pw, ph, 4, 0xF0111318, Theme.PANEL_BORDER);
            for (int i = 0; i < HELP.length; i++) {
                g.text(I18n.translate(HELP[i]), px + 8, py + 6 + i * lineH, Theme.TEXT, false);
            }
        }
    }

    private static Item topAt(List<Item> items, double mx, double my) {
        for (int i = items.size() - 1; i >= 0; i--) {
            HudRenderer.Placed p = items.get(i).placed();
            if (Draw.inside(mx, my, p.x(), p.y(), p.w(), p.h())) return items.get(i);
        }
        return null;
    }

    private static Item find(List<Item> items, HudModule m) {
        for (Item it : items) if (it.placed().module() == m) return it;
        return null;
    }

    // ---------- zdarzenia ----------

    @Override
    protected boolean onClick(double mx, double my, int button) {
        int y = helpY();
        if (Draw.inside(mx, my, 6, y, 18, 18)) {
            showHelp = !showHelp;
            return true;
        }
        if (Draw.inside(mx, my, 28, y, 18, 18)) {
            showHidden = !showHidden;
            return true;
        }
        if (button == 0) {
            int ry = rowY();
            if (Draw.inside(mx, my, buttonX(), ry, BUTTON_W, BUTTON_H)) {
                open(new ModsScreen());
                return true;
            }
            if (Draw.inside(mx, my, leftSquareX(), ry, SQUARE, SQUARE)) {
                open(new WaypointsScreen(this));
                return true;
            }
            if (Draw.inside(mx, my, rightSquareX(), ry, SQUARE, SQUARE)) {
                open(new SettingsScreen(Modules.GENERAL, this));
                return true;
            }
        }
        Item it = topAt(items(), mx, my);
        if (it != null) {
            HudModule m = it.placed().module();
            if (button == 1) {
                open(new SettingsScreen(m, this));
            } else if (!it.enabled()) {
                m.setEnabled(true);
            } else {
                dragging = m;
                offX = (int) mx - it.placed().x();
                offY = (int) my - it.placed().y();
            }
            return true;
        }
        return false;
    }

    @Override
    protected boolean onDrag(double mx, double my, int button) {
        if (dragging == null) return false;
        HudRenderer.Placed p = HudRenderer.place(dragging, width, height, true);
        int x = (int) mx - offX;
        int y = (int) my - offY;
        snapX = Math.abs(x + p.w() / 2 - width / 2) <= SNAP;
        snapY = Math.abs(y + p.h() / 2 - height / 2) <= SNAP;
        if (snapX) x = width / 2 - p.w() / 2;
        if (snapY) y = height / 2 - p.h() / 2;
        HudRenderer.moveTo(dragging, x, y, p.w(), p.h(), width, height);
        return true;
    }

    @Override
    protected boolean onRelease(double mx, double my, int button) {
        if (dragging != null) {
            dragging = null;
            snapX = snapY = false;
            return true;
        }
        return false;
    }

    @Override
    protected boolean onScroll(double mx, double my, double amount) {
        Item it = topAt(items(), mx, my);
        if (it == null || !it.enabled()) return false;
        HudModule m = it.placed().module();
        m.scale.set(m.scale.get() + (amount > 0 ? 0.05 : -0.05));
        return true;
    }

    @Override
    protected boolean onKey(int key, int mods) {
        if (Compat.matches(PvpHudClient.menuKey, key)) {
            close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            open(parent);
            return true;
        }
        return false;
    }

    @Override
    protected void onClosed() {
        Config.save();
    }
}
