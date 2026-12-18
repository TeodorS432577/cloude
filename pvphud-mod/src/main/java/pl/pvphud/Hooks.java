package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.module.Modules;
import pl.pvphud.modules.CpsModule;

/** Punkty wywoływane z mixinów (mixiny są osobne dla każdej wersji gry). */
public final class Hooks {
    private Hooks() {
    }

    public static double fov(double fov) {
        return Modules.ZOOM.apply(fov);
    }

    public static boolean hideHurtCam() {
        return Modules.NO_HURT_CAM.isEnabled();
    }

    public static void mouseButton(int button, int action) {
        if (action == GLFW.GLFW_PRESS && MinecraftClient.getInstance().currentScreen == null) CpsModule.click(button);
    }

    public static boolean scroll(double amount) {
        return MinecraftClient.getInstance().currentScreen == null && Modules.ZOOM.scroll(amount);
    }

    public static boolean hideVanillaCrosshair() {
        return Modules.CROSSHAIR.replacesVanilla();
    }

    public static boolean hideVanillaEffects() {
        return Modules.POTIONS.hidesVanilla();
    }

    public static float gamma(float gamma) {
        return Modules.FULLBRIGHT.gamma(gamma);
    }

    public static float fireOffset() {
        return Modules.LOW_FIRE.offset();
    }
}
