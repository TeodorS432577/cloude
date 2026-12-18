package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import pl.pvphud.Projection;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.gui.WaypointsScreen;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.ActionSetting;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;
import pl.pvphud.waypoint.Waypoint;
import pl.pvphud.waypoint.Waypoints;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Znaczniki w świecie z nazwą i odległością; lista pod klawiszem N, dodawanie pod B. */
public class WaypointsModule extends Module {
    private final ActionSetting manage = add(new ActionSetting("manage_waypoints", Section.GENERAL,
            () -> Text.translatable("pvphud.waypoints.open", Waypoints.current().size()),
            () -> BaseScreen.open(new WaypointsScreen(MinecraftClient.getInstance().currentScreen))));
    private final BoolSetting names = add(new BoolSetting("waypoint_names", Section.GENERAL, true));
    private final BoolSetting distance = add(new BoolSetting("waypoint_distance", Section.GENERAL, true));
    private final SliderSetting maxDistance = add(new SliderSetting("waypoint_max_distance", Section.GENERAL, 100, 10000, 100, 10000,
            v -> v >= 10000 ? I18n.translate("pvphud.unlimited") : Math.round(v) + " m"));
    private final BoolSetting deathPoint = add(new BoolSetting("death_waypoint", Section.GENERAL, true));
    private final BoolSetting outline = add(new BoolSetting("waypoint_outline", Section.GENERAL, true));
    private final SliderSetting outlineWidth = add(new SliderSetting("outline_width", Section.STYLE, 1, 6, 1, 2, v -> Math.round(v) + " px"));
    private final ChoiceSetting style = add(new ChoiceSetting("waypoint_style", Section.STYLE, 0, "box", "diamond"));
    private final SliderSetting markerScale = add(new SliderSetting("scale", Section.STYLE, 0.5, 2.5, 0.05, 1.25, SliderSetting::times));
    private final SliderSetting opacity = add(new SliderSetting("background_opacity", Section.STYLE, 0, 100, 5, 55, SliderSetting::percent));

    private boolean wasDead;

    public WaypointsModule() {
        super("waypoints", Category.HUD, Items.BEACON, true);
    }

    /** Dodaje waypoint w miejscu gracza (klawisz B). */
    public void addHere(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        String name = I18n.translate("pvphud.waypoint.default_name", Waypoints.current().size() + 1);
        Waypoint w = Waypoints.add(name, p.getBlockX(), p.getBlockY(), p.getBlockZ(), Waypoints.nextColor(), false);
        Compat.actionBar(Text.translatable("pvphud.waypoint.added", w.name, w.x, w.y, w.z));
    }

    @Override
    public void tick(MinecraftClient client) {
        boolean dead = client.currentScreen instanceof DeathScreen && client.player != null;
        if (dead && !wasDead && deathPoint.on()) {
            ClientPlayerEntity p = client.player;
            Waypoints.current().removeIf(w -> w.death);
            Waypoints.add(I18n.translate("pvphud.waypoint.death"), p.getBlockX(), p.getBlockY(), p.getBlockZ(), 0xFF5555, true);
        }
        wasDead = dead;
    }

    public void render(Gfx g) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!isEnabled() || c.player == null) return;
        String dim = Waypoints.dimension();
        double px = c.player.getX(), py = c.player.getEyeY(), pz = c.player.getZ();

        List<Waypoint> list = new ArrayList<>();
        for (Waypoint w : Waypoints.current()) {
            double d = w.distanceTo(px, py, pz);
            if (w.visible && dim.equals(w.dimension) && (maxDistance.get() >= 10000 || d <= maxDistance.get())) {
                list.add(w);
            }
        }
        list.sort(Comparator.comparingDouble((Waypoint w) -> -w.distanceTo(px, py, pz)));

        // obramowanie bloku waypointa (kontur sześcianu w kolorze waypointa)
        if (outline.on()) {
            for (Waypoint w : list) {
                if (w.distanceTo(px, py, pz) <= 256) blockOutline(g, w, 0xFF000000 | w.color, outlineWidth.i());
            }
        }
        list.removeIf(w -> w.distanceTo(px, py, pz) < 3);

        float s = markerScale.f();
        int alpha = (int) Math.round(opacity.get() / 100.0 * 255) << 24;
        for (Waypoint w : list) {
            float[] pos = Projection.toScreen(w.x + 0.5, w.y + 1.0, w.z + 0.5, g.width(), g.height());
            if (pos == null) continue;
            g.push();
            g.translate(pos[0], pos[1]);
            g.scale(s);
            int color = 0xFF000000 | w.color;
            String label = label(w, w.distanceTo(px, py, pz));
            if (style.is("box")) {
                // ramka w kolorze waypointa z nazwą i odległością, jak w klientach PvP
                if (label.isEmpty()) label = w.name;
                int tw = Gfx.textWidth(label);
                int bw = tw + 10, bh = 14;
                g.fill(-bw / 2, -bh / 2, bw - bw / 2, bh - bh / 2, alpha);
                Draw.outline(g, -bw / 2, -bh / 2, bw, bh, color);
                g.text(label, -tw / 2, -bh / 2 + 3, 0xFFFFFFFF, true);
            } else {
                diamond(g, color);
                if (!label.isEmpty()) {
                    int tw = Gfx.textWidth(label);
                    Draw.rect(g, -tw / 2 - 4, -21, tw + 8, 12, 3, alpha);
                    g.text(label, -tw / 2, -19, 0xFFFFFFFF, true);
                }
            }
            g.pop();
        }
    }

    private String label(Waypoint w, double dist) {
        StringBuilder sb = new StringBuilder();
        if (names.on()) sb.append(w.name);
        if (distance.on()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append('[').append(Math.round(dist)).append("m]");
        }
        return sb.toString();
    }

    /** 12 krawędzi bloku rzutowanych na ekran; krawędzie za kamerą są pomijane. */
    private static void blockOutline(Gfx g, Waypoint w, int color, int width) {
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            c[i] = Projection.toScreen(w.x + (i & 1), w.y + (i >> 1 & 1), w.z + (i >> 2 & 1), g.width(), g.height());
        }
        int[][] edges = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        int shadow = 0x90000000;
        for (int pass = 0; pass < 2; pass++) {
            for (int[] e : edges) {
                float[] a = c[e[0]], b = c[e[1]];
                if (a == null || b == null) continue;
                if (pass == 0) Draw.line(g, a[0], a[1], b[0], b[1], width + 2, shadow);
                else Draw.line(g, a[0], a[1], b[0], b[1], width, color);
            }
        }
    }

    /** Romb 9x9 z ciemnym obrysem, środek w (0, 0). */
    private static void diamond(Gfx g, int color) {
        for (int i = -5; i <= 5; i++) {
            int half = 5 - Math.abs(i);
            g.fill(-half, i, half + 1, i + 1, 0xC0000000);
        }
        for (int i = -4; i <= 4; i++) {
            int half = 4 - Math.abs(i);
            g.fill(-half, i, half + 1, i + 1, color);
        }
        g.fill(0, -2, 1, 3, 0x60FFFFFF);
    }

    public boolean showOnMinimap() {
        return isEnabled();
    }
}
