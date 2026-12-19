package pl.pvphud.modules;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting;

public class CoordsModule extends TextModule {
   private final BoolSetting direction = this.add(new BoolSetting("show_direction", Setting.Section.GENERAL, true));
   private final BoolSetting biome = this.add(new BoolSetting("show_biome", Setting.Section.GENERAL, false));
   private final ChoiceSetting precision = this.add(new ChoiceSetting("coords_precision", Setting.Section.GENERAL, 1, "whole", "one_decimal"));

   public CoordsModule() {
      super("coords", Category.HUD, class_1802.field_8251, true, Pos.topLeft(2, 2), false);
   }

   @Override
   protected List<String> lines(boolean preview) {
      class_746 p = class_310.method_1551().field_1724;
      double x = p != null ? p.method_23317() : 0.0;
      double y = p != null ? p.method_23318() : 64.0;
      double z = p != null ? p.method_23321() : 0.0;
      String f = this.precision.is("whole") ? "%.0f" : "%.1f";
      List<String> out = new ArrayList<>();
      out.add("X: " + String.format(f, x));
      out.add("Y: " + String.format(f, y));
      out.add("Z: " + String.format(f, z));
      if (this.direction.on()) {
         String dir = p != null ? p.method_5735().method_15434() : "north";
         out.add(class_1074.method_4662("pvphud.facing", new Object[]{class_1074.method_4662("pvphud.dir." + dir, new Object[0])}));
      }

      class_638 world = class_310.method_1551().field_1687;
      if (this.biome.on() && p != null && world != null) {
         world.method_23753(p.method_24515())
            .method_40230()
            .ifPresent(
               key -> {
                  class_2960 id = key.method_29177();
                  out.add(
                     class_1074.method_4662(
                        "pvphud.biome", new Object[]{class_1074.method_4662("biome." + id.method_12836() + "." + id.method_12832(), new Object[0])}
                     )
                  );
               }
            );
      }

      return out;
   }
}
