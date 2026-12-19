package pl.pvphud.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import pl.pvphud.Config;
import pl.pvphud.PvpHudClient;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;

public class EditorScreen extends BaseScreen {
   private static final int SNAP = 4;
   private static final int BUTTON_W = 100;
   private static final int BUTTON_H = 20;
   private static final int SQUARE = 20;
   private static final String[] HELP = new String[]{
      "pvphud.help.menu",
      "pvphud.help.drag",
      "pvphud.help.scroll",
      "pvphud.help.right_click",
      "pvphud.help.eye",
      "pvphud.help.zoom",
      "pvphud.help.fullbright",
      "pvphud.help.waypoint_add",
      "pvphud.help.waypoint_list"
   };
   private static boolean showHidden;
   private final class_437 parent;
   private boolean showHelp;
   private HudModule dragging;
   private int offX;
   private int offY;
   private boolean snapX;
   private boolean snapY;

   public EditorScreen(class_437 parent) {
      super(class_2561.method_43471("pvphud.editor.title"));
      this.parent = parent;
   }

   private int top() {
      return this.field_22790 / 2 - 46;
   }

   private int buttonX() {
      return this.field_22789 / 2 - 50;
   }

   private int rowY() {
      return this.top() + 60;
   }

   private int leftSquareX() {
      return this.buttonX() - 4 - 20;
   }

   private int rightSquareX() {
      return this.buttonX() + 100 + 4;
   }

   private int helpY() {
      return this.field_22790 - 6 - 18;
   }

   private List<EditorScreen.Item> items() {
      List<EditorScreen.Item> list = new ArrayList<>();

      for (HudRenderer.Placed p : HudRenderer.layout(this.field_22789, this.field_22790, true)) {
         list.add(new EditorScreen.Item(p, true));
      }

      if (showHidden) {
         for (Module m : Modules.ALL) {
            if (m instanceof HudModule hm && !hm.hudShown()) {
               HudRenderer.Placed p = HudRenderer.place(hm, this.field_22789, this.field_22790, true);
               if (hm.visible(true)) {
                  list.add(new EditorScreen.Item(p, false));
               }
            }
         }
      }

      return list;
   }

   @Override
   protected void draw(Gfx g, int mx, int my, float delta) {
      Draw.frame();
      g.fill(0, 0, this.field_22789, this.field_22790, 1342177280);
      List<EditorScreen.Item> items = this.items();
      EditorScreen.Item hovered = this.dragging == null ? topAt(items, mx, my) : null;
      if (this.dragging != null) {
         if (this.snapX) {
            g.fill(this.field_22789 / 2, 0, this.field_22789 / 2 + 1, this.field_22790, Theme.ACCENT);
         }

         if (this.snapY) {
            g.fill(0, this.field_22790 / 2, this.field_22789, this.field_22790 / 2 + 1, Theme.ACCENT);
         }
      }

      for (EditorScreen.Item it : items) {
         HudRenderer.Placed p = it.placed();
         HudRenderer.draw(g, p, true);
         if (!it.enabled()) {
            g.fill(p.x(), p.y(), p.x() + p.w(), p.y() + p.h(), -1341124074);
            Draw.centered(g, "+", p.x() + p.w() / 2, p.y() + p.h() / 2 - 4, -4735544, false);
         }

         boolean active = p.module() == this.dragging || it == hovered;
         int border = active ? Theme.ACCENT : (it.enabled() ? 1895825407 : 1090519039);
         Draw.outline(g, p.x() - 1, p.y() - 1, p.w() + 2, p.h() + 2, border);
      }

      this.drawCenter(g, mx, my);
      EditorScreen.Item label = this.dragging != null ? find(items, this.dragging) : hovered;
      if (label != null) {
         HudRenderer.Placed p = label.placed();
         String name = p.module().name().getString()
            + (
               label.enabled()
                  ? "  " + Math.round(p.module().scale.get() * 100.0) + "%"
                  : "  •  " + class_1074.method_4662("pvphud.editor.click_to_enable", new Object[0])
            );
         int lw = Gfx.textWidth(name) + 8;
         int lx = Math.max(2, Math.min(this.field_22789 - lw - 2, p.x()));
         int ly = p.y() - 14 >= 0 ? p.y() - 14 : p.y() + p.h() + 3;
         Draw.rect(g, lx, ly, lw, 12, 2, label.enabled() ? Theme.ACCENT : -12959925);
         g.text(name, lx + 4, ly + 2, -1, false);
      }

      this.drawCorner(g, mx, my);
   }

   private void drawCenter(Gfx g, int mx, int my) {
      int top = this.top();
      g.icon("logo", this.field_22789 / 2 - 20, top, 40, -1);
      int nw = Draw.spacedWidth("PVP HUD");
      Draw.spaced(g, "PVP HUD", this.field_22789 / 2 - nw / 2, top + 46, -1, true);
      int y = this.rowY();
      boolean free = this.dragging == null;
      square(g, this.leftSquareX(), y, "waypoints", free && Draw.inside(mx, my, this.leftSquareX(), y, 20, 20));
      boolean hb = free && Draw.inside(mx, my, this.buttonX(), y, 100, 20);
      Draw.rect(g, this.buttonX(), y, 100, 20, 2, hb ? -534106310 : -803529179);
      Draw.outline(g, this.buttonX(), y, 100, 20, hb ? Theme.ACCENT : -12762546);
      Draw.spacedCentered(g, class_1074.method_4662("pvphud.modules", new Object[0]), this.field_22789 / 2.0F, y + 6, 1.0F, -1);
      square(g, this.rightSquareX(), y, "general", free && Draw.inside(mx, my, this.rightSquareX(), y, 20, 20));
      String hint = class_1074.method_4662("pvphud.editor.hint", new Object[0]);
      g.push();
      g.translate(this.field_22789 / 2.0F, y + 20 + 7);
      g.scale(0.9F);
      int hw = Gfx.textWidth(hint);
      Draw.rect(g, -hw / 2 - 6, -3, hw + 12, 14, 2, -1879048192);
      g.text(hint, -hw / 2, 0, -4735544, false);
      g.pop();
   }

