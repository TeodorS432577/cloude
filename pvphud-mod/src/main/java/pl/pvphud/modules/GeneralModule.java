package pl.pvphud.modules;

import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting.Section;

/** Ustawienia ogólne (zakładka USTAWIENIA): czcionka, kolor menu, rozmycie. Nie ma karty w siatce modułów. */
public class GeneralModule extends Module {
    public final BoolSetting smoothFont = add(new BoolSetting("smooth_font", Section.GENERAL, true));
    public final BoolSetting menuBlur = add(new BoolSetting("menu_blur", Section.GENERAL, true));
    public final BoolSetting letterSpacing = add(new BoolSetting("letter_spacing", Section.GENERAL, true));
    public final ColorSetting accent = add(new ColorSetting("accent_color", Section.STYLE, 0x5599FF));

    public GeneralModule() {
        super("general", Category.VISUAL, Items.COMPARATOR, true);
    }
}
