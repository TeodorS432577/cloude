package pl.pvphud.setting;

public class BoolSetting extends Setting<Boolean> {
   private final boolean def;

   public BoolSetting(String id, Setting.Section section, boolean def) {
      super(id, section);
      this.def = def;
   }

   public Boolean get() {
      return this.raw() instanceof Boolean b ? b : this.def;
   }

   public boolean on() {
      return this.get();
   }

   public void set(boolean value) {
      this.store(value);
   }

   public void toggle() {
      this.set(!this.get());
   }
}
