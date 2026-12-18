package pl.pvphud.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Modules;
import pl.pvphud.waypoint.Waypoint;
import pl.pvphud.waypoint.Waypoints;

import java.util.List;

/** Lista waypointów obecnego świata: dodawanie, zmiana nazwy i koloru, ukrywanie, usuwanie. */
public class WaypointsScreen extends BaseScreen {
    private static final int HEADER = 34;
    private static final int FOOTER = 28;
    private static final int ROW = 26;
    private static final ItemStack ICON = new ItemStack(Items.BEACON);

    private final Screen parent;
    private double scroll, targetScroll;
    private Waypoint editing;
    private TextField field;

    private int px, py, pw, ph, cx, cy, cw, ch;

    public WaypointsScreen(Screen parent) {
        super(Text.translatable("pvphud.module.waypoints"));
        this.parent = parent;
    }

    @Override
    protected boolean blurBackground() {
        return true;
    }

    @Override
    protected void init() {
        pw = Math.min(width - 20, 380);
        ph = Math.min(height - 20, 290);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + 10;
        cy = py + HEADER + 6;
        cw = pw - 20;
        ch = ph - HEADER - 6 - FOOTER;
    }

    private List<Waypoint> list() {
        return Waypoints.current();
    }

    private double maxScroll() {
        return Math.max(0, list().size() * ROW - ch);
    }

    private int addX() {
        return px + pw - 10 - 86;
    }

    @Override
    protected void draw(Gfx g, int mx, int my, float delta) {
        Draw.frame();
        scroll += (targetScroll - scroll) * 0.4;
        if (Math.abs(scroll - targetScroll) < 0.5) scroll = targetScroll;

        Draw.panel(g, px, py, pw, ph, 6, Theme.PANEL, Theme.PANEL_BORDER);
        boolean hb = Draw.inside(mx, my, px + 8, py + 9, 16, 16);
        Draw.rect(g, px + 8, py + 9, 16, 16, 3, hb ? Theme.BUTTON_HOVER : Theme.BUTTON);
        Draw.centered(g, "‹", px + 16, py + 13, Theme.TEXT, false);
        g.item(ICON, px + 30, py + 9);
        g.text(title.copy().formatted(Formatting.BOLD), px + 50, py + 8, Theme.TEXT, false);
        String world = Waypoints.worldKey().replaceFirst("^sp:", "").replaceFirst("^mp:", "");
        g.push();
        g.translate(px + 50, py + 20);
        g.scale(0.75f);
        g.text(Gfx.trim(world, (int) ((addX() - px - 60) / 0.75f)), 0, 0, Theme.TEXT_DIM, false);
        g.pop();
        Draw.button(g, addX(), py + 9, 86, 16, Text.translatable("pvphud.waypoints.add_here"), Draw.inside(mx, my, addX(), py + 9, 86, 16), true);
        g.fill(px + 1, py + HEADER, px + pw - 1, py + HEADER + 1, Theme.PANEL_BORDER);

        MinecraftClient c = MinecraftClient.getInstance();
        String dim = Waypoints.dimension();
        List<Waypoint> list = list();
        g.scissor(cx, cy, cx + cw, cy + ch);
        if (list.isEmpty()) {
            Draw.centered(g, I18n.translate("pvphud.waypoints.empty"), cx + cw / 2, cy + ch / 2 - 10, Theme.TEXT_DIM, false);
            Draw.centered(g, I18n.translate("pvphud.waypoints.empty_hint"), cx + cw / 2, cy + ch / 2 + 2, Theme.TEXT_FAINT, false);
        }
        for (int i = 0; i < list.size(); i++) {
            Waypoint w = list.get(i);
            int y = cy + i * ROW - (int) Math.round(scroll);
            if (y + ROW < cy || y > cy + ch) continue;
            boolean hover = Draw.inside(mx, my, cx, y, cw, ROW - 2) && Draw.inside(mx, my, cx, cy, cw, ch);
            Draw.rect(g, cx, y, cw - 6, ROW - 2, 4, hover ? Theme.CARD_HOVER : Theme.CARD);

            boolean hs = Draw.inside(mx, my, cx + 6, y + 6, 12, 12);
            Draw.rect(g, cx + 6, y + 6, 12, 12, 3, hs ? 0xFFFFFFFF : 0xFF000000);
            Draw.rect(g, cx + 7, y + 7, 10, 10, 2, 0xFF000000 | w.color);

            int textX = cx + 24;
            int rightX = cx + cw - 6 - 50;
            if (w == editing) {
                field.x = textX - 2;
                field.y = y + 3;
                field.w = rightX - textX - 4;
                field.h = 12;
                field.render(g);
            } else {
                int nameColor = w.visible ? Theme.TEXT : Theme.TEXT_FAINT;
                g.text(Gfx.trim(w.name, rightX - textX - 6), textX, y + 4, nameColor, false);
            }
            StringBuilder info = new StringBuilder(w.x + ", " + w.y + ", " + w.z);
            if (!dim.equals(w.dimension)) {
                info.append("  •  ").append(dimName(w.dimension));
            } else if (c.player != null) {
                info.append("  •  ").append(Math.round(w.distanceTo(c.player.getX(), c.player.getY(), c.player.getZ()))).append(" m");
            }
            g.push();
            g.translate(textX, y + 15);
            g.scale(0.75f);
            g.text(info.toString(), 0, 0, Theme.TEXT_DIM, false);
            g.pop();

            Draw.toggle(g, rightX + 4, y + 7, w, w.visible);
            int delX = cx + cw - 6 - 20;
            boolean hd = Draw.inside(mx, my, delX, y + 5, 14, 14);
            Draw.rect(g, delX, y + 5, 14, 14, 3, hd ? Theme.OFF : Theme.BUTTON);
            Draw.centered(g, "×", delX + 7, y + 8, Theme.TEXT, false);
        }
        g.noScissor();

        if (maxScroll() > 0) {
            int total = list.size() * ROW;
            int barH = Math.max(20, ch * ch / total);
            int barY = cy + (int) Math.round((ch - barH) * (scroll / maxScroll()));
            Draw.rect(g, cx + cw - 3, cy, 3, ch, 1, 0x30FFFFFF);
            Draw.rect(g, cx + cw - 3, barY, 3, barH, 1, Theme.ACCENT);
        }

        int fy = py + ph - FOOTER;
        g.fill(px + 1, fy, px + pw - 1, fy + 1, Theme.PANEL_BORDER);
        g.text(Gfx.trim(I18n.translate("pvphud.waypoints.hint"), pw - 100), px + 12, fy + 10, Theme.TEXT_FAINT, false);
        Draw.button(g, px + pw - 70, fy + 6, 60, 16, Text.translatable("gui.done"), Draw.inside(mx, my, px + pw - 70, fy + 6, 60, 16), false);
    }

