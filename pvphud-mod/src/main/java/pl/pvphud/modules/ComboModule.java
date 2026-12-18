package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Util;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.List;

/** Liczy trafienia z rzędu; zeruje się, gdy oberwiesz albo przez 3 s nikogo nie trafisz. */
public class ComboModule extends TextModule {
    private final BoolSetting hideZero = add(new BoolSetting("hide_zero", Section.GENERAL, false));
    private int combo;
    private long lastHit;
    private int lastHurtTime;

    public ComboModule() {
        super("combo", Category.PVP, Items.DIAMOND_SWORD, false, Pos.bottom(0, 66), false);
    }

    public void onAttack(Entity target) {
        if (target instanceof LivingEntity living && living.hurtTime == 0) {
            combo++;
            lastHit = Util.getMeasuringTimeMs();
        }
    }

    @Override
    public void tick(MinecraftClient client) {
        if (client.player == null) {
            combo = 0;
            return;
        }
        int hurt = client.player.hurtTime;
        if (hurt > lastHurtTime) combo = 0;
        lastHurtTime = hurt;
        if (Util.getMeasuringTimeMs() - lastHit > 3000) combo = 0;
    }

    @Override
    protected List<String> lines(boolean preview) {
        int c = preview && combo == 0 ? 3 : combo;
        if (c == 0) return hideZero.on() ? List.of() : List.of(I18n.translate("pvphud.combo.none"));
        return List.of(I18n.translate("pvphud.combo.value", c));
    }
}
