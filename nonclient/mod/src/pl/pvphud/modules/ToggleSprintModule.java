package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_304;
import net.minecraft.class_310;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public class ToggleSprintModule extends TextModule {
   private final BoolSetting showLabel = this.add(new BoolSetting("show_label", Setting.Section.GENERAL, true));
   private boolean forced;

   public ToggleSprintModule() {
      super("toggle_sprint", Category.PVP, class_1802.field_8479, true, Pos.topLeft(2, 52), true);
   }

   @Override
   public void tick(class_310 client) {
      class_304 sprint = client.field_1690.field_1867;
      if (client.field_1724 != null && this.isEnabled()) {
         if (!sprint.method_1434()) {
            sprint.method_23481(true);
         }

         this.forced = true;
      } else if (this.forced) {
         this.forced = false;
         if ((Boolean)client.field_1690.method_42450().method_41753()) {
            if (sprint.method_1434()) {
               sprint.method_23481(true);
            }
         } else {
            class_304.method_1424();
         }
      }
   }

   @Override
   protected List<String> lines(boolean preview) {
      return !this.showLabel.on() && !preview ? List.of() : List.of(class_1074.method_4662("pvphud.sprint.toggled", new Object[0]));
   }
}
