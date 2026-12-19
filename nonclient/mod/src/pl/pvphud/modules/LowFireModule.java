package pl.pvphud.modules;

import net.minecraft.class_1074;
import net.minecraft.class_1802;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

public class LowFireModule extends StatusModule {
   private final SliderSetting height = this.add(new SliderSetting("fire_offset", Setting.Section.GENERAL, 0.0, 100.0, 5.0, 60.0, SliderSetting::percent));

   public LowFireModule() {
      super("low_fire", Category.VISUAL, class_1802.field_8183, false, rightColumn(3), true);
   }

   @Override
   protected String status(boolean preview) {
      return class_1074.method_4662("pvphud.hud.low_fire", new Object[]{this.height.display()});
   }

   public float offset() {
      return this.isEnabled() ? this.height.f() / 100.0F * 0.5F : 0.0F;
   }
}
