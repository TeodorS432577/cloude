package pl.pvphud.setting;

public class ColorSetting extends Setting<Integer> {
    /** Kolory do wyboru (RGB). */
    public static final int[] PALETTE = {
            0xFFFFFF, 0xAAAAAA, 0x99CCFF, 0x000000, 0xFF5555, 0xFFAA00,
            0xFFFF55, 0x55FF55, 0x55FFFF, 0x5599FF, 0xAA66FF, 0xFF77CC
    };

    private final int def;

    public ColorSetting(String id, Section section, int def) {
        super(id, section);
        this.def = def;
    }

    /** Kolor RGB (bez kanału alfa). */
    @Override
    public Integer get() {
        return raw() instanceof Number n ? n.intValue() & 0xFFFFFF : def;
    }

    public int argb() {
        return 0xFF000000 | get();
    }

    public void set(int rgb) {
        store(rgb & 0xFFFFFF);
    }
}
