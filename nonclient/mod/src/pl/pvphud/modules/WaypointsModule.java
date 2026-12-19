package pl.pvphud.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_418;
import net.minecraft.class_746;
import pl.pvphud.Projection;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.gui.WaypointsScreen;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;
import pl.pvphud.setting.ActionSetting;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;
import pl.pvphud.waypoint.Waypoint;
import pl.pvphud.waypoint.Waypoints;

public class WaypointsModule extends StatusModule {
   private final ActionSetting manage = this.add(
      new ActionSetting(
         "manage_waypoints",
         Setting.Section.GENERAL,
         () -> class_2561.method_43469("pvphud.waypoints.open", new Object[]{Waypoints.current().size()}),
         () -> BaseScreen.open(new WaypointsScreen(class_310.method_1551().field_1755))
      )
   );
   private final BoolSetting names = this.add(new BoolSetting("waypoint_names", Setting.Section.GENERAL, true));
   private final BoolSetting distance = this.add(new BoolSetting("waypoint_distance", Setting.Section.GENERAL, true));
   private final SliderSetting maxDistance = this.add(
      new SliderSetting(
         "waypoint_max_distance",
         Setting.Section.GENERAL,
         100.0,
         10000.0,
         100.0,
         10000.0,
         v -> v >= 10000.0 ? class_1074.method_4662("pvphud.unlimited", new Object[0]) : Math.round(v) + " m"
      )
   );
   private final BoolSetting deathPoint = this.add(new BoolSetting("death_waypoint", Setting.Section.GENERAL, true));
   private final ChoiceSetting style = this.add(new ChoiceSetting("waypoint_style", Setting.Section.STYLE, 0, "box", "diamond"));
   private final SliderSetting markerScale = this.add(new SliderSetting("marker_scale", Setting.Section.STYLE, 0.5, 2.5, 0.05, 1.25, SliderSetting::times));
   private final SliderSetting opacity = this.add(new SliderSetting("marker_opacity", Setting.Section.STYLE, 0.0, 100.0, 5.0, 55.0, SliderSetting::percent));
   private boolean wasDead;

   public WaypointsModule() {
      super("waypoints", Category.HUD, class_1802.field_8668, true, rightColumn(1), true);
   }

   @Override
   protected String status(boolean preview) {
      class_310 c = class_310.method_1551();
      Waypoint best = null;
      double bestDist = Double.MAX_VALUE;
      if (c.field_1724 != null && c.field_1687 != null) {
         String dim = Waypoints.dimension();
         double px = c.field_1724.method_23317();
         double py = c.field_1724.method_23318();
         double pz = c.field_1724.method_23321();

         for (Waypoint w : Waypoints.current()) {
            if (w.visible && dim.equals(w.dimension)) {
               double d = w.distanceTo(px, py, pz);
               if (d < bestDist) {
                  bestDist = d;
                  best = w;
               }
            }
         }
      }

      if (best != null) {
         return class_1074.method_4662("pvphud.hud.waypoint", new Object[]{best.name, Math.round(bestDist)});
      } else {
         return preview
            ? class_1074.method_4662("pvphud.hud.waypoint", new Object[]{class_1074.method_4662("pvphud.waypoint.default_name", new Object[]{1}), 120})
            : null;
      }
   }

   public void addHere(class_310 client) {
      class_746 p = client.field_1724;
      if (p != null) {
         String name = class_1074.method_4662("pvphud.waypoint.default_name", new Object[]{Waypoints.current().size() + 1});
         Waypoint w = Waypoints.add(name, p.method_31477(), p.method_31478(), p.method_31479(), Waypoints.nextColor(), false);
         Compat.actionBar(class_2561.method_43469("pvphud.waypoint.added", new Object[]{w.name, w.x, w.y, w.z}));
      }
   }

   @Override
   public void tick(class_310 client) {
      boolean dead = client.field_1755 instanceof class_418 && client.field_1724 != null;
      if (dead && !this.wasDead && this.deathPoint.on()) {
         class_746 p = client.field_1724;
         Waypoints.current().removeIf(w -> w.death);
         Waypoints.add(class_1074.method_4662("pvphud.waypoint.death", new Object[0]), p.method_31477(), p.method_31478(), p.method_31479(), 16733525, true);
      }

      this.wasDead = dead;
   }

   public void render(Gfx g) {
      class_310 c = class_310.method_1551();
      if (this.isEnabled() && c.field_1724 != null) {
         String dim = Waypoints.dimension();
         double px = c.field_1724.method_23317();
         double py = c.field_1724.method_23320();
         double pz = c.field_1724.method_23321();
         List<Waypoint> list = new ArrayList<>();

         for (Waypoint w : Waypoints.current()) {
            double d = w.distanceTo(px, py, pz);
            if (w.visible && dim.equals(w.dimension) && d >= 3.0 && (this.maxDistance.get() >= 10000.0 || d <= this.maxDistance.get())) {
               list.add(w);
            }
         }

         list.sort(Comparator.comparingDouble(wx -> -wx.distanceTo(px, py, pz)));
         float s = this.markerScale.f();
         int alpha = (int)Math.round(this.opacity.get() / 100.0 * 255.0) << 24;

         for (Waypoint wx : list) {
            float[] pos = Projection.toScreen(wx.x + 0.5, wx.y + 1.0, wx.z + 0.5, g.width(), g.height());
            if (pos != null) {
               g.push();
               g.translate(pos[0], pos[1]);
               g.scale(s);
               int color = 0xFF000000 | wx.color;
               String label = this.label(wx, wx.distanceTo(px, py, pz));
               if (this.style.is("box")) {
                  if (label.isEmpty()) {
                     label = wx.name;
                  }

                  int tw = Gfx.textWidth(label);
                  int bw = tw + 10;
                  int bh = 14;
                  g.fill(-bw / 2, -bh / 2, bw - bw / 2, bh - bh / 2, alpha);
                  Draw.outline(g, -bw / 2, -bh / 2, bw, bh, color);
                  g.text(label, -tw / 2, -bh / 2 + 3, -1, true);
               } else {
                  diamond(g, color);
                  if (!label.isEmpty()) {
                     int tw = Gfx.textWidth(label);
                     Draw.rect(g, -tw / 2 - 4, -21, tw + 8, 12, 3, alpha);
                     g.text(label, -tw / 2, -19, -1, true);
                  }
               }

               g.pop();
            }
         }
      }
   }

   private String label(Waypoint w, double dist) {
      StringBuilder sb = new StringBuilder();
      if (this.names.on()) {
         sb.append(w.name);
      }

      if (this.distance.on()) {
         if (!sb.isEmpty()) {
            sb.append(' ');
         }

         sb.append('[').append(Math.round(dist)).append("m]");
      }

      return sb.toString();
   }

   private static void diamond(Gfx g, int color) {
      for (int i = -5; i <= 5; i++) {
         int half = 5 - Math.abs(i);
         g.fill(-half, i, half + 1, i + 1, -1073741824);
      }

      for (int i = -4; i <= 4; i++) {
         int half = 4 - Math.abs(i);
         g.fill(-half, i, half + 1, i + 1, color);
      }

      g.fill(0, -2, 1, 3, 1627389951);
   }

   public boolean showOnMinimap() {
      return this.isEnabled();
   }
}
