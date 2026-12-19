package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting;

public class SpeedModule extends TextModule {
   private final ChoiceSetting unit = this.add(new ChoiceSetting("speed_unit", Setting.Section.GENERAL, 0, "bps", "kmh"));
   private final double[] samples = new double[10];
   private int index;
   private double lastX = Double.NaN;
   private double lastZ;

   public SpeedModule() {
      super("speed", Category.HUD, class_1802.field_8153, false, Pos.top(0, 20), false);
   }

   @Override
   public void tick(class_310 client) {
      if (client.field_1724 == null) {
         this.lastX = Double.NaN;
      } else {
         double x = client.field_1724.method_23317();
         double z = client.field_1724.method_23321();
         double d = Double.isNaN(this.lastX) ? 0.0 : Math.sqrt((x - this.lastX) * (x - this.lastX) + (z - this.lastZ) * (z - this.lastZ));
         if (d > 20.0) {
            d = 0.0;
         }

         this.samples[this.index] = d;
         this.index = (this.index + 1) % this.samples.length;
         this.lastX = x;
         this.lastZ = z;
      }
   }

   @Override
   protected List<String> lines(boolean preview) {
      double sum = 0.0;

      for (double s : this.samples) {
         sum += s;
      }

      double bps = sum / this.samples.length * 20.0;
      return List.of(this.unit.is("kmh") ? String.format("%.1f km/h", bps * 3.6) : String.format("%.2f b/s", bps));
   }
}
