package pl.pvphud.modules;

import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_642;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;

public class ServerModule extends TextModule {
   public ServerModule() {
      super("server", Category.HUD, class_1802.field_8448, false, Pos.top(0, 38), false);
   }

   @Override
   protected List<String> lines(boolean preview) {
      class_642 info = class_310.method_1551().method_1558();
      return List.of(info != null ? info.field_3761 : class_1074.method_4662("pvphud.singleplayer", new Object[0]));
   }
}
