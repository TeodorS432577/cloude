package pl.pvphud.modules;

import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

public class CrosshairModule extends StatusModule {
   private final ChoiceSetting style = this.add(new ChoiceSetting("crosshair_style", Setting.Section.GENERAL, 0, "cross", "cross_dot", "dot", "t_shape"));
   private final SliderSetting size = this.add(new SliderSetting("crosshair_size", Setting.Section.GENERAL, 1.0, 15.0, 1.0, 5.0, SliderSetting::integer));
   private final SliderSetting gap = this.add(new SliderSetting("crosshair_gap", Setting.Section.GENERAL, 0.0, 10.0, 1.0, 0.0, SliderSetting::integer));
   private final SliderSetting thickness = this.add(
      new SliderSetting("crosshair_thickness", Setting.Section.GENERAL, 1.0, 5.0, 1.0, 1.0, SliderSetting::integer)
   );
   private final ColorSetting color = this.add(new ColorSetting("crosshair_color", Setting.Section.STYLE, 10079487));
   private final BoolSetting outline = this.add(new BoolSetting("crosshair_outline", Setting.Section.STYLE, false));

   public CrosshairModule() {
      super("crosshair", Category.VISUAL, class_1802.field_22420, true, rightColumn(6), false);
   }

   @Override
   protected String status(boolean preview) {
      return class_1074.method_4662("pvphud.hud.crosshair", new Object[]{this.style.label().getString()});
   }

   public boolean replacesVanilla() {
      class_310 c = class_310.method_1551();
      return this.isEnabled() && !c.method_53526().method_53536();
   }

   public void render(Gfx g) {
      class_310 c = class_310.method_1551();
      if (this.isEnabled() && c.field_1690.method_31044().method_31034()) {
         this.drawAt(g, g.framebufferWidth() / 2, g.framebufferHeight() / 2);
      }
   }

   @Override
   public int previewHeight() {
      return 54;
   }

   @Override
   public void renderPreview(Gfx g, int centerX, int centerY) {
      float gs = g.guiScale();
      this.drawAt(g, Math.round(centerX * gs), Math.round(centerY * gs));
   }

   private void drawAt(Gfx g, int cx, int cy) {
      float gs = g.guiScale();
      int unit = Math.max(1, Math.round(gs / 2.0F));
      int len = this.size.i() * unit;
      int gp = this.gap.i() * unit;
      int th = this.thickness.i() * unit;
      int col = this.chroma.on() ? Draw.chroma(0.0F) : this.color.argb();
      int half = th / 2;
      g.push();
      g.scale(1.0F / gs);

      for (int pass = this.outline.on() ? 0 : 1; pass < 2; pass++) {
         int o = pass == 0 ? unit : 0;
         int c2 = pass == 0 ? -1342177280 : col;
         if (!this.style.is("dot")) {
            bar(g, cx - gp - len, cy - half, len, th, o, c2);
            bar(g, cx + gp + th % 2, cy - half, len, th, o, c2);
            if (!this.style.is("t_shape")) {
               bar(g, cx - half, cy - gp - len, th, len, o, c2);
            }

            bar(g, cx - half, cy + gp + th % 2, th, len, o, c2);
         }

         if (this.style.is("dot") || this.style.is("cross_dot")) {
            bar(g, cx - half, cy - half, th, th, o, c2);
         }
      }

      g.pop();
   }

   private static void bar(Gfx g, int x, int y, int w, int h, int grow, int color) {
      g.fill(x - grow, y - grow, x + w + grow, y + h + grow, color);
   }
}
