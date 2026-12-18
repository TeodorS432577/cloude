package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.List;

/** Sprint włączony cały czas; opcjonalnie napis na ekranie. */
public class ToggleSprintModule extends TextModule {
    private final BoolSetting showLabel = add(new BoolSetting("show_label", Section.GENERAL, true));
    private boolean forced;

    public ToggleSprintModule() {
        super("toggle_sprint", Category.PVP, Items.SUGAR, true, Pos.topLeft(2, 52), true);
    }

    @Override
    public void tick(MinecraftClient client) {
        KeyBinding sprint = client.options.sprintKey;
        if (client.player != null && isEnabled()) {
            if (!sprint.isPressed()) sprint.setPressed(true);
            forced = true;
        } else if (forced) {
            forced = false;
            if (client.options.getSprintToggled().getValue()) {
                // w trybie "przełącz" z ustawień gry ponowne wciśnięcie wyłącza sprint
                if (sprint.isPressed()) sprint.setPressed(true);
            } else {
                KeyBinding.updatePressedStates();
            }
        }
    }

    @Override
    protected List<String> lines(boolean preview) {
        if (!showLabel.on() && !preview) return List.of();
        return List.of(I18n.translate("pvphud.sprint.toggled"));
    }
}
