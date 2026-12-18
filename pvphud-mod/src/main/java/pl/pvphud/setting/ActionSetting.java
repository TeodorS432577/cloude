package pl.pvphud.setting;

import net.minecraft.text.Text;

import java.util.function.Supplier;

/** Przycisk w ustawieniach (np. otwiera listę waypointów). */
public class ActionSetting extends Setting<Void> {
    private final Supplier<Text> label;
    private final Runnable action;

    public ActionSetting(String id, Section section, Supplier<Text> label, Runnable action) {
        super(id, section);
        this.label = label;
        this.action = action;
    }

    public Text label() {
        return label.get();
    }

    public void run() {
        action.run();
    }

    @Override
    public Void get() {
        return null;
    }
}
