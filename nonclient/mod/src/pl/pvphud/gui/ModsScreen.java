package pl.pvphud.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import pl.pvphud.Config;
import pl.pvphud.PvpHudClient;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;
import pl.pvphud.setting.Setting;

public class ModsScreen extends BaseScreen {
   private static final int GAP = 6;
   private static final int CARD_MIN_W = 88;
   private static final int CARD_H = 80;
   private static final int ROW = 16;
   private static Category lastTab;
   private final SearchField search = new SearchField(this::refresh);
   private Category tab;
   private List<Module> shown;
   private double scroll;
   private double targetScroll;
   private MenuFrame frame;
   private int sideX;
   private int sideY;
   private int sideW;
   private int sideH;
   private int cx;
   private int cy;
   private int cw;
   private int ch;
   private int cols;
   private int cardW;
   private int chipsY;
   private String renaming;
   private TextField renameField;
   private Module hovered;
   private long hoverStart;
   private static final Category[] CHIP_CATS = new Category[]{null, Category.HUD, Category.PVP, Category.VISUAL};
   public static final String VERSION = "2.0.0";

   public ModsScreen() {
      super(class_2561.method_43471("pvphud.menu.title"));
      this.tab = lastTab;
      this.shown = new ArrayList<>();
   }

   @Override
   protected boolean blurBackground() {
      return MenuFrame.blur();
   }

   protected void method_25426() {
      this.frame = new MenuFrame(this.field_22789, this.field_22790);
      this.sideX = this.frame.x + 8;
      this.sideY = this.frame.bodyY() + 8;
      this.sideW = Math.max(96, Math.min(124, this.frame.w / 4));
      this.sideH = this.frame.h - 30 - 16;
      int contentX = this.sideX + this.sideW + 8;
      this.cw = this.frame.x + this.frame.w - 8 - contentX;
      this.cx = contentX;
      this.chipsY = this.sideY;
      this.cy = this.chipsY + 14 + 6;
      this.ch = this.frame.y + this.frame.h - 8 - this.cy;
      this.cols = Math.max(2, (this.cw - 6 + 6) / 94);
      this.cardW = (this.cw - 6 - 6 * (this.cols - 1)) / this.cols;
      this.search.h = 14;
      this.search.w = Math.max(70, Math.min(130, this.cw - this.chipsWidth() - 8));
      this.search.x = this.cx + this.cw - this.search.w;
      this.search.y = this.chipsY;
      this.refresh();
   }

   private void refresh() {
      String q = this.search.query();
      this.shown = new ArrayList<>();

      for (Module m : Modules.ALL) {
         if ((this.tab == null || m.category == this.tab) && m.matches(q)) {
            this.shown.add(m);
         }
      }

      this.targetScroll = Math.min(this.targetScroll, this.maxScroll());
      if (!q.isEmpty()) {
         this.targetScroll = 0.0;
      }
   }

   private int contentHeight() {
      int rows = (this.shown.size() + this.cols - 1) / this.cols;
      return rows * 86 - 6;
   }

   private double maxScroll() {
      return Math.max(0, this.contentHeight() - this.ch);
   }

   private static String chipLabel(Category c) {
      return class_1074.method_4662(c == null ? "pvphud.category.all" : "pvphud.category." + c.name().toLowerCase(), new Object[0]).toUpperCase();
   }

   private static int chipColor(Category c) {
      if (c == null) {
         return Theme.ACCENT;
      } else {
         return switch (c) {
            case HUD -> -12750890;
            case PVP -> -2734758;
            case VISUAL -> -7709482;
         };
      }
   }

   private static int chipW(Category c) {
      return Math.round(Draw.spacedWidth(chipLabel(c)) * 0.85F) + 14;
   }

   private int chipsWidth() {
      int w = 0;

      for (Category c : CHIP_CATS) {
         w += chipW(c) + 4;
      }

      return w;
   }

