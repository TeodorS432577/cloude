package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;

import java.util.List;

public class FpsModule extends TextModule {
    public FpsModule() {
        super("fps", Category.HUD, Items.COMPARATOR, true, Pos.topRight(2, 20), false);
    }

    @Override
    protected List<String> lines(boolean preview) {
        return List.of(MinecraftClient.getInstance().getCurrentFps() + " FPS");
    }
}
