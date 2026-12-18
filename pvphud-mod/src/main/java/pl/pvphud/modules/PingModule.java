package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.List;

public class PingModule extends TextModule {
    private final BoolSetting label = add(new BoolSetting("ping_label", Section.GENERAL, true));
    private final BoolSetting quality = add(new BoolSetting("ping_quality", Section.GENERAL, true));

    public PingModule() {
        super("ping", Category.HUD, Items.ENDER_EYE, true, Pos.topRight(2, 2), false);
    }

    @Override
    protected List<String> lines(boolean preview) {
        MinecraftClient c = MinecraftClient.getInstance();
        int ping = 0;
        if (c.player != null && c.getNetworkHandler() != null) {
            PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
            if (e != null) ping = e.getLatency();
        }
        String value = ping + " ms";
        if (quality.on()) {
            String color = ping < 60 ? "\u00a7a" : ping < 120 ? "\u00a7e" : ping < 200 ? "\u00a76" : "\u00a7c";
            value = color + value + "\u00a7r";
        }
        return List.of(label.on() ? "Ping: " + value : value);
    }
}
