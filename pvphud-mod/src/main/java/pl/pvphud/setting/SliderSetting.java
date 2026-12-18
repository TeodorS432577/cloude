package pl.pvphud.setting;

import java.util.function.DoubleFunction;

public class SliderSetting extends Setting<Double> {
    public final double min;
    public final double max;
    public final double step;
    private final double def;
    private final DoubleFunction<String> format;

    public SliderSetting(String id, Section section, double min, double max, double step, double def,
                         DoubleFunction<String> format) {
        super(id, section);
        this.min = min;
        this.max = max;
        this.step = step;
        this.def = def;
        this.format = format;
    }

    @Override
    public Double get() {
        return raw() instanceof Number n ? clamp(n.doubleValue()) : def;
    }

    public float f() {
        return get().floatValue();
    }

    public int i() {
        return (int) Math.round(get());
    }

    public void set(double value) {
        double snapped = Math.round((value - min) / step) * step + min;
        store(clamp(Math.round(snapped * 1000.0) / 1000.0));
    }

    public double fraction() {
        return (get() - min) / (max - min);
    }

    public void setFraction(double f) {
        set(min + Math.max(0, Math.min(1, f)) * (max - min));
    }

    public String display() {
        return format.apply(get());
    }

    private double clamp(double v) {
        return Math.max(min, Math.min(max, v));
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
