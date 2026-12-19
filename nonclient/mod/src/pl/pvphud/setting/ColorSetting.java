package pl.pvphud.setting;

public class ColorSetting extends Setting<Integer> {
   public static final int[] PALETTE = new int[]{16777215, 11184810, 10079487, 0, 16733525, 16755200, 16777045, 5635925, 5636095, 5609983, 11167487, 16742348};
   private final int def;

   public ColorSetting(String id, Setting.Section section, int def) {
      super(id, section);
      this.def = def;
   }

   public Integer get() {
      return this.raw() instanceof Number n ? n.intValue() & 16777215 : this.def;
   }

   public int argb() {
      return 0xFF000000 | this.get();
   }

   public void set(int rgb) {
      this.store(rgb & 16777215);
   }
}
