package pl.pvphud.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1588;
import net.minecraft.class_1802;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_3620;
import net.minecraft.class_638;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.module.Category;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Modules;
import pl.pvphud.module.Pos;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.SliderSetting;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.waypoint.Waypoint;
import pl.pvphud.waypoint.Waypoints;

public class MinimapModule extends HudModule {
   private final SliderSetting size = (SliderSetting)this.add(
      new SliderSetting("minimap_size", Section.GENERAL, 60.0, 180.0, 4.0, 80.0, v -> Math.round(v) + " px")
   );
   private final SliderSetting range = (SliderSetting)this.add(
      new SliderSetting("minimap_range", Section.GENERAL, 16.0, 96.0, 8.0, 40.0, v -> Math.round(v) + " bl.")
   );
   private final ChoiceSetting shape = (ChoiceSetting)this.add(new ChoiceSetting("minimap_shape", Section.GENERAL, 0, new String[]{"square", "circle"}));
   private final BoolSetting coords = (BoolSetting)this.add(new BoolSetting("minimap_coords", Section.GENERAL, false));
   private final BoolSetting players = (BoolSetting)this.add(new BoolSetting("minimap_players", Section.GENERAL, true));
   private final BoolSetting mobs = (BoolSetting)this.add(new BoolSetting("minimap_mobs", Section.GENERAL, false));
   private final BoolSetting waypoints = (BoolSetting)this.add(new BoolSetting("minimap_waypoints", Section.GENERAL, true));
   private final BoolSetting north = (BoolSetting)this.add(new BoolSetting("minimap_north", Section.GENERAL, true));
   private static final int PAD = 3;
   private int[] colors = new int[0];
   private int mapRadius;
   private int centerX;
   private int centerZ;
   private String mapDimension = "";
   private int timer;

   public MinimapModule() {
      super("minimap", Category.HUD, class_1802.field_8204, false, Pos.topRight(2, 58));
   }

   public void tick(class_310 client) {
      if (this.isEnabled() && client.field_1687 != null && client.field_1724 != null) {
         if (--this.timer <= 0 || !Waypoints.dimension().equals(this.mapDimension) || this.mapRadius != this.range.i()) {
            this.timer = 4;
            this.rebuild(client.field_1687, client.field_1724);
         }
      }
   }

   private void rebuild(class_638 world, class_746 player) {
      int r = this.range.i();
      int n = 2 * r;
      int[] out = new int[n * n];
      int cx = player.method_31477();
      int cz = player.method_31479();
      boolean cave = world.method_8597().comp_643();
      int startY = player.method_31478() + 2;
      int[] heights = new int[n * n];
      class_2339 pos = new class_2339();

      for (int j = 0; j < n; j++) {
         for (int i = 0; i < n; i++) {
            int x = cx - r + i;
            int z = cz - r + j;
            if (!world.method_2935().method_12123(x >> 4, z >> 4)) {
               heights[j * n + i] = Integer.MIN_VALUE;
            } else {
               int y = cave ? caveTop(world, pos, x, startY, z) : Compat.topY(world, x, z) - 1;
               if (y != Integer.MIN_VALUE && y >= world.method_31607()) {
                  pos.method_10103(x, y, z);
                  class_2680 state = world.method_8320(pos);
                  class_3610 fluid = state.method_26227();
                  int color;
                  if (fluid.method_15767(class_3486.field_15517)) {
                     int depth = 0;

                     while (depth < 12 && world.method_8316(pos.method_10100(0, -1, 0)).method_15767(class_3486.field_15517)) {
                        depth++;
                     }

                     color = shade(class_3620.field_16019.field_16011, 1.0F - depth * 0.035F);
                  } else {
                     class_3620 mc = state.method_26205(world, pos.method_10103(x, y, z));
                     color = mc == class_3620.field_16008 ? 4210752 : mc.field_16011;
                  }

                  heights[j * n + i] = y;
                  out[j * n + i] = color;
               } else {
                  heights[j * n + i] = Integer.MIN_VALUE;
               }
            }
         }
      }

      for (int j = 0; j < n; j++) {
         for (int ix = 0; ix < n; ix++) {
            int h = heights[j * n + ix];
            if (h == Integer.MIN_VALUE) {
               out[j * n + ix] = 0;
            } else {
               int hn = j > 0 ? heights[(j - 1) * n + ix] : h;
               float f = hn != Integer.MIN_VALUE && h != hn ? (h > hn ? 1.12F : 0.82F) : 1.0F;
               out[j * n + ix] = 0xFF000000 | shade(out[j * n + ix], f);
            }
         }
      }

      this.colors = out;
      this.mapRadius = r;
      this.centerX = cx;
      this.centerZ = cz;
      this.mapDimension = Waypoints.dimension();
   }

