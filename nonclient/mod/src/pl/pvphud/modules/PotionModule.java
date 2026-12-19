package pl.pvphud.modules;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_746;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Pos;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public class PotionModule extends HudModule {
   private static final int ROW = 22;
   private final BoolSetting icons = this.add(new BoolSetting("show_icons", Setting.Section.GENERAL, true));
   private final BoolSetting level = this.add(new BoolSetting("show_level", Setting.Section.GENERAL, true));
   private final BoolSetting blink = this.add(new BoolSetting("blink_ending", Setting.Section.GENERAL, true));
   private final BoolSetting hideVanilla = this.add(new BoolSetting("hide_vanilla_effects", Setting.Section.GENERAL, true));
   private final List<class_1293> effects = new ArrayList<>();

   public PotionModule() {
      super("potions", Category.HUD, class_1802.field_8574, true, Pos.topRight(60, 2));
   }

   @Override
   public void prepare(boolean preview) {
      this.effects.clear();
      class_746 p = class_310.method_1551().field_1724;
      if (p != null) {
         this.effects.addAll(p.method_6026());
      }

      if (this.effects.isEmpty() && preview) {
         this.effects.add(new class_1293(class_1294.field_5904, 1800, 1));
         this.effects.add(new class_1293(class_1294.field_5910, 900, 0));
      }
   }

   @Override
   public boolean visible(boolean preview) {
      return !this.effects.isEmpty();
   }

   private String name(class_1293 e) {
      String n = ((class_1291)e.method_5579().comp_349()).method_5560().getString();
      if (this.level.on() && e.method_5578() > 0) {
         n = n + " " + class_1074.method_4662("enchantment.level." + (e.method_5578() + 1), new Object[0]);
      }

      return n;
   }

   public boolean hidesVanilla() {
      return this.isEnabled() && this.hideVanilla.on();
   }

   private static String time(class_1293 e) {
      if (e.method_48559()) {
         return "∞";
      } else {
         int sec = e.method_5584() / 20;
         return sec >= 3600 ? String.format("%d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60) : String.format("%02d:%02d", sec / 60, sec % 60);
      }
   }

   private int iconSpace() {
      return this.icons.on() ? 22 : 0;
   }

   private int textWidth() {
      int w = 0;

      for (class_1293 e : this.effects) {
         w = Math.max(w, Math.max(Gfx.textWidth(this.name(e)), Gfx.textWidth(time(e))));
      }

      return w;
   }

   @Override
   public int width(boolean preview) {
      return 5 + this.iconSpace() + this.textWidth() + 5;
   }

   @Override
   public int height(boolean preview) {
      return Math.max(1, this.effects.size()) * 22 + 4;
   }

   @Override
   public void render(Gfx g, boolean preview) {
      int w = this.width(preview);
      this.drawBackground(g, 0, 0, w, this.height(preview));
      boolean right = this.align() == 2;
      int iconX = right ? w - 4 - 18 : 4;

      for (int i = 0; i < this.effects.size(); i++) {
         class_1293 e = this.effects.get(i);
         int y = 2 + i * 22;
         if (!this.blink.on() || e.method_48559() || e.method_5584() >= 200 || e.method_5584() / 5 % 2 != 0) {
            if (this.icons.on()) {
               g.effectIcon(e.method_5579(), iconX, y + 2, 18);
            }

            String n = this.name(e);
            String t = time(e);
            int areaX = right ? 5 : 5 + this.iconSpace();
            int areaW = this.textWidth();
            this.drawText(g, n, right ? areaX + areaW - Gfx.textWidth(n) : areaX, y + 2);
            this.drawText(g, t, right ? areaX + areaW - Gfx.textWidth(t) : areaX, y + 12);
         }
      }
   }
}
