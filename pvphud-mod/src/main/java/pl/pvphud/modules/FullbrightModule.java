package pl.pvphud.modules;

import net.minecraft.item.Items;
import net.minecraft.text.Text;
import pl.pvphud.compat.Compat;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;

/** Pełna jasność bez mikstury widzenia w ciemności (klawisz G). */
public class FullbrightModule extends Module {
    private final SliderSetting strength = add(new SliderSetting("brightness", Section.GENERAL, 100, 1500, 50, 1000, SliderSetting::percent));

    public FullbrightModule() {
        super("fullbright", Category.VISUAL, Items.LANTERN, false);
    }

    public float gamma(float vanilla) {
        return isEnabled() ? Math.max(vanilla, strength.f() / 100f) : vanilla;
    }

    /** Przełączenie klawiszem z komunikatem nad paskiem przedmiotów. */
    public void toggleWithMessage() {
        toggle();
        Compat.actionBar(Text.translatable("pvphud.toggled", name(),
                Text.translatable(isEnabled() ? "pvphud.enabled_short" : "pvphud.disabled_short")));
    }
}
