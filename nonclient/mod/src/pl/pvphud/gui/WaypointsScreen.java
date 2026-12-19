package pl.pvphud.gui;

import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_437;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Modules;
import pl.pvphud.waypoint.Waypoint;
import pl.pvphud.waypoint.Waypoints;

public class WaypointsScreen extends BaseScreen {
   private static final int HEADER = 34;
   private static final int FOOTER = 28;
   private static final int ROW = 26;
   private static final class_1799 ICON = new class_1799(class_1802.field_8668);
   private final class_437 parent;
   private double scroll;
   private double targetScroll;
   private Waypoint editing;
   private TextField field;
   private int px;
   private int py;
   private int pw;
   private int ph;
   private int cx;
   private int cy;
   private int cw;
   private int ch;
   private MenuFrame frame;

   public WaypointsScreen(class_437 parent) {
      super(class_2561.method_43471("pvphud.module.waypoints"));
      this.parent = parent;
   }

   @Override
   protected boolean blurBackground() {
      return MenuFrame.blur();
   }

   protected void method_25426() {
      this.frame = new MenuFrame(this.field_22789, this.field_22790);
      this.pw = this.frame.w;
      this.px = this.frame.x;
      this.py = this.frame.bodyY() - 2;
      this.ph = this.frame.y + this.frame.h - this.py;
      this.cx = this.px + 10;
      this.cy = this.py + 34 + 6;
      this.cw = this.pw - 20;
      this.ch = this.ph - 34 - 6 - 28;
   }

   private List<Waypoint> list() {
      return Waypoints.current();
   }

   private double maxScroll() {
      return Math.max(0, this.list().size() * 26 - this.ch);
   }

   private int addX() {
      return this.px + this.pw - 10 - 86;
   }

   @Override
   protected void draw(Gfx g, int mx, int my, float delta) {
      Draw.frame();
      this.scroll = this.scroll + (this.targetScroll - this.scroll) * 0.4;
      if (Math.abs(this.scroll - this.targetScroll) < 0.5) {
         this.scroll = this.targetScroll;
      }

      this.frame.draw(g, 2, mx, my);
      g.icon("waypoints", this.px + 10, this.py + 9, 16, -1);
      g.text(this.field_22785.method_27661().method_27692(class_124.field_1067), this.px + 30, this.py + 8, -1, false);
      String world = Waypoints.worldKey().replaceFirst("^sp:", "").replaceFirst("^mp:", "");
      g.push();
      g.translate(this.px + 30, this.py + 20);
      g.scale(0.75F);
      g.text(Gfx.trim(world, (int)((this.addX() - this.px - 60) / 0.75F)), 0, 0, -4735544, false);
      g.pop();
      Draw.button(
         g, this.addX(), this.py + 9, 86, 16, class_2561.method_43471("pvphud.waypoints.add_here"), Draw.inside(mx, my, this.addX(), this.py + 9, 86, 16), true
      );
      g.fill(this.px + 1, this.py + 34, this.px + this.pw - 1, this.py + 34 + 1, -14012872);
      class_310 c = class_310.method_1551();
      String dim = Waypoints.dimension();
      List<Waypoint> list = this.list();
      g.scissor(this.cx, this.cy, this.cx + this.cw, this.cy + this.ch);
      if (list.isEmpty()) {
         Draw.centered(g, class_1074.method_4662("pvphud.waypoints.empty", new Object[0]), this.cx + this.cw / 2, this.cy + this.ch / 2 - 10, -4735544, false);
         Draw.centered(
            g, class_1074.method_4662("pvphud.waypoints.empty_hint", new Object[0]), this.cx + this.cw / 2, this.cy + this.ch / 2 + 2, -8551279, false
         );
      }

      for (int i = 0; i < list.size(); i++) {
         Waypoint w = list.get(i);
         int y = this.cy + i * 26 - (int)Math.round(this.scroll);
         if (y + 26 >= this.cy && y <= this.cy + this.ch) {
            boolean hover = Draw.inside(mx, my, this.cx, y, this.cw, 24) && Draw.inside(mx, my, this.cx, this.cy, this.cw, this.ch);
            Draw.rect(g, this.cx, y, this.cw - 6, 24, 2, hover ? -14341835 : -15000026);
            boolean hs = Draw.inside(mx, my, this.cx + 6, y + 6, 12, 12);
            Draw.rect(g, this.cx + 6, y + 6, 12, 12, 2, hs ? -1 : -16777216);
            Draw.rect(g, this.cx + 7, y + 7, 10, 10, 2, 0xFF000000 | w.color);
            int textX = this.cx + 24;
            int rightX = this.cx + this.cw - 6 - 50;
            if (w == this.editing) {
               this.field.x = textX - 2;
               this.field.y = y + 3;
               this.field.w = rightX - textX - 4;
               this.field.h = 12;
               this.field.render(g);
            } else {
               int nameColor = w.visible ? -1 : -8551279;
               g.text(Gfx.trim(w.name, rightX - textX - 6), textX, y + 4, nameColor, false);
            }

            StringBuilder info = new StringBuilder(w.x + ", " + w.y + ", " + w.z);
            if (!dim.equals(w.dimension)) {
               info.append("  •  ").append(dimName(w.dimension));
            } else if (c.field_1724 != null) {
               info.append("  •  ")
                  .append(Math.round(w.distanceTo(c.field_1724.method_23317(), c.field_1724.method_23318(), c.field_1724.method_23321())))
                  .append(" m");
            }

            g.push();
            g.translate(textX, y + 15);
            g.scale(0.75F);
            g.text(info.toString(), 0, 0, -4735544, false);
            g.pop();
            Draw.toggle(g, rightX + 4, y + 7, w, w.visible);
            int delX = this.cx + this.cw - 6 - 20;
            boolean hd = Draw.inside(mx, my, delX, y + 5, 14, 14);
            Draw.rect(g, delX, y + 5, 14, 14, 2, hd ? -2538678 : -14276043);
            Draw.centered(g, "×", delX + 7, y + 8, -1, false);
         }
      }

      g.noScissor();
      if (this.maxScroll() > 0.0) {
         int total = list.size() * 26;
         int barH = Math.max(20, this.ch * this.ch / total);
         int barY = this.cy + (int)Math.round((this.ch - barH) * (this.scroll / this.maxScroll()));
         Draw.rect(g, this.cx + this.cw - 3, this.cy, 3, this.ch, 1, 822083583);
         Draw.rect(g, this.cx + this.cw - 3, barY, 3, barH, 1, Theme.ACCENT);
      }

      int fy = this.py + this.ph - 28;
      g.fill(this.px + 1, fy, this.px + this.pw - 1, fy + 1, -14012872);
      g.text(Gfx.trim(class_1074.method_4662("pvphud.waypoints.hint", new Object[0]), this.pw - 100), this.px + 12, fy + 10, -8551279, false);
      Draw.button(
         g, this.px + this.pw - 70, fy + 6, 60, 16, class_2561.method_43471("gui.done"), Draw.inside(mx, my, this.px + this.pw - 70, fy + 6, 60, 16), false
      );
   }

