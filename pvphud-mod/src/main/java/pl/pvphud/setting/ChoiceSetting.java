package pl.pvphud.setting;

import net.minecraft.text.Text;

public class ChoiceSetting extends Setting<Integer> {
    private final String[] options;
    private final int def;

    public ChoiceSetting(String id, Section section, int def, String... options) {
        super(id, section);
        this.options = options;
        this.def = def;
    }

    @Override
    public Integer get() {
        if (raw() instanceof Number n) {
            int i = n.intValue();
            if (i >= 0 && i < options.length) return i;
        }
        return def;
    }

    public boolean is(String option) {
        return options[get()].equals(option);
    }

    public void next() {
        store((get() + 1) % options.length);
    }

    public void previous() {
        store((get() + options.length - 1) % options.length);
    }

    public Text label() {
        return Text.translatable("pvphud.choice." + options[get()]);
    }
}
