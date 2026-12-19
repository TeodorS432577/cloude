package pl.pvphud.modules;

import net.minecraft.class_1074;
import net.minecraft.class_1802;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;

public class NoHurtCamModule extends StatusModule {
   public NoHurtCamModule() {
      super("no_hurt_cam", Category.VISUAL, class_1802.field_8255, false, rightColumn(4), true);
   }

   @Override
   protected String status(boolean preview) {
      return class_1074.method_4662("pvphud.hud.no_hurt_cam", new Object[0]);
   }
}
