package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.List;

public class SpeedModule extends TextModule {
    private final ChoiceSetting unit = add(new ChoiceSetting("speed_unit", Section.GENERAL, 0, "bps", "kmh"));
    private final double[] samples = new double[10];
    private int index;
    private double lastX = Double.NaN, lastZ;

    public SpeedModule() {
        super("speed", Category.HUD, Items.FEATHER, false, Pos.top(0, 20), false);
    }

    @Override
    public void tick(MinecraftClient client) {
        if (client.player == null) {
            lastX = Double.NaN;
            return;
        }
        double x = client.player.getX(), z = client.player.getZ();
        double d = Double.isNaN(lastX) ? 0 : Math.sqrt((x - lastX) * (x - lastX) + (z - lastZ) * (z - lastZ));
        if (d > 20) d = 0; // teleport
        samples[index] = d;
        index = (index + 1) % samples.length;
        lastX = x;
        lastZ = z;
    }

    @Override
    protected List<String> lines(boolean preview) {
        double sum = 0;
        for (double s : samples) sum += s;
        double bps = sum / samples.length * 20;
        return List.of(unit.is("kmh") ? String.format("%.1f km/h", bps * 3.6) : String.format("%.2f b/s", bps));
    }
}