    private static String dimName(String id) {
        return switch (id) {
            case "minecraft:overworld" -> I18n.translate("pvphud.dim.overworld");
            case "minecraft:the_nether" -> I18n.translate("pvphud.dim.nether");
            case "minecraft:the_end" -> I18n.translate("pvphud.dim.end");
            default -> id;
        };
    }

    private void commitEdit() {
        if (editing != null) {
            String t = field.text().trim();
            if (!t.isEmpty()) editing.name = t;
            editing = null;
            field = null;
            Waypoints.save();
        }
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (editing != null && !Draw.inside(mx, my, field.x, field.y, field.w, field.h)) commitEdit();
        if (Draw.inside(mx, my, px + 8, py + 9, 16, 16)) {
            back();
            return true;
        }
        if (Draw.inside(mx, my, addX(), py + 9, 86, 16)) {
            Modules.WAYPOINTS.addHere(MinecraftClient.getInstance());
            targetScroll = maxScroll();
            return true;
        }
        if (Draw.inside(mx, my, px + pw - 70, py + ph - FOOTER + 6, 60, 16)) {
            back();
            return true;
        }
        if (!Draw.inside(mx, my, cx, cy, cw, ch)) return false;
        List<Waypoint> list = list();
        for (int i = 0; i < list.size(); i++) {
            Waypoint w = list.get(i);
            int y = cy + i * ROW - (int) Math.round(scroll);
            if (!Draw.inside(mx, my, cx, y, cw, ROW - 2)) continue;
            int rightX = cx + cw - 6 - 50;
            if (Draw.inside(mx, my, cx + 6, y + 6, 12, 12)) {
                int idx = 0;
                for (int k = 0; k < Waypoints.COLORS.length; k++) if (Waypoints.COLORS[k] == w.color) idx = k;
                w.color = Waypoints.COLORS[(idx + (button == 1 ? Waypoints.COLORS.length - 1 : 1)) % Waypoints.COLORS.length];
                Waypoints.save();
            } else if (Draw.inside(mx, my, rightX + 4, y + 5, 22, 14)) {
                w.visible = !w.visible;
                Waypoints.save();
            } else if (Draw.inside(mx, my, cx + cw - 26, y + 5, 14, 14)) {
                Waypoints.remove(w);
                targetScroll = Math.min(targetScroll, maxScroll());
            } else if (w != editing) {
                editing = w;
                field = new TextField(w.name, 32);
            }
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
        if (editing != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                commitEdit();
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                editing = null;
                field = null;
                return true;
            }
            return field.key(key, mods) || true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            back();
            return true;
        }
        return false;
    }

    @Override
    protected boolean onChar(char c) {
        return editing != null && field.type(c);
    }

    private void back() {
        commitEdit();
        open(parent);
    }

    @Override
    protected void onClosed() {
        commitEdit();
        Waypoints.save();
    }
}
