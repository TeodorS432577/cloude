package pl.pvphud.setting;

import net.minecraft.class_2561;
import pl.pvphud.module.Module;

public abstract class Setting<T> {
   public final String id;
   public final Setting.Section section;
   protected Module owner;

   protected Setting(String id, Setting.Section section) {
      this.id = id;
      this.section = section;
   }

   public void bind(Module module) {
      this.owner = module;
   }

   public class_2561 name() {
      return class_2561.method_43471("pvphud.setting." + this.id);
   }

   protected Object raw() {
      return this.owner.data().values.get(this.id);
   }

   protected void store(Object value) {
      this.owner.data().values.put(this.id, value);
   }

   public void reset() {
      this.owner.data().values.remove(this.id);
   }

   public abstract T get();

   public static enum Section {
      GENERAL,
      STYLE;
   }
}
