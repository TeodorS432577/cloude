package pl.pvphud.gui;

import net.minecraft.class_156;
import pl.pvphud.compat.Gfx;

public class TextField {
   public int x;
   public int y;
   public int w;
   public int h;
   private String text;
   private final int max;

   public TextField(String text, int max) {
      this.text = text;
      this.max = max;
   }

   public String text() {
      return this.text;
   }

   public void render(Gfx g) {
      Draw.panel(g, this.x, this.y, this.w, this.h, 2, -15987182, Theme.ACCENT);
      int maxW = this.w - 8;
      String shown = this.text;

      while (Gfx.textWidth(shown) > maxW && shown.length() > 1) {
         shown = shown.substring(1);
      }

      int ty = this.y + (this.h - 8) / 2;
      g.text(shown, this.x + 4, ty, -1, false);
      if (class_156.method_658() / 500L % 2L == 0L) {
         int cx = this.x + 4 + Gfx.textWidth(shown);
         g.fill(cx + 1, ty - 1, cx + 2, ty + 9, -1);
      }
   }

   public boolean key(int key, int mods) {
      if (key == 259) {
         if (!this.text.isEmpty()) {
            boolean ctrl = (mods & 10) != 0;
            this.text = ctrl ? "" : this.text.substring(0, this.text.length() - 1);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean type(char c) {
      if (c >= ' ' && c != 127 && this.text.length() < this.max) {
         this.text = this.text + c;
         return true;
      } else {
         return false;
      }
   }
}