   @Override
   protected void draw(Gfx g, int mx, int my, float delta) {
      Draw.frame();
      this.scroll = this.scroll + (this.targetScroll - this.scroll) * 0.4;
      if (Math.abs(this.scroll - this.targetScroll) < 0.5) {
         this.scroll = this.targetScroll;
      }

      this.frame.draw(g, 0, mx, my);
      this.drawSidebar(g, mx, my);
      int x = this.cx;

      for (Category c : CHIP_CATS) {
         int w = chipW(c);
         boolean on = c == this.tab;
         boolean hover = Draw.inside(mx, my, x, this.chipsY, w, 14);
         int color = chipColor(c);
         Draw.rect(g, x, this.chipsY, w, 14, 2, on ? color : Draw.lerp(-14473682, color, hover ? 0.45F : 0.28F));
         Draw.spacedCentered(g, chipLabel(c), x + w / 2.0F, this.chipsY + 4, 0.85F, on ? -1 : -1);
         x += w + 4;
      }

      this.search.render(g, mx, my);
      Module hover = null;
      g.scissor(this.cx, this.cy, this.cx + this.cw, this.cy + this.ch);
      if (this.shown.isEmpty()) {
         Draw.centered(
            g,
            Gfx.trim(class_1074.method_4662("pvphud.no_results", new Object[]{this.search.text()}), this.cw - 20),
            this.cx + this.cw / 2,
            this.cy + this.ch / 2 - 4,
            -4735544,
            false
         );
      }

      for (int i = 0; i < this.shown.size(); i++) {
         Module m = this.shown.get(i);
         int kx = this.cx + i % this.cols * (this.cardW + 6);
         int ky = this.cy + i / this.cols * 86 - (int)Math.round(this.scroll);
         if (ky + 80 >= this.cy && ky <= this.cy + this.ch) {
            boolean h = Draw.inside(mx, my, kx, ky, this.cardW, 80) && Draw.inside(mx, my, this.cx, this.cy, this.cw, this.ch);
            if (h) {
               hover = m;
            }

            this.drawCard(g, m, kx, ky, h, mx, my);
         }
      }

      g.noScissor();
      if (this.maxScroll() > 0.0) {
         int barH = Math.max(20, this.ch * this.ch / this.contentHeight());
         int barY = this.cy + (int)Math.round((this.ch - barH) * (this.scroll / this.maxScroll()));
         Draw.rect(g, this.cx + this.cw - 3, this.cy, 3, this.ch, 1, 822083583);
         Draw.rect(g, this.cx + this.cw - 3, barY, 3, barH, 1, Theme.ACCENT);
      }

      if (hover != this.hovered) {
         this.hovered = hover;
         this.hoverStart = class_156.method_658();
      }

      if (this.hovered != null && class_156.method_658() - this.hoverStart > 450L) {
         String desc = this.hovered.description().getString();
         int tw = Gfx.textWidth(desc) + 10;
         int tx = Math.min(mx + 10, this.field_22789 - tw - 4);
         int ty = my + 12;
         Draw.panel(g, tx, ty, tw, 14, 2, -267382250, Theme.ACCENT);
         g.text(desc, tx + 5, ty + 3, -1, false);
      }
   }

   private void drawSidebar(Gfx g, int mx, int my) {
      Draw.rect(g, this.sideX, this.sideY, this.sideW, this.sideH, 2, 1073741824);
      List<String> names = Config.profileNames();
      String active = Config.activeProfile();
      int y = this.sideY + 4;

      for (String name : names) {
         boolean on = name.equals(active);
         boolean hover = Draw.inside(mx, my, this.sideX + 4, y, this.sideW - 8, 16);
         Draw.rect(g, this.sideX + 4, y, this.sideW - 8, 16, 2, on ? -13880250 : (hover ? -14276045 : -14934234));
         if (on) {
            g.fill(this.sideX + 4, y + 2, this.sideX + 6, y + 16 - 2, Theme.ACCENT);
         }

         if (name.equals(this.renaming)) {
            this.renameField.x = this.sideX + 8;
            this.renameField.y = y + 2;
            this.renameField.w = this.sideW - 16;
            this.renameField.h = 12;
            this.renameField.render(g);
         } else {
            g.push();
            g.translate(this.sideX + 10, y + 5);
            g.scale(0.9F);
            Draw.spaced(g, Gfx.trim(name, (int)((this.sideW - 44) / 0.9F / 1.15F)), 0, 0, on ? -1 : -2762272, false);
            g.pop();
            if (hover) {
               int px = this.sideX + this.sideW - 8 - 22;
               pencil(g, px, y + 4, Draw.inside(mx, my, px - 1, y, 10, 16) ? -1 : -4735544);
               if (names.size() > 1) {
                  boolean hd = Draw.inside(mx, my, px + 10, y, 10, 16);
                  g.text("×", px + 12, y + 4, hd ? -2538678 : -4735544, false);
               }
            }
         }

         y += 18;
         if (y > this.sideY + this.sideH - 50) {
            break;
         }
      }

      int by = this.sideY + this.sideH - 4 - 16;
      boolean he = Draw.inside(mx, my, this.sideX + 4, by, this.sideW - 8, 16);
      Draw.rect(g, this.sideX + 4, by, this.sideW - 8, 16, 2, he ? Theme.ACCENT_HOVER : Theme.ACCENT);
      Draw.spacedCentered(g, class_1074.method_4662("pvphud.edit_hud", new Object[0]).toUpperCase(), this.sideX + this.sideW / 2.0F, by + 5, 0.8F, -1);
      int ny = by - 4 - 14;
      boolean hn = Draw.inside(mx, my, this.sideX + 4, ny, this.sideW - 8, 14);
      Draw.rect(g, this.sideX + 4, ny, this.sideW - 8, 14, 2, hn ? -13486009 : -14473682);
      Draw.outline(g, this.sideX + 4, ny, this.sideW - 8, 14, -12762546);
      Draw.spacedCentered(g, class_1074.method_4662("pvphud.profile.new", new Object[0]).toUpperCase(), this.sideX + this.sideW / 2.0F, ny + 4, 0.8F, -1644308);
   }

