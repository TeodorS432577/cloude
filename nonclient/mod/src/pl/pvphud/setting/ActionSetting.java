package pl.pvphud.setting;

import java.util.function.Supplier;
import net.minecraft.class_2561;

public class ActionSetting extends Setting<Void> {
   private final Supplier<class_2561> label;
   private final Runnable action;

   public ActionSetting(String id, Setting.Section section, Supplier<class_2561> label, Runnable action) {
      super(id, section);
      this.label = label;
      this.action = action;
   }

   public class_2561 label() {
      return this.label.get();
   }

   public void run() {
      this.action.run();
   }

   public Void get() {
      return null;
   }
}
