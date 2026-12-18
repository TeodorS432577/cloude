package pl.pvphud.compat;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.Projection;

import java.nio.file.Path;
import java.util.function.Consumer;

/** Pozostałe rzeczy zależne od wersji gry. */
public final class Compat {
    private Compat() {
    }

    public static KeyBinding registerKey(String translationKey, int glfwKey, String category) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(translationKey, InputUtil.Type.KEYSYM, glfwKey, category));
    }

    public static void registerHud(Consumer<Gfx> renderer) {
        HudElementRegistry.addLast(Identifier.of("nonclient", "hud"), (ctx, tickCounter) -> renderer.accept(new Gfx(ctx)));
    }

    /** Zapamiętuje macierze kamery z każdej klatki (do rzutowania waypointów na ekran). */
    public static void registerWorldRender() {
        WorldRenderEvents.LAST.register(ctx -> {
            Vec3d cam = ctx.camera().getPos();
            Projection.update(new Matrix4f(ctx.projectionMatrix()), new Matrix4f(ctx.positionMatrix()), cam.x, cam.y, cam.z);
        });
    }

    /** Tu macierze przychodzą z WorldRenderEvents, więc nic nie trzeba liczyć. */
    public static void updateProjectionFromCamera() {
    }

    /** Fizyczny stan klawisza (działa także przy konflikcie z innym skrótem). */
    public static boolean isHeld(KeyBinding binding) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        if (key.equals(InputUtil.UNKNOWN_KEY)) return false;
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
        }
        return InputUtil.isKeyPressed(window, key.getCode());
    }

    public static boolean matches(KeyBinding binding, int keyCode) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        return key.getCategory() == InputUtil.Type.KEYSYM && key.getCode() == keyCode;
    }

    /** Komunikat nad paskiem przedmiotów. */
    public static void actionBar(Text text) {
        MinecraftClient.getInstance().inGameHud.setOverlayMessage(text, false);
    }

    /** Y pierwszego wolnego bloku nad powierzchnią (z wodą i liśćmi). */
    public static int topY(World world, int x, int z) {
        return world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z);
    }

    /** Nazwa folderu świata jednoosobowego albo null. */
    public static String singleplayerWorld() {
        IntegratedServer server = MinecraftClient.getInstance().getServer();
        if (server == null) return null;
        Path root = server.getSavePath(WorldSavePath.ROOT).normalize();
        return root.getFileName() != null ? root.getFileName().toString() : server.getSaveProperties().getLevelName();
    }
}
