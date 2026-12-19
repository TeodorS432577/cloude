package pl.pvphud.gui;

import net.minecraft.class_1074;
import net.minecraft.class_437;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Modules;

public final class MenuFrame {
   public static final int HEADER = 30;
   public static final int MODS = 0;
   public static final int SETTINGS = 1;
   public static final int WAYPOINTS = 2;
   private static final String[] TABS = new String[]{"pvphud.tab.mods", "pvphud.tab.settings", "pvphud.tab.waypoints"};
   public final int x;
   public final int y;
   public final int w;
   public final int h;

   public MenuFrame(int screenW, int screenH) {
      this.w = Math.min(screenW - 16, 520);
      this.h = Math.min(screenH - 16, 310);
      this.x = (screenW - this.w) / 2;
      this.y = (screenH - this.h) / 2;
   }

   public int bodyY() {
      return this.y + 30;
   }

   private int tabX(int i) {
      int total = 0;

      for (String t : TABS) {
         total += tabW(t) + 6;
      }

      int x0 = this.x + this.w / 2 - (total - 6) / 2 + 20;

      for (int k = 0; k < i; k++) {
         x0 += tabW(TABS[k]) + 6;
      }

      return x0;
   }

   private static int tabW(String key) {
      return Math.round(Draw.spacedWidth(class_1074.method_4662(key, new Object[0])) * 0.85F) + 16;
   }

   private int closeX() {
      return this.x + this.w - 8 - 16;
   }

   public void draw(Gfx g, int active, int mx, int my) {
      Draw.panel(g, this.x, this.y, this.w, this.h, 3, -300870888, -14012872);
      Draw.rect(g, this.x + 1, this.y + 1, this.w - 2, 29, 2, -15328992);
      g.fill(this.x + 1, this.y + 30 - 4, this.x + this.w - 1, this.y + 30, -15328992);
      g.fill(this.x + 1, this.y + 30, this.x + this.w - 1, this.y + 30 + 1, -14012872);
      int lx = this.x + 10;
      int ly = this.y + 15;

      for (int i = -4; i <= 4; i++) {
         int half = 4 - Math.abs(i);
         g.fill(lx + 4 - half, ly + i, lx + 5 + half, ly + i + 1, Theme.ACCENT);
      }

      g.fill(lx + 4, ly - 2, lx + 5, ly + 3, -1);
      Draw.spaced(g, "PVP HUD", lx + 14, ly - 4, -1, false);

      for (int i = 0; i < TABS.length; i++) {
         int tx = this.tabX(i);
         int tw = tabW(TABS[i]);
         int ty = this.y + 8;
         int th = 14;
         boolean hover = Draw.inside(mx, my, tx, ty, tw, th);
         boolean on = i == active;
         Draw.rect(g, tx, ty, tw, th, 2, on ? Theme.ACCENT : (hover ? -12959925 : -14012873));
         if (!on) {
            Draw.outline(g, tx, ty, tw, th, -12762546);
         }

         Draw.spacedCentered(g, class_1074.method_4662(TABS[i], new Object[0]), tx + tw / 2.0F, ty + 4, 0.85F, on ? -1 : -2762272);
      }

      boolean hc = Draw.inside(mx, my, this.closeX(), this.y + 7, 16, 16);
      Draw.rect(g, this.closeX(), this.y + 7, 16, 16, 2, hc ? -2538678 : -14012873);
      Draw.centered(g, "×", this.closeX() + 8, this.y + 11, -1, false);
   }

   public boolean click(double mx, double my, int active, class_437 current) {
      if (Draw.inside(mx, my, this.closeX(), this.y + 7, 16, 16)) {
         BaseScreen.open(null);
         return true;
      } else {
         for (int i = 0; i < TABS.length; i++) {
            if (i != active && Draw.inside(mx, my, this.tabX(i), this.y + 8, tabW(TABS[i]), 14)) {
               switch (i) {
                  case 0:
                     BaseScreen.open(new ModsScreen());
                     break;
                  case 1:
                     BaseScreen.open(new SettingsScreen(Modules.GENERAL, current));
                     break;
                  case 2:
                     BaseScreen.open(new WaypointsScreen(current));
               }

               return true;
            }
         }

         return false;
      }
   }

   public static boolean blur() {
      return Modules.GENERAL.menuBlur.on();
   }
}
