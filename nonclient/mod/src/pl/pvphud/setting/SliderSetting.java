package pl.pvphud.setting;

import java.util.function.DoubleFunction;

public class SliderSetting extends Setting<Double> {
   public final double min;
   public final double max;
   public final double step;
   private final double def;
   private final DoubleFunction<String> format;

   public SliderSetting(String id, Setting.Section section, double min, double max, double step, double def, DoubleFunction<String> format) {
      super(id, section);
      this.min = min;
      this.max = max;
      this.step = step;
      this.def = def;
      this.format = format;
   }

   public Double get() {
      return this.raw() instanceof Number n ? this.clamp(n.doubleValue()) : this.def;
   }

   public float f() {
      return this.get().floatValue();
   }

   public int i() {
      return (int)Math.round(this.get());
   }

   public void set(double value) {
      double snapped = Math.round((value - this.min) / this.step) * this.step + this.min;
      this.store(this.clamp(Math.round(snapped * 1000.0) / 1000.0));
   }

   public double fraction() {
      return (this.get() - this.min) / (this.max - this.min);
   }

   public void setFraction(double f) {
      this.set(this.min + Math.max(0.0, Math.min(1.0, f)) * (this.max - this.min));
   }

   public String display() {
      return this.format.apply(this.get());
   }

   private double clamp(double v) {
      return Math.max(this.min, Math.min(this.max, v));
   }

   public static String percent(double v) {
      return Math.round(v) + "%";
   }

   public static String times(double v) {
      return String.format("%.2fx", v);
   }

   public static String integer(double v) {
      return String.valueOf(Math.round(v));
   }
}
