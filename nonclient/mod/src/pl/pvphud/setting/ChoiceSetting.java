package pl.pvphud.setting;

import net.minecraft.class_2561;

public class ChoiceSetting extends Setting<Integer> {
   private final String[] options;
   private final int def;

   public ChoiceSetting(String id, Setting.Section section, int def, String... options) {
      super(id, section);
      this.options = options;
      this.def = def;
   }

   public Integer get() {
      if (this.raw() instanceof Number n) {
         int i = n.intValue();
         if (i >= 0 && i < this.options.length) {
            return i;
         }
      }

      return this.def;
   }

   public boolean is(String option) {
      return this.options[this.get()].equals(option);
   }

   public void next() {
      this.store((this.get() + 1) % this.options.length);
   }

   public void previous() {
      this.store((this.get() + this.options.length - 1) % this.options.length);
   }

   public class_2561 label() {
      return class_2561.method_43471("pvphud.choice." + this.options[this.get()]);
   }
}
