package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Util;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;

/** Zoom pod klawiszem (domyślnie C); kółkiem myszy zmienia się przybliżenie. */
public class ZoomModule extends Module {
    private final SliderSetting level = add(new SliderSetting("zoom_level", Section.GENERAL, 2, 10, 0.5, 4,
            v -> String.format("%.1fx", v)));
    private final BoolSetting smoothCamera = add(new BoolSetting("smooth_camera", Section.GENERAL, true));
    private final BoolSetting scroll = add(new BoolSetting("scroll_zoom", Section.GENERAL, true));
    private final BoolSetting animation = add(new BoolSetting("zoom_animation", Section.GENERAL, true));

    private boolean active;
    private boolean savedSmooth;
    private double factor = 4;
    private double current = 1;
    private long lastNanos = Util.getMeasuringTimeNano();

    public ZoomModule() {
        super("zoom", Category.VISUAL, Items.SPYGLASS, true);
    }

    public void update(MinecraftClient client, boolean keyDown) {
        boolean want = isEnabled() && keyDown && client.currentScreen == null && client.player != null;
        if (want && !active) {
            active = true;
            factor = level.get();
            savedSmooth = client.options.smoothCameraEnabled;
            if (smoothCamera.on()) client.options.smoothCameraEnabled = true;
        } else if (!want && active) {
            active = false;
            client.options.smoothCameraEnabled = savedSmooth;
        }
    }

    public double apply(double fov) {
        long now = Util.getMeasuringTimeNano();
        double dt = Math.min(0.1, (now - lastNanos) / 1_000_000_000.0);
        lastNanos = now;
        double target = active ? factor : 1.0;
        if (animation.on()) {
            current += (target - current) * Math.min(1.0, dt * 12.0);
            if (Math.abs(current - target) < 0.001) current = target;
        } else {
            current = target;
        }
        return fov / current;
    }

    /** true = kółko myszy zostało użyte do zoomu (nie zmienia slotu). */
    public boolean scroll(double amount) {
        if (!active || !scroll.on()) return false;
        if (amount > 0) factor *= 1.2;
        else if (amount < 0) factor /= 1.2;
        factor = Math.max(1.5, Math.min(50, factor));
        return true;
    }
}
