package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_156;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting;

public class ReachModule extends TextModule {
   private final ChoiceSetting decimals = this.add(new ChoiceSetting("reach_decimals", Setting.Section.GENERAL, 1, "one_decimal", "two_decimals"));
   private double reach;
   private long time;

   public ReachModule() {
      super("reach", Category.PVP, class_1802.field_8102, false, Pos.bottom(0, 84), false);
   }

   public void onAttack() {
      class_310 c = class_310.method_1551();
      if (c.field_1724 != null && c.field_1765 instanceof class_3966 hit) {
         this.reach = c.field_1724.method_33571().method_1022(hit.method_17784());
         this.time = class_156.method_658();
      }
   }

   @Override
   protected List<String> lines(boolean preview) {
      boolean fresh = class_156.method_658() - this.time < 3000L && this.time > 0L;
      double r = fresh ? this.reach : (preview ? 3.05 : -1.0);
      if (r < 0.0) {
         return List.of(class_1074.method_4662("pvphud.reach.none", new Object[0]));
      } else {
         String value = String.format(this.decimals.is("two_decimals") ? "%.2f" : "%.1f", r);
         return List.of(class_1074.method_4662("pvphud.reach.value", new Object[]{value}));
      }
   }
}