   private static int caveTop(class_638 world, class_2339 pos, int x, int startY, int z) {
      boolean air = false;

      for (int y = startY; y > startY - 40; y--) {
         class_2680 s = world.method_8320(pos.method_10103(x, y, z));
         if (s.method_26215()) {
            air = true;
         } else if (air) {
            return y;
         }
      }

      return Integer.MIN_VALUE;
   }

   private static int shade(int rgb, float f) {
      int r = Math.min(255, Math.round((rgb >> 16 & 0xFF) * f));
      int g = Math.min(255, Math.round((rgb >> 8 & 0xFF) * f));
      int b = Math.min(255, Math.round((rgb & 0xFF) * f));
      return r << 16 | g << 8 | b;
   }

   private boolean circle() {
      return this.shape.is("circle");
   }

   public int width(boolean preview) {
      return this.size.i();
   }

   public int height(boolean preview) {
      return this.size.i() + (this.coords.on() ? 12 : 0);
   }

   public void render(Gfx g, boolean preview) {
      class_310 c = class_310.method_1551();
      int s = this.size.i();
      int inner = s - 6;
      float half = s / 2.0F;
      int frame = 0xFF000000 | this.textColor.get();
      if (this.circle()) {
         disc(g, half, half, half, this.background.on() ? this.backgroundColor() | -2147483648 : Integer.MIN_VALUE);
         disc(g, half, half, half - 1.0F, -15724010);
      } else {
         this.drawBackground(g, 0, 0, s, s);
         Draw.rect(g, 2, 2, inner + 2, inner + 2, 2, -15724010);
      }

      class_746 p = c.field_1724;
      int r = this.mapRadius;
      int n = 2 * r;
      if (p != null && this.colors.length == n * n && n > 0) {
         float pixel = (float)inner / n;
         float offX = (float)(this.centerX - p.method_23317());
         float offZ = (float)(this.centerZ - p.method_23321());
         float lim = r - 0.5F;
         g.push();
         g.translate(3.0F, 3.0F);
         g.scale(pixel);
         g.translate(offX, offZ);
         int[] col = this.colors;
         g.batch(() -> {
            for (int j = 0; j < n; j++) {
               float ry = j + 0.5F + offZ - r;
               int runStart = -1;
               int runColor = 0;

               for (int i = 0; i <= n; i++) {
                  int color = 0;
                  if (i < n) {
                     float rx = i + 0.5F + offX - r;
                     boolean in = this.circle() ? rx * rx + ry * ry <= lim * lim : Math.abs(rx) <= lim && Math.abs(ry) <= lim;
                     if (in) {
                        color = col[j * n + i];
                     }
                  }

                  if (color != runColor) {
                     if (runColor != 0) {
                        g.fill(runStart, j, i, j + 1, runColor);
                     }

                     runStart = i;
                     runColor = color;
                  }
               }
            }
         });
         g.pop();
         float scale = (float)inner / n;
         if (this.mobs.on() && c.field_1687 != null) {
            for (class_1297 e : c.field_1687.method_18112()) {
               if (e instanceof class_1588) {
                  this.dot(g, e.method_23317() - p.method_23317(), e.method_23321() - p.method_23321(), scale, half, -43691, 2, false);
               }
            }
         }

         if (this.players.on() && c.field_1687 != null) {
            for (class_742 o : c.field_1687.method_18456()) {
               if (o != p) {
                  this.dot(g, o.method_23317() - p.method_23317(), o.method_23321() - p.method_23321(), scale, half, -1, 3, false);
               }
            }
         }

         if (this.waypoints.on() && Modules.WAYPOINTS.isEnabled()) {
            String dim = Waypoints.dimension();

            for (Waypoint w : Waypoints.current()) {
               if (w.visible && dim.equals(w.dimension)) {
                  this.dot(g, w.x + 0.5 - p.method_23317(), w.z + 0.5 - p.method_23321(), scale, half, 0xFF000000 | w.color, 4, true);
               }
            }
         }

         g.push();
         g.translate(half, half);
         g.rotate(p.method_36454() + 180.0F);
         arrow(g);
         g.pop();
      } else {
         Draw.centered(g, "…", (int)half, (int)half - 4, -5592406, false);
      }

      if (this.north.on()) {
         int ny = this.circle() ? 2 : 4;
         g.text("N", Math.round(half) - Gfx.textWidth("N") / 2, ny, -43691, true);
      }

      if (!this.circle()) {
         Draw.outline(g, 2, 2, inner + 2, inner + 2, frame & 16777215 | 1342177280);
      }

      if (this.coords.on()) {
         String t = p != null ? p.method_31477() + ", " + p.method_31478() + ", " + p.method_31479() : "0, 64, 0";
         if (this.background.on() && this.backgroundOpacity.get() > 0.0) {
            Draw.rect(g, 0, s + 1, s, 11, this.rounded.on() ? 3 : 0, this.backgroundColor());
         }

         this.drawText(g, Gfx.trim(t, s - 2), Math.round(half) - Gfx.textWidth(Gfx.trim(t, s - 2)) / 2, s + 3);
      }
   }

