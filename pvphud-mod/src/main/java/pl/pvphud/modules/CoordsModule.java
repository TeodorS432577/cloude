package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.ArrayList;
import java.util.List;

public class CoordsModule extends TextModule {
    private final BoolSetting direction = add(new BoolSetting("show_direction", Section.GENERAL, true));
    private final BoolSetting biome = add(new BoolSetting("show_biome", Section.GENERAL, false));
    private final ChoiceSetting precision = add(new ChoiceSetting("coords_precision", Section.GENERAL, 1, "whole", "one_decimal"));

    public CoordsModule() {
        super("coords", Category.HUD, Items.COMPASS, true, Pos.topLeft(2, 2), false);
    }

    @Override
    protected List<String> lines(boolean preview) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        double x = p != null ? p.getX() : 0, y = p != null ? p.getY() : 64, z = p != null ? p.getZ() : 0;
        String f = precision.is("whole") ? "%.0f" : "%.1f";
        List<String> out = new ArrayList<>();
        out.add("X: " + String.format(f, x));
        out.add("Y: " + String.format(f, y));
        out.add("Z: " + String.format(f, z));
        if (direction.on()) {
            String dir = p != null ? p.getHorizontalFacing().asString() : "north";
            out.add(I18n.translate("pvphud.facing", I18n.translate("pvphud.dir." + dir)));
        }
        var world = MinecraftClient.getInstance().world;
        if (biome.on() && p != null && world != null) {
            world.getBiome(p.getBlockPos()).getKey().ifPresent(key -> {
                Identifier id = key.getValue();
                out.add(I18n.translate("pvphud.biome", I18n.translate("biome." + id.getNamespace() + "." + id.getPath())));
            });
        }
        return out;
    }
}
