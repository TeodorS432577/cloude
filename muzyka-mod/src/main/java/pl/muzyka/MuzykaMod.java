package pl.muzyka;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MuzykaMod implements ModInitializer {
    public static final String ID = "muzyka";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    /** Folder z muzyką: .minecraft/config/muzyka (albo config/muzyka na serwerze). */
    public static Path folder() {
        return FabricLoader.getInstance().getConfigDir().resolve(ID);
    }

    @Override
    public void onInitialize() {
        try {
            Files.createDirectories(folder());
        } catch (IOException e) {
            LOG.error("Nie mogę utworzyć folderu {}", folder(), e);
        }
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> Komendy.zarejestruj(d));
        ServerPlayConnectionEvents.DISCONNECT.register((h, server) -> Odtwarzacz.zatrzymaj(h.player.getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> Odtwarzacz.zatrzymajWszystko());
    }
}
