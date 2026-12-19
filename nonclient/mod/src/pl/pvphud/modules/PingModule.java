package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_640;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public class PingModule extends TextModule {
   private final BoolSetting label = this.add(new BoolSetting("ping_label", Setting.Section.GENERAL, true));
   private final BoolSetting quality = this.add(new BoolSetting("ping_quality", Setting.Section.GENERAL, true));

   public PingModule() {
      super("ping", Category.HUD, class_1802.field_8449, true, Pos.topRight(2, 2), false);
   }

   @Override
   protected List<String> lines(boolean preview) {
      class_310 c = class_310.method_1551();
      int ping = 0;
      if (c.field_1724 != null && c.method_1562() != null) {
         class_640 e = c.method_1562().method_2871(c.field_1724.method_5667());
         if (e != null) {
            ping = e.method_2959();
         }
      }

      String value = ping + " ms";
      if (this.quality.on()) {
         String color = ping < 60 ? "§a" : (ping < 120 ? "§e" : (ping < 200 ? "§6" : "§c"));
         value = color + value + "§r";
      }

      return List.of(this.label.on() ? "Ping: " + value : value);
   }
}