   private static void square(Gfx g, int x, int y, String icon, boolean hover) {
      Draw.rect(g, x, y, 20, 20, 2, hover ? -534106310 : -803529179);
      Draw.outline(g, x, y, 20, 20, hover ? Theme.ACCENT : -12762546);
      g.icon(icon, x + 3, y + 3, 14, hover ? -1 : -3551528);
   }

   private void drawCorner(Gfx g, int mx, int my) {
      int y = this.helpY();
      boolean hq = Draw.inside(mx, my, 6, y, 18, 18);
      Draw.rect(g, 6, y, 18, 18, 2, this.showHelp ? Theme.ACCENT : (hq ? -534106310 : -803529179));
      g.icon("help", 9, y + 3, 12, -1);
      boolean he = Draw.inside(mx, my, 28, y, 18, 18);
      Draw.rect(g, 28, y, 18, 18, 2, showHidden ? Theme.ACCENT : (he ? -534106310 : -803529179));
      g.icon("eye", 31, y + 3, 12, -1);
      if (this.showHelp) {
         int lineH = 11;
         int w = 0;

         for (String k : HELP) {
            w = Math.max(w, Gfx.textWidth(class_1074.method_4662(k, new Object[0])));
         }

         int ph = HELP.length * lineH + 10;
         int pw = w + 16;
         int px = 6;
         int py = y - 6 - ph;
         Draw.panel(g, px, py, pw, ph, 2, -267316456, -14012872);

         for (int i = 0; i < HELP.length; i++) {
            g.text(class_1074.method_4662(HELP[i], new Object[0]), px + 8, py + 6 + i * lineH, -1, false);
         }
      }
   }

   private static EditorScreen.Item topAt(List<EditorScreen.Item> items, double mx, double my) {
      for (int i = items.size() - 1; i >= 0; i--) {
         HudRenderer.Placed p = items.get(i).placed();
         if (Draw.inside(mx, my, p.x(), p.y(), p.w(), p.h())) {
            return items.get(i);
         }
      }

      return null;
   }

   private static EditorScreen.Item find(List<EditorScreen.Item> items, HudModule m) {
      for (EditorScreen.Item it : items) {
         if (it.placed().module() == m) {
            return it;
         }
      }

      return null;
   }

   @Override
   protected boolean onClick(double mx, double my, int button) {
      int y = this.helpY();
      if (Draw.inside(mx, my, 6, y, 18, 18)) {
         this.showHelp = !this.showHelp;
         return true;
      } else if (Draw.inside(mx, my, 28, y, 18, 18)) {
         showHidden = !showHidden;
         return true;
      } else {
         if (button == 0) {
            int ry = this.rowY();
            if (Draw.inside(mx, my, this.buttonX(), ry, 100, 20)) {
               open(new ModsScreen());
               return true;
            }

            if (Draw.inside(mx, my, this.leftSquareX(), ry, 20, 20)) {
               open(new WaypointsScreen(this));
               return true;
            }

            if (Draw.inside(mx, my, this.rightSquareX(), ry, 20, 20)) {
               open(new SettingsScreen(Modules.GENERAL, this));
               return true;
            }
         }

         EditorScreen.Item it = topAt(this.items(), mx, my);
         if (it != null) {
            HudModule m = it.placed().module();
            if (button == 1) {
               open(new SettingsScreen(m, this));
            } else if (!it.enabled()) {
               m.showOnHud();
            } else {
               this.dragging = m;
               this.offX = (int)mx - it.placed().x();
               this.offY = (int)my - it.placed().y();
            }

            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   protected boolean onDrag(double mx, double my, int button) {
      if (this.dragging == null) {
         return false;
      } else {
         HudRenderer.Placed p = HudRenderer.place(this.dragging, this.field_22789, this.field_22790, true);
         int x = (int)mx - this.offX;
         int y = (int)my - this.offY;
         this.snapX = Math.abs(x + p.w() / 2 - this.field_22789 / 2) <= 4;
         this.snapY = Math.abs(y + p.h() / 2 - this.field_22790 / 2) <= 4;
         if (this.snapX) {
            x = this.field_22789 / 2 - p.w() / 2;
         }

         if (this.snapY) {
            y = this.field_22790 / 2 - p.h() / 2;
         }

         HudRenderer.moveTo(this.dragging, x, y, p.w(), p.h(), this.field_22789, this.field_22790);
         return true;
      }
   }

   @Override
   protected boolean onRelease(double mx, double my, int button) {
      if (this.dragging != null) {
         this.dragging = null;
         this.snapX = this.snapY = false;
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean onScroll(double mx, double my, double amount) {
      EditorScreen.Item it = topAt(this.items(), mx, my);
      if (it != null && it.enabled()) {
         HudModule m = it.placed().module();
         m.scale.set(m.scale.get() + (amount > 0.0 ? 0.05 : -0.05));
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean onKey(int key, int mods) {
      if (Compat.matches(PvpHudClient.menuKey, key)) {
         this.method_25419();
         return true;
      } else if (key == 256) {
         open(this.parent);
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void onClosed() {
      Config.save();
   }

   private record Item(HudRenderer.Placed placed, boolean enabled) {
   }
}
