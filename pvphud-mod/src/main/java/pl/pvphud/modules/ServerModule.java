package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;

import java.util.List;

public class ServerModule extends TextModule {
    public ServerModule() {
        super("server", Category.HUD, Items.NAME_TAG, false, Pos.top(0, 38), false);
    }

    @Override
    protected List<String> lines(boolean preview) {
        ServerInfo info = MinecraftClient.getInstance().getCurrentServerEntry();
        return List.of(info != null ? info.address : I18n.translate("pvphud.singleplayer"));
    }
}
