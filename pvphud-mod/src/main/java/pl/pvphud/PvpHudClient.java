package pl.pvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PvpHudClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("pvphud");
    private static final String CATEGORY = "category.pvphud";

    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;

    private static boolean sprintForced;

    @Override
    public void onInitializeClient() {
        HudConfig.load();

        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.pvphud.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.pvphud.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(PvpHudClient::tick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> renderHud(ctx));
    }

    private static void tick(MinecraftClient client) {
        while (menuKey.wasPressed()) {
            if (client.player != null && client.currentScreen == null) client.setScreen(new HudMenuScreen());
        }

        Zoom.tick(client, isHeld(client, zoomKey));

        // Toggle sprint: klawisz sprintu jest stale "wciśnięty"
        KeyBinding sprint = client.options.sprintKey;
        if (client.player != null && HudConfig.get().toggleSprint) {
            if (!sprint.isPressed()) sprint.setPressed(true);
            sprintForced = true;
        } else if (sprintForced) {
            sprintForced = false;
            if (client.options.getSprintToggled().getValue()) {
                // w trybie "przełącz" z ustawień gry ponowne wciśnięcie wyłącza sprint
                if (sprint.isPressed()) sprint.setPressed(true);
            } else {
                KeyBinding.updatePressedStates();
            }
        }
    }

    /**
     * Sprawdza fizyczny stan klawisza. Dzięki temu zoom działa nawet wtedy, gdy ten sam klawisz
     * ma inną akcję (domyślne C to też "Zapisz pasek narzędzi" w grze).
     */
    private static boolean isHeld(MinecraftClient client, KeyBinding binding) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        if (key.equals(InputUtil.UNKNOWN_KEY)) return false;
        long window = client.getWindow().getHandle();
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
        }
        return InputUtil.isKeyPressed(window, key.getCode());
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen instanceof HudMenuScreen) return;
        if (client.getDebugHud().shouldShowDebugHud()) return;

        HudConfig cfg = HudConfig.get();
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        for (HudElement e : HudElements.ALL) {
            HudConfig.Element ec = cfg.element(e);
            if (!ec.enabled || !e.visible(client, false)) continue;
            int w = e.width(client, false);
            int h = e.height(client, false);
            e.render(ctx, client, e.screenX(ec, sw, w), e.screenY(ec, sh, h), false);
        }
    }
}
