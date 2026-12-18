package pl.pvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.gui.EditorScreen;
import pl.pvphud.gui.HudRenderer;
import pl.pvphud.gui.WaypointsScreen;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;

public class PvpHudClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("pvphud");
    private static final String CATEGORY = "category.pvphud";

    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;
    public static KeyBinding fullbrightKey;
    public static KeyBinding waypointAddKey;
    public static KeyBinding waypointListKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        pl.pvphud.compat.Gfx.smoothFont = Modules.GENERAL.smoothFont::on;

        menuKey = Compat.registerKey("key.pvphud.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY);
        zoomKey = Compat.registerKey("key.pvphud.zoom", GLFW.GLFW_KEY_C, CATEGORY);
        fullbrightKey = Compat.registerKey("key.pvphud.fullbright", GLFW.GLFW_KEY_G, CATEGORY);
        waypointAddKey = Compat.registerKey("key.pvphud.waypoint_add", GLFW.GLFW_KEY_B, CATEGORY);
        waypointListKey = Compat.registerKey("key.pvphud.waypoint_list", GLFW.GLFW_KEY_N, CATEGORY);

        ClientTickEvents.END_CLIENT_TICK.register(PvpHudClient::tick);
        Compat.registerHud(HudRenderer::renderGame);
        Compat.registerWorldRender();

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) {
                Modules.COMBO.onAttack(entity);
                Modules.REACH.onAttack();
            }
            return ActionResult.PASS;
        });
    }

    private static void tick(MinecraftClient client) {
        boolean inGame = client.player != null && client.currentScreen == null;
        while (menuKey.wasPressed()) {
            if (inGame) BaseScreen.open(new EditorScreen(null));
        }
        while (fullbrightKey.wasPressed()) {
            if (inGame) Modules.FULLBRIGHT.toggleWithMessage();
        }
        while (waypointAddKey.wasPressed()) {
            if (inGame && Modules.WAYPOINTS.isEnabled()) Modules.WAYPOINTS.addHere(client);
        }
        while (waypointListKey.wasPressed()) {
            if (inGame) BaseScreen.open(new WaypointsScreen(null));
        }
        Modules.ZOOM.update(client, Compat.isHeld(zoomKey));
        for (Module m : Modules.ALL) m.tick(client);
    }
}
