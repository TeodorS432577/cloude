package pl.pvphud.modules;

import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;

/** Obniża ogień na ekranie, gdy się palisz. */
public class LowFireModule extends Module {
    private final SliderSetting height = add(new SliderSetting("fire_offset", Section.GENERAL, 0, 100, 5, 60, SliderSetting::percent));

    public LowFireModule() {
        super("low_fire", Category.VISUAL, Items.BLAZE_POWDER, false);
    }

    public float offset() {
        return isEnabled() ? height.f() / 100f * 0.5f : 0f;
    }
}
