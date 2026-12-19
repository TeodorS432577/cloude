package pl.pvphud.modules;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.class_156;
import net.minecraft.class_1802;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public class CpsModule extends TextModule {
   private static final Deque<Long> LEFT = new ArrayDeque<>();
   private static final Deque<Long> RIGHT = new ArrayDeque<>();
   private final BoolSetting showRight = this.add(new BoolSetting("cps_right", Setting.Section.GENERAL, true));

   public CpsModule() {
      super("cps", Category.PVP, class_1802.field_8366, true, Pos.topRight(2, 38), false);
   }

   public static void click(int button) {
      if (button == 0) {
         LEFT.addLast(class_156.method_658());
      } else if (button == 1) {
         RIGHT.addLast(class_156.method_658());
      }
   }

   public static int left() {
      return count(LEFT);
   }

   public static int right() {
      return count(RIGHT);
   }

   private static int count(Deque<Long> clicks) {
      long limit = class_156.method_658() - 1000L;

      while (!clicks.isEmpty() && clicks.peekFirst() < limit) {
         clicks.pollFirst();
      }

      return clicks.size();
   }

   @Override
   protected List<String> lines(boolean preview) {
      return List.of(this.showRight.on() ? left() + " | " + right() + " CPS" : left() + " CPS");
   }
}
