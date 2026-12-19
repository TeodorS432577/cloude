package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public class ComboModule extends TextModule {
   private final BoolSetting hideZero = this.add(new BoolSetting("hide_zero", Setting.Section.GENERAL, false));
   private int combo;
   private long lastHit;
   private int lastHurtTime;

   public ComboModule() {
      super("combo", Category.PVP, class_1802.field_8802, false, Pos.bottom(0, 66), false);
   }

   public void onAttack(class_1297 target) {
      if (target instanceof class_1309 living && living.field_6235 == 0) {
         this.combo++;
         this.lastHit = class_156.method_658();
      }
   }

   @Override
   public void tick(class_310 client) {
      if (client.field_1724 == null) {
         this.combo = 0;
      } else {
         int hurt = client.field_1724.field_6235;
         if (hurt > this.lastHurtTime) {
            this.combo = 0;
         }

         this.lastHurtTime = hurt;
         if (class_156.method_658() - this.lastHit > 3000L) {
            this.combo = 0;
         }
      }
   }

   @Override
   protected List<String> lines(boolean preview) {
      int c = preview && this.combo == 0 ? 3 : this.combo;
      if (c == 0) {
         return this.hideZero.on() ? List.of() : List.of(class_1074.method_4662("pvphud.combo.none", new Object[0]));
      } else {
         return List.of(class_1074.method_4662("pvphud.combo.value", new Object[]{c}));
      }
   }
}
