package pl.pvphud.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_310;
import pl.pvphud.Projection;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;

public final class HudRenderer {
   private HudRenderer() {
   }

   public static HudRenderer.Placed place(HudModule m, int screenW, int screenH, boolean preview) {
      m.prepare(preview);
      float s = m.scale.f();
      int w = Math.round(m.width(preview) * s);
      int h = Math.round(m.height(preview) * s);
      int x = fromAnchor(m.anchorX(), m.offsetX(), w, screenW);
      int y = fromAnchor(m.anchorY(), m.offsetY(), h, screenH);
      x = Math.max(0, Math.min(screenW - w, x));
      y = Math.max(0, Math.min(screenH - h, y));
      return new HudRenderer.Placed(m, x, y, w, h);
   }

   private static int fromAnchor(int anchor, int offset, int size, int screen) {
      return switch (anchor) {
         case 0 -> offset;
         case 2 -> screen - size - offset;
         default -> (screen - size) / 2 + offset;
      };
   }

   public static void moveTo(HudModule m, int x, int y, int w, int h, int screenW, int screenH) {
      x = Math.max(0, Math.min(screenW - w, x));
      y = Math.max(0, Math.min(screenH - h, y));
      int ax = anchorFor(x + w / 2, screenW);
      int ay = anchorFor(y + h / 2, screenH);
      m.setPosition(ax, toOffset(ax, x, w, screenW), ay, toOffset(ay, y, h, screenH));
   }

   private static int anchorFor(int center, int screen) {
      if (center < screen / 3) {
         return 0;
      } else {
         return center > screen * 2 / 3 ? 2 : 1;
      }
   }

   private static int toOffset(int anchor, int pos, int size, int screen) {
      return switch (anchor) {
         case 0 -> pos;
         case 2 -> screen - size - pos;
         default -> pos - (screen - size) / 2;
      };
   }

   public static void draw(Gfx g, HudRenderer.Placed p, boolean preview) {
      g.push();
      g.translate(p.x(), p.y());
      g.scale(p.module().scale.f());
      p.module().render(g, preview);
      g.pop();
   }

   public static List<HudRenderer.Placed> layout(int screenW, int screenH, boolean preview) {
      List<HudRenderer.Placed> list = new ArrayList<>();

      for (Module m : Modules.ALL) {
         if (m instanceof HudModule hm && hm.hudShown()) {
            HudRenderer.Placed p = place(hm, screenW, screenH, preview);
            if (hm.visible(preview)) {
               list.add(p);
            }
         }
      }

      return list;
   }

   public static void renderGame(Gfx g) {
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null && !(client.field_1755 instanceof EditorScreen)) {
         if (!client.method_53526().method_53536()) {
            Draw.frame();
            Modules.OPTIMIZATION.frame();
            if (Projection.useCamera) {
               Compat.updateProjectionFromCamera();
            }

            Modules.WAYPOINTS.render(g);
            Modules.CROSSHAIR.render(g);

            for (HudRenderer.Placed p : layout(g.width(), g.height(), false)) {
               draw(g, p, false);
            }
         }
      }
   }

   public record Placed(HudModule module, int x, int y, int w, int h) {
   }
}
