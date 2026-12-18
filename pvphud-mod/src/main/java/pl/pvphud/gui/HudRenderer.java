package pl.pvphud.gui;

import net.minecraft.client.MinecraftClient;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;

import java.util.ArrayList;
import java.util.List;

/** Rozmieszcza i rysuje moduły HUD. */
public final class HudRenderer {
    public record Placed(HudModule module, int x, int y, int w, int h) {
    }

    private HudRenderer() {
    }

    public static Placed place(HudModule m, int screenW, int screenH, boolean preview) {
        m.prepare(preview);
        float s = m.scale.f();
        int w = Math.round(m.width(preview) * s);
        int h = Math.round(m.height(preview) * s);
        int x = fromAnchor(m.anchorX(), m.offsetX(), w, screenW);
        int y = fromAnchor(m.anchorY(), m.offsetY(), h, screenH);
        x = Math.max(0, Math.min(screenW - w, x));
        y = Math.max(0, Math.min(screenH - h, y));
        return new Placed(m, x, y, w, h);
    }

    private static int fromAnchor(int anchor, int offset, int size, int screen) {
        return switch (anchor) {
            case 0 -> offset;
            case 2 -> screen - size - offset;
            default -> (screen - size) / 2 + offset;
        };
    }

    /** Ustawia moduł tak, by jego lewy górny róg był w (x, y); kotwica = najbliższa krawędź (albo środek). */
    public static void moveTo(HudModule m, int x, int y, int w, int h, int screenW, int screenH) {
        x = Math.max(0, Math.min(screenW - w, x));
        y = Math.max(0, Math.min(screenH - h, y));
        int ax = anchorFor(x + w / 2, screenW), ay = anchorFor(y + h / 2, screenH);
        m.setPosition(ax, toOffset(ax, x, w, screenW), ay, toOffset(ay, y, h, screenH));
    }

    private static int anchorFor(int center, int screen) {
        if (center < screen / 3) return 0;
        if (center > screen * 2 / 3) return 2;
        return 1;
    }

    private static int toOffset(int anchor, int pos, int size, int screen) {
        return switch (anchor) {
            case 0 -> pos;
            case 2 -> screen - size - pos;
            default -> pos - (screen - size) / 2;
        };
    }

    public static void draw(Gfx g, Placed p, boolean preview) {
        g.push();
        g.translate(p.x(), p.y());
        g.scale(p.module().scale.f());
        p.module().render(g, preview);
        g.pop();
    }

    /** Wszystkie włączone moduły HUD (w edytorze także te, które teraz nie mają czego pokazać). */
    public static List<Placed> layout(int screenW, int screenH, boolean preview) {
        List<Placed> list = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (m instanceof HudModule hm && hm.isEnabled()) {
                Placed p = place(hm, screenW, screenH, preview);
                if (hm.visible(preview)) list.add(p);
            }
        }
        return list;
    }

    /** HUD w trakcie gry. */
    public static void renderGame(Gfx g) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen instanceof EditorScreen) return;
        if (client.getDebugHud().shouldShowDebugHud()) return;
        Draw.frame();
        if (pl.pvphud.Projection.useCamera) pl.pvphud.compat.Compat.updateProjectionFromCamera();
        Modules.WAYPOINTS.render(g);
        Modules.CROSSHAIR.render(g);
        for (Placed p : layout(g.width(), g.height(), false)) draw(g, p, false);
    }
}
