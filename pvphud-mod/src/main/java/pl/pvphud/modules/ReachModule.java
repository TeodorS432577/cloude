package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Items;
import net.minecraft.util.Util;
import net.minecraft.util.hit.EntityHitResult;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.List;

/** Odległość ostatniego uderzenia od oczu gracza. */
public class ReachModule extends TextModule {
    private final ChoiceSetting decimals = add(new ChoiceSetting("reach_decimals", Section.GENERAL, 1, "one_decimal", "two_decimals"));
    private double reach;
    private long time;

    public ReachModule() {
        super("reach", Category.PVP, Items.BOW, false, Pos.bottom(0, 84), false);
    }

    public void onAttack() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && c.crosshairTarget instanceof EntityHitResult hit) {
            reach = c.player.getEyePos().distanceTo(hit.getPos());
            time = Util.getMeasuringTimeMs();
        }
    }

    @Override
    protected List<String> lines(boolean preview) {
        boolean fresh = Util.getMeasuringTimeMs() - time < 3000 && time > 0;
        double r = fresh ? reach : (preview ? 3.05 : -1);
        if (r < 0) return List.of(I18n.translate("pvphud.reach.none"));
        String value = String.format(decimals.is("two_decimals") ? "%.2f" : "%.1f", r);
        return List.of(I18n.translate("pvphud.reach.value", value));
    }
}
