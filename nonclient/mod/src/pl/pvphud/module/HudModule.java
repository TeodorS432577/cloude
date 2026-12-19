package pl.pvphud.module;

import net.minecraft.class_124;
import net.minecraft.class_1792;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

public abstract class HudModule extends Module {
   public static final int MARGIN = 2;
   public static final int LEFT = 0;
   public static final int CENTER = 1;
   public static final int RIGHT = 2;
   private final Pos defaultPos;
   public final SliderSetting scale = this.add(new SliderSetting("scale", Setting.Section.STYLE, 0.5, 2.0, 0.05, 1.0, SliderSetting::times));
   public final ColorSetting textColor = this.add(new ColorSetting("text_color", Setting.Section.STYLE, 16777215));
   public final BoolSetting chroma = this.add(new BoolSetting("chroma", Setting.Section.STYLE, false));
   public final BoolSetting shadow = this.add(new BoolSetting("shadow", Setting.Section.STYLE, true));
   public final BoolSetting background = this.add(new BoolSetting("background", Setting.Section.STYLE, true));
   public final SliderSetting backgroundOpacity = this.add(
      new SliderSetting("background_opacity", Setting.Section.STYLE, 0.0, 100.0, 5.0, 40.0, SliderSetting::percent)
   );
   public final BoolSetting rounded = this.add(new BoolSetting("rounded", Setting.Section.STYLE, true));

   protected HudModule(String id, Category category, class_1792 icon, boolean defaultEnabled, Pos defaultPos) {
      super(id, category, icon, defaultEnabled);
      this.defaultPos = defaultPos;
   }

   public void prepare(boolean preview) {
   }

   /** Czy element jest pokazywany na HUD (w grze i w edytorze). */
   public boolean hudShown() {
      return this.isEnabled();
   }

   /** Wlacza element na HUD (klikniecie ukrytego elementu w edytorze). */
   public void showOnHud() {
      this.setEnabled(true);
   }

   public boolean visible(boolean preview) {
      return true;
   }

   public abstract int width(boolean var1);

   public abstract int height(boolean var1);

   public abstract void render(Gfx var1, boolean var2);

   public int anchorX() {
      Integer a = this.data().anchorX;
      return a != null ? a : this.defaultPos.anchorX();
   }

   public int anchorY() {
      Integer a = this.data().anchorY;
      return a != null ? a : this.defaultPos.anchorY();
   }

   public int offsetX() {
      Integer o = this.data().offsetX;
      return o != null ? o : this.defaultPos.offsetX();
   }

   public int offsetY() {
      Integer o = this.data().offsetY;
      return o != null ? o : this.defaultPos.offsetY();
   }

   public int align() {
      return this.anchorX();
   }

   public void setPosition(int anchorX, int offsetX, int anchorY, int offsetY) {
      this.data().anchorX = anchorX;
      this.data().offsetX = offsetX;
      this.data().anchorY = anchorY;
      this.data().offsetY = offsetY;
   }

   public void resetPosition() {
      this.data().anchorX = null;
      this.data().offsetX = null;
      this.data().anchorY = null;
      this.data().offsetY = null;
   }

   public int alignX(int boxW, int w, int pad) {
      return switch (this.align()) {
         case 0 -> pad;
         case 2 -> boxW - pad - w;
         default -> (boxW - w) / 2;
      };
   }

   public int colorAt(int x) {
      return this.chroma.on() ? Draw.chroma(x * 0.012F) : this.textColor.argb();
   }

   public void drawText(Gfx g, String s, int x, int y) {
      this.drawText(g, s, x, y, -1);
   }

   public void drawText(Gfx g, String s, int x, int y, int color) {
      if (color == -1 && this.chroma.on()) {
         s = class_124.method_539(s);
         int cx = x;
         int i = 0;

         while (i < s.length()) {
            int cp = s.codePointAt(i);
            String ch = new String(Character.toChars(cp));
            g.text(ch, cx, y, this.colorAt(cx), this.shadow.on());
            cx += Gfx.textWidth(ch);
            i += Character.charCount(cp);
         }
      } else {
         g.text(s, x, y, color == -1 ? this.textColor.argb() : color, this.shadow.on());
      }
   }

   public int backgroundColor() {
      int alpha = (int)Math.round(this.backgroundOpacity.get() / 100.0 * 255.0);
      return alpha << 24;
   }

   public void drawBackground(Gfx g, int x, int y, int w, int h) {
      if (this.background.on() && !(this.backgroundOpacity.get() <= 0.0)) {
         Draw.rect(g, x, y, w, h, this.rounded.on() ? 2 : 0, this.backgroundColor());
      }
   }
}
