package pl.pvphud.modules;

import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;

/** Gładka czcionka (Poppins) w HUD i menu zamiast pikselowej. */
public class SmoothFontModule extends Module {
    public SmoothFontModule() {
        super("smooth_font", Category.VISUAL, Items.WRITABLE_BOOK, true);
    }
}
