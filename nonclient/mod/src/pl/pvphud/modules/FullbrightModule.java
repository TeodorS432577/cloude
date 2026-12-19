package pl.pvphud.modules;

import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import pl.pvphud.compat.Compat;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

public class FullbrightModule extends StatusModule {
   private final SliderSetting strength = this.add(
      new SliderSetting("brightness", Setting.Section.GENERAL, 100.0, 1500.0, 50.0, 1000.0, SliderSetting::percent)
   );

   public FullbrightModule() {
      super("fullbright", Category.VISUAL, class_1802.field_16539, false, rightColumn(2), true);
   }

   @Override
   protected String status(boolean preview) {
      return class_1074.method_4662("pvphud.hud.fullbright", new Object[]{this.strength.display()});
   }

   public float gamma(float vanilla) {
      return this.isEnabled() ? Math.max(vanilla, this.strength.f() / 100.0F) : vanilla;
   }

   public void toggleWithMessage() {
      this.toggle();
      Compat.actionBar(
         class_2561.method_43469(
            "pvphud.toggled", new Object[]{this.name(), class_2561.method_43471(this.isEnabled() ? "pvphud.enabled_short" : "pvphud.disabled_short")}
         )
      );
   }
}
