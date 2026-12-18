package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.HudModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.ArrayList;
import java.util.List;

/** Aktywne efekty mikstur z ikoną i pozostałym czasem. */
public class PotionModule extends HudModule {
    private static final int ROW = 22;

    private final BoolSetting icons = add(new BoolSetting("show_icons", Section.GENERAL, true));
    private final BoolSetting level = add(new BoolSetting("show_level", Section.GENERAL, true));
    private final BoolSetting blink = add(new BoolSetting("blink_ending", Section.GENERAL, true));
    private final BoolSetting hideVanilla = add(new BoolSetting("hide_vanilla_effects", Section.GENERAL, true));

    private final List<StatusEffectInstance> effects = new ArrayList<>();

    public PotionModule() {
        super("potions", Category.HUD, Items.POTION, true, Pos.topRight(60, 2));
    }

    @Override
    public void prepare(boolean preview) {
        effects.clear();
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null) effects.addAll(p.getStatusEffects());
        if (effects.isEmpty() && preview) {
            effects.add(new StatusEffectInstance(StatusEffects.SPEED, 20 * 90, 1));
            effects.add(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 45, 0));
        }
    }

    @Override
    public boolean visible(boolean preview) {
        return !effects.isEmpty();
    }

    private String name(StatusEffectInstance e) {
        String n = e.getEffectType().value().getName().getString();
        if (level.on() && e.getAmplifier() > 0) n += " " + I18n.translate("enchantment.level." + (e.getAmplifier() + 1));
        return n;
    }

    public boolean hidesVanilla() {
        return isEnabled() && hideVanilla.on();
    }

    private static String time(StatusEffectInstance e) {
        if (e.isInfinite()) return "∞";
        int sec = e.getDuration() / 20;
        if (sec >= 3600) return String.format("%d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60);
        return String.format("%02d:%02d", sec / 60, sec % 60);
    }

    private int iconSpace() {
        return icons.on() ? 22 : 0;
    }

    private int textWidth() {
        int w = 0;
        for (StatusEffectInstance e : effects) w = Math.max(w, Math.max(Gfx.textWidth(name(e)), Gfx.textWidth(time(e))));
        return w;
    }

    @Override
    public int width(boolean preview) {
        return 5 + iconSpace() + textWidth() + 5;
    }

    @Override
    public int height(boolean preview) {
        return Math.max(1, effects.size()) * ROW + 4;
    }

    @Override
    public void render(Gfx g, boolean preview) {
        int w = width(preview);
        drawBackground(g, 0, 0, w, height(preview));
        boolean right = align() == RIGHT;
        int iconX = right ? w - 4 - 18 : 4;
        for (int i = 0; i < effects.size(); i++) {
            StatusEffectInstance e = effects.get(i);
            int y = 2 + i * ROW;
            if (blink.on() && !e.isInfinite() && e.getDuration() < 200 && (e.getDuration() / 5) % 2 == 0) continue;
            if (icons.on()) g.effectIcon(e.getEffectType(), iconX, y + 2, 18);
            String n = name(e), t = time(e);
            int areaX = right ? 5 : 5 + iconSpace();
            int areaW = textWidth();
            drawText(g, n, right ? areaX + areaW - Gfx.textWidth(n) : areaX, y + 2);
            drawText(g, t, right ? areaX + areaW - Gfx.textWidth(t) : areaX, y + 12);
        }
    }
}