   private static void pencil(Gfx g, int x, int y, int color) {
      for (int i = 0; i < 6; i++) {
         g.fill(x + 5 - i, y + i, x + 7 - i, y + i + 1, color);
      }

      g.fill(x, y + 6, x + 2, y + 8, color);
   }

   private void drawCard(Gfx g, Module m, int x, int y, boolean hover, int mx, int my) {
      boolean on = m.isEnabled();
      Draw.rect(g, x, y, this.cardW, 80, 2, hover ? -802542025 : -1340202712);
      g.icon(m.id, x + this.cardW / 2 - 13, y + 7, 26, on ? -1 : -6511954);
      String name = Gfx.trim(m.name().getString(), this.cardW - 8);
      Draw.centered(g, name, x + this.cardW / 2, y + 38, on ? -1 : -6511954, false);
      Setting<?> match = m.matchingSetting(this.search.query());
      if (match != null) {
         g.push();
         String s = Gfx.trim("› " + match.name().getString(), (int)((this.cardW - 8) / 0.7F));
         g.translate(x + this.cardW / 2.0F, y + 48);
         g.scale(0.7F);
         g.text(s, -Gfx.textWidth(s) / 2, 0, Theme.ACCENT, false);
         g.pop();
      }

      int oy = y + 80 - 28;
      boolean hasOptions = !m.settings().isEmpty();
      boolean ho = hover && hasOptions && Draw.inside(mx, my, x, oy, this.cardW, 13);
      g.fill(x, oy, x + this.cardW, oy + 13, ho ? -13288890 : -14012873);
      g.fill(x + this.cardW - 14, oy, x + this.cardW - 13, oy + 13, -15066078);
      Draw.spacedCentered(
         g,
         class_1074.method_4662("pvphud.options", new Object[0]).toUpperCase(),
         x + (this.cardW - 14) / 2.0F,
         oy + 3,
         0.8F,
         hasOptions ? -1644308 : -8551279
      );
      if (hasOptions) {
         Draw.gear(g, x + this.cardW - 11, oy + 3, ho ? -1 : -2762272);
      }

      int sy = y + 80 - 14;
      float t = Draw.anim(m, on);
      boolean hs = hover && Draw.inside(mx, my, x, sy, this.cardW, 14);
      int color = Draw.lerp(-4905409, -13912461, t);
      if (hs) {
         color = Draw.lerp(color, -1, 0.15F);
      }

      Draw.rect(g, x, sy, this.cardW, 14, 2, color);
      g.fill(x, sy, x + this.cardW, sy + 2, color);
      Draw.spacedCentered(g, class_1074.method_4662(on ? "pvphud.enabled" : "pvphud.disabled", new Object[0]), x + this.cardW / 2.0F, sy + 4, 0.8F, -1);
   }

