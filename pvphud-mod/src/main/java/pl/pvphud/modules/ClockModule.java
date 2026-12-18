package pl.pvphud.modules;

import net.minecraft.item.Items;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ClockModule extends TextModule {
    private final BoolSetting hours24 = add(new BoolSetting("clock_24h", Section.GENERAL, true));
    private final BoolSetting seconds = add(new BoolSetting("clock_seconds", Section.GENERAL, false));

    public ClockModule() {
        super("clock", Category.HUD, Items.CLOCK, false, Pos.top(0, 2), false);
    }

    @Override
    protected List<String> lines(boolean preview) {
        String pattern = (hours24.on() ? "HH:mm" : "h:mm") + (seconds.on() ? ":ss" : "") + (hours24.on() ? "" : " a");
        return List.of(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)));
    }
}
