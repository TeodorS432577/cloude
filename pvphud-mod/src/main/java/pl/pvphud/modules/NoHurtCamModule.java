package pl.pvphud.modules;

import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;

/** Kamera nie buja się po otrzymaniu obrażeń. */
public class NoHurtCamModule extends Module {
    public NoHurtCamModule() {
        super("no_hurt_cam", Category.VISUAL, Items.SHIELD, false);
    }
}
