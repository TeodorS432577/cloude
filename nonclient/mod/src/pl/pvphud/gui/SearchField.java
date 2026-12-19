package pl.pvphud.gui;

import net.minecraft.class_1074;
import net.minecraft.class_156;
import pl.pvphud.compat.Gfx;

public class SearchField {
   private static final int MAX = 32;
   public int x;
   public int y;
   public int w;
   public int h;
   public boolean focused = true;
   private String text = "";
   private final Runnable onChange;

   public SearchField(Runnable onChange) {
      this.onChange = onChange;
   }

   public String text() {
      return this.text;
   }

   public String query() {
      return Search.normalize(this.text);
   }

   public void setText(String t) {
      this.text = t.length() > 32 ? t.substring(0, 32) : t;
      this.onChange.run();
   }

   public void render(Gfx g, int mouseX, int mouseY) {
      boolean hover = Draw.inside(mouseX, mouseY, this.x, this.y, this.w, this.h);
      Draw.panel(g, this.x, this.y, this.w, this.h, 2, -15987182, this.focused ? Theme.ACCENT : (hover ? -13486009 : -14012872));
      Draw.magnifier(g, this.x + 5, this.y + (this.h - 7) / 2, this.focused ? -1 : -4735544);
      int tx = this.x + 16;
      int ty = this.y + (this.h - 8) / 2;
      int maxW = this.w - 16 - 14;
      if (this.text.isEmpty()) {
         g.text(Gfx.trim(class_1074.method_4662("pvphud.search", new Object[0]), maxW), tx, ty, -8551279, false);
      } else {
         String shown = this.text;

         while (Gfx.textWidth(shown) > maxW && shown.length() > 1) {
            shown = shown.substring(1);
         }

         g.text(shown, tx, ty, -1, false);
         tx += Gfx.textWidth(shown);
         boolean hx = Draw.inside(mouseX, mouseY, this.x + this.w - 12, this.y, 12, this.h);
         g.text("×", this.x + this.w - 10, ty, hx ? -1 : -4735544, false);
      }

      if (this.focused && class_156.method_658() / 500L % 2L == 0L) {
         g.fill(tx + 1, ty - 1, tx + 2, ty + 9, -1);
      }
   }

   public boolean click(double mx, double my) {
      if (!Draw.inside(mx, my, this.x, this.y, this.w, this.h)) {
         return false;
      } else {
         if (!this.text.isEmpty() && mx >= this.x + this.w - 12) {
            this.setText("");
         }

         this.focused = true;
         return true;
      }
   }

   public boolean key(int key, int mods) {
      if (!this.focused) {
         return false;
      } else if (key == 259) {
         if (!this.text.isEmpty()) {
            boolean ctrl = (mods & 10) != 0;
            if (ctrl) {
               String t = this.text.stripTrailing();
               int cut = t.lastIndexOf(32);
               this.setText(cut < 0 ? "" : t.substring(0, cut + 1));
            } else {
               this.setText(this.text.substring(0, this.text.length() - 1));
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean type(char c) {
      if (this.focused && c >= ' ' && c != 127 && this.text.length() < 32) {
         this.setText(this.text + c);
         return true;
      } else {
         return false;
      }
   }
}
