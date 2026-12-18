package pl.pvphud.setting;

public class BoolSetting extends Setting<Boolean> {
    private final boolean def;

    public BoolSetting(String id, Section section, boolean def) {
        super(id, section);
        this.def = def;
    }

    @Override
    public Boolean get() {
        return raw() instanceof Boolean b ? b : def;
    }

    public boolean on() {
        return get();
    }

    public void set(boolean value) {
        store(value);
    }

    public void toggle() {
        set(!get());
    }
}
