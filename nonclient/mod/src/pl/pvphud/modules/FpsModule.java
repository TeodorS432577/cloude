package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;

public class FpsModule extends TextModule {
   public FpsModule() {
      super("fps", Category.HUD, class_1802.field_8857, true, Pos.topRight(2, 20), false);
   }

   @Override
   protected List<String> lines(boolean preview) {
      return List.of(class_310.method_1551().method_47599() + " FPS");
   }
}