   private static String dimName(String id) {
      return switch (id) {
         case "minecraft:overworld" -> class_1074.method_4662("pvphud.dim.overworld", new Object[0]);
         case "minecraft:the_nether" -> class_1074.method_4662("pvphud.dim.nether", new Object[0]);
         case "minecraft:the_end" -> class_1074.method_4662("pvphud.dim.end", new Object[0]);
         default -> id;
      };
   }

   private void commitEdit() {
      if (this.editing != null) {
         String t = this.field.text().trim();
         if (!t.isEmpty()) {
            this.editing.name = t;
         }

         this.editing = null;
         this.field = null;
         Waypoints.save();
      }
   }

   @Override
   protected boolean onClick(double mx, double my, int button) {
      if (this.editing != null && !Draw.inside(mx, my, this.field.x, this.field.y, this.field.w, this.field.h)) {
         this.commitEdit();
      }

      if (this.frame.click(mx, my, 2, this)) {
         return true;
      } else if (Draw.inside(mx, my, this.addX(), this.py + 9, 86, 16)) {
         Modules.WAYPOINTS.addHere(class_310.method_1551());
         this.targetScroll = this.maxScroll();
         return true;
      } else if (Draw.inside(mx, my, this.px + this.pw - 70, this.py + this.ph - 28 + 6, 60, 16)) {
         this.back();
         return true;
      } else if (!Draw.inside(mx, my, this.cx, this.cy, this.cw, this.ch)) {
         return false;
      } else {
         List<Waypoint> list = this.list();

         for (int i = 0; i < list.size(); i++) {
            Waypoint w = list.get(i);
            int y = this.cy + i * 26 - (int)Math.round(this.scroll);
            if (Draw.inside(mx, my, this.cx, y, this.cw, 24)) {
               int rightX = this.cx + this.cw - 6 - 50;
               if (Draw.inside(mx, my, this.cx + 6, y + 6, 12, 12)) {
                  int idx = 0;

                  for (int k = 0; k < Waypoints.COLORS.length; k++) {
                     if (Waypoints.COLORS[k] == w.color) {
                        idx = k;
                     }
                  }

                  w.color = Waypoints.COLORS[(idx + (button == 1 ? Waypoints.COLORS.length - 1 : 1)) % Waypoints.COLORS.length];
                  Waypoints.save();
               } else if (Draw.inside(mx, my, rightX + 4, y + 5, 22, 14)) {
                  w.visible = !w.visible;
                  Waypoints.save();
               } else if (Draw.inside(mx, my, this.cx + this.cw - 26, y + 5, 14, 14)) {
                  Waypoints.remove(w);
                  this.targetScroll = Math.min(this.targetScroll, this.maxScroll());
               } else if (w != this.editing) {
                  this.editing = w;
                  this.field = new TextField(w.name, 32);
               }

               return true;
            }
         }

         return false;
      }
   }

   @Override
   protected boolean onScroll(double mx, double my, double amount) {
      this.targetScroll = Math.max(0.0, Math.min(this.maxScroll(), this.targetScroll - amount * 20.0));
      return true;
   }

   @Override
   protected boolean onKey(int key, int mods) {
      if (this.editing != null) {
         if (key == 257 || key == 335) {
            this.commitEdit();
            return true;
         } else if (key == 256) {
            this.editing = null;
            this.field = null;
            return true;
         } else {
            if (!this.field.key(key, mods)) {
            }

            return true;
         }
      } else if (key == 256) {
         this.back();
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean onChar(char c) {
      return this.editing != null && this.field.type(c);
   }

   private void back() {
      this.commitEdit();
      open(this.parent);
   }

   @Override
   protected void onClosed() {
      this.commitEdit();
      Waypoints.save();
   }
}
