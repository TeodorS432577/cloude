package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

/** Zoom pod klawiszem (domyślnie C), kółkiem myszy zmienia się przybliżenie. */
public final class Zoom {
    private static final double DEFAULT_FACTOR = 4.0;

    private static boolean active;
    private static boolean savedSmoothCamera;
    private static double factor = DEFAULT_FACTOR;
    private static double current = 1.0;
    private static long lastNanos = Util.getMeasuringTimeNano();

    private Zoom() {
    }

    public static void tick(MinecraftClient client, boolean keyDown) {
        boolean want = keyDown && client.currentScreen == null && client.player != null;
        if (want && !active) {
            active = true;
            factor = DEFAULT_FACTOR;
            savedSmoothCamera = client.options.smoothCameraEnabled;
            client.options.smoothCameraEnabled = true;
        } else if (!want && active) {
            active = false;
            client.options.smoothCameraEnabled = savedSmoothCamera;
        }
    }

    /** Wywoływane przy liczeniu FOV; płynnie dochodzi do docelowego przybliżenia. */
    public static double apply(double fov) {
        long now = Util.getMeasuringTimeNano();
        double dt = Math.min(0.1, (now - lastNanos) / 1_000_000_000.0);
        lastNanos = now;
        double target = active ? factor : 1.0;
        current += (target - current) * Math.min(1.0, dt * 12.0);
        if (Math.abs(current - target) < 0.001) current = target;
        return fov / current;
    }

    /** Zwraca true, jeśli kółko myszy zostało użyte do zoomu (wtedy nie zmienia slotu). */
    public static boolean scroll(double amount) {
        if (!active) return false;
        if (amount > 0) factor *= 1.25;
        else if (amount < 0) factor /= 1.25;
        factor = MathHelper.clamp(factor, 1.5, 50.0);
        return true;
    }
}