   @Override
   protected boolean onClick(double mx, double my, int button) {
      if (this.renaming != null && !Draw.inside(mx, my, this.renameField.x, this.renameField.y, this.renameField.w, this.renameField.h)) {
         this.finishRename();
      }

      if (this.frame.click(mx, my, 0, this)) {
         return true;
      } else if (this.search.click(mx, my)) {
         return true;
      } else if (this.clickSidebar(mx, my)) {
         return true;
      } else {
         int x = this.cx;

         for (Category c : CHIP_CATS) {
            int w = chipW(c);
            if (Draw.inside(mx, my, x, this.chipsY, w, 14)) {
               this.tab = c;
               lastTab = c;
               this.targetScroll = 0.0;
               this.refresh();
               return true;
            }

            x += w + 4;
         }

         if (Draw.inside(mx, my, this.cx, this.cy, this.cw, this.ch)) {
            for (int i = 0; i < this.shown.size(); i++) {
               Module m = this.shown.get(i);
               int kx = this.cx + i % this.cols * (this.cardW + 6);
               int ky = this.cy + i / this.cols * 86 - (int)Math.round(this.scroll);
               if (Draw.inside(mx, my, kx, ky, this.cardW, 80)) {
                  boolean onStatus = my >= ky + 80 - 14;
                  boolean onOptions = !onStatus && my >= ky + 80 - 28;
                  if (onStatus) {
                     m.toggle();
                  } else if ((onOptions || button == 1) && !m.settings().isEmpty()) {
                     open(new SettingsScreen(m, this));
                  } else if (m.settings().isEmpty() || !onOptions) {
                     m.toggle();
                  }

                  return true;
               }
            }
         }

         return false;
      }
   }

   private boolean clickSidebar(double mx, double my) {
      if (!Draw.inside(mx, my, this.sideX, this.sideY, this.sideW, this.sideH)) {
         return false;
      } else {
         int by = this.sideY + this.sideH - 4 - 16;
         if (Draw.inside(mx, my, this.sideX + 4, by, this.sideW - 8, 16)) {
            open(new EditorScreen(this));
            return true;
         } else if (Draw.inside(mx, my, this.sideX + 4, by - 18, this.sideW - 8, 14)) {
            String name = Config.createProfile(class_1074.method_4662("pvphud.profile.default_name", new Object[0]));
            this.startRename(name);
            return true;
         } else {
            List<String> names = Config.profileNames();
            int y = this.sideY + 4;

            for (String name : names) {
               if (Draw.inside(mx, my, this.sideX + 4, y, this.sideW - 8, 16)) {
                  int px = this.sideX + this.sideW - 8 - 22;
                  if (mx >= px - 1 && mx < px + 9) {
                     this.startRename(name);
                  } else if (mx >= px + 10 && names.size() > 1) {
                     Config.delete(name);
                  } else {
                     Config.switchTo(name);
                  }

                  this.refresh();
                  return true;
               }

               y += 18;
            }

            return true;
         }
      }
   }

   private void startRename(String name) {
      this.renaming = name;
      this.renameField = new TextField(name, 20);
      this.search.focused = false;
   }

   private void finishRename() {
      if (this.renaming != null) {
         Config.rename(this.renaming, this.renameField.text());
         this.renaming = null;
         this.renameField = null;
         this.search.focused = true;
      }
   }

   @Override
   protected boolean onScroll(double mx, double my, double amount) {
      this.targetScroll = Math.max(0.0, Math.min(this.maxScroll(), this.targetScroll - amount * 24.0));
      return true;
   }

   @Override
   protected boolean onKey(int key, int mods) {
      if (this.renaming != null) {
         if (key == 257 || key == 335) {
            this.finishRename();
         } else if (key == 256) {
            this.renaming = null;
            this.renameField = null;
            this.search.focused = true;
         } else {
            this.renameField.key(key, mods);
         }

         return true;
      } else if (Compat.matches(PvpHudClient.menuKey, key) && this.search.text().isEmpty()) {
         this.method_25419();
         return true;
      } else if (key == 256 && !this.search.text().isEmpty()) {
         this.search.setText("");
         return true;
      } else if ((key == 257 || key == 335) && !this.shown.isEmpty()) {
         Module m = this.shown.get(0);
         if (m.settings().isEmpty()) {
            m.toggle();
         } else {
            open(new SettingsScreen(m, this));
         }

         return true;
      } else {
         return this.search.key(key, mods);
      }
   }

   @Override
   protected boolean onChar(char c) {
      return this.renaming != null ? this.renameField.type(c) : this.search.type(c);
   }

   @Override
   protected void onClosed() {
      this.finishRename();
      Config.save();
   }
}
