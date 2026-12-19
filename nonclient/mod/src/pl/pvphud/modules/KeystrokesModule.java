package pl.pvphud.modules;

import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.module.Category;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Pos;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting;

public class KeystrokesModule extends HudModule {
   private static final int KEY = 22;
   private static final int GAP = 2;
   private static final int WIDTH = 70;
   private static final int SPACE = 11;
   private final BoolSetting mouse = this.add(new BoolSetting("show_mouse", Setting.Section.GENERAL, true));
   private final BoolSetting mouseCps = this.add(new BoolSetting("show_cps", Setting.Section.GENERAL, true));
   private final BoolSetting space = this.add(new BoolSetting("show_space", Setting.Section.GENERAL, true));
   private final ColorSetting pressedColor = this.add(new ColorSetting("pressed_color", Setting.Section.STYLE, 16777215));
   private final Object[] keys = new Object[7];

   public KeystrokesModule() {
      super("keystrokes", Category.PVP, class_1802.field_8643, true, Pos.topLeft(2, 72));

      for (int i = 0; i < this.keys.length; i++) {
         this.keys[i] = new Object();
      }
   }

   @Override
   public int width(boolean preview) {
      return 70;
   }

   @Override
   public int height(boolean preview) {
      int h = 46;
      if (this.mouse.on()) {
         h += 24;
      }

      if (this.space.on()) {
         h += 13;
      }

      return h;
   }

   @Override
   public void render(Gfx g, boolean preview) {
      class_315 o = class_310.method_1551().field_1690;
      this.key(g, 0, 24, 0, 22, 22, o.field_1894, o.field_1894.method_16007().getString(), null);
      int row2 = 24;
      this.key(g, 1, 0, row2, 22, 22, o.field_1913, o.field_1913.method_16007().getString(), null);
      this.key(g, 2, 24, row2, 22, 22, o.field_1881, o.field_1881.method_16007().getString(), null);
      this.key(g, 3, 48, row2, 22, 22, o.field_1849, o.field_1849.method_16007().getString(), null);
      int y = row2 + 22 + 2;
      if (this.mouse.on()) {
         int half = 34;
         this.key(
            g, 4, 0, y, half, 22, o.field_1886, class_1074.method_4662("pvphud.lmb", new Object[0]), this.mouseCps.on() ? CpsModule.left() + " CPS" : null
         );
         this.key(
            g,
            5,
            half + 2,
            y,
            70 - half - 2,
            22,
            o.field_1904,
            class_1074.method_4662("pvphud.rmb", new Object[0]),
            this.mouseCps.on() ? CpsModule.right() + " CPS" : null
         );
         y += 24;
      }

      if (this.space.on()) {
         float t = Draw.anim(this.keys[6], o.field_1903.method_1434());
         this.box(g, 0, y, 70, 11, t);
         int color = Draw.lerp(this.colorAt(35), this.contrast(), t);
         g.fill(21, y + 5, 49, y + 5 + 1, color);
      }
   }

   private void key(Gfx g, int index, int x, int y, int w, int h, class_304 binding, String label, String small) {
      float t = Draw.anim(this.keys[index], binding.method_1434());
      this.box(g, x, y, w, h, t);
      int color = Draw.lerp(this.colorAt(x + w / 2), this.contrast(), t);
      if (label.length() > 4) {
         label = label.substring(0, 3);
      }

      int lw = Gfx.textWidth(label);
      int ly = small == null ? y + (h - 8) / 2 : y + 4;
      g.text(label, x + (w - lw) / 2, ly, color, this.shadow.on() && t < 0.5F);
      if (small != null) {
         g.push();
         g.translate(x + w / 2.0F, y + 14);
         g.scale(0.6F);
         g.text(small, -Gfx.textWidth(small) / 2, 0, color, false);
         g.pop();
      }
   }

   private void box(Gfx g, int x, int y, int w, int h, float pressed) {
      int base = this.background.on() ? this.backgroundColor() : 0;
      int active = -805306368 | this.pressedColor.get();
      Draw.rect(g, x, y, w, h, this.rounded.on() ? 3 : 0, Draw.lerp(base, active, pressed));
   }

   private int contrast() {
      int c = this.pressedColor.get();
      int lum = ((c >> 16 & 0xFF) * 299 + (c >> 8 & 0xFF) * 587 + (c & 0xFF) * 114) / 1000;
      return lum > 140 ? -16777216 : -1;
   }
}