   private void dot(Gfx g, double dx, double dz, float scale, float half, int color, int sizePx, boolean clamp) {
      float x = (float)dx * scale;
      float y = (float)dz * scale;
      float max = half - 3.0F - sizePx / 2.0F - 1.0F;
      if (this.circle()) {
         float d = (float)Math.sqrt(x * x + y * y);
         if (d > max) {
            if (!clamp) {
               return;
            }

            x = x / d * max;
            y = y / d * max;
         }
      } else if (Math.abs(x) > max || Math.abs(y) > max) {
         if (!clamp) {
            return;
         }

         x = Math.max(-max, Math.min(max, x));
         y = Math.max(-max, Math.min(max, y));
      }

      int px = Math.round(half + x - sizePx / 2.0F);
      int py = Math.round(half + y - sizePx / 2.0F);
      g.fill(px - 1, py - 1, px + sizePx + 1, py + sizePx + 1, -1073741824);
      g.fill(px, py, px + sizePx, py + sizePx, color);
   }

   private static void arrow(Gfx g) {
      for (int pass = 0; pass < 2; pass++) {
         int color = pass == 0 ? -536870912 : -1;
         int grow = pass == 0 ? 1 : 0;

         for (int row = 0; row < 7; row++) {
            int w = row < 5 ? row : 6 - row + 2;
            int y = row - 4;
            if (row >= 5) {
               g.fill(-4 - grow, y, -1, y + 1 + grow, color);
               g.fill(2, y, 5 + grow, y + 1 + grow, color);
            } else {
               g.fill(-w - grow, y - grow, w + 1 + grow, y + 1 + grow, color);
            }
         }
      }
   }

   private static void disc(Gfx g, float cx, float cy, float radius, int color) {
      int r = (int)Math.ceil(radius);

      for (int y = -r; y < r; y++) {
         float yy = y + 0.5F;
         float hw = (float)Math.sqrt(Math.max(0.0F, radius * radius - yy * yy));
         int x1 = Math.round(cx - hw);
         int x2 = Math.round(cx + hw);
         g.fill(x1, Math.round(cy) + y, x2, Math.round(cy) + y + 1, color);
      }
   }
}
