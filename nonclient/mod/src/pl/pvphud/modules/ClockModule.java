package pl.pvphud.modules;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1802;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public class ClockModule extends TextModule {
   private final BoolSetting hours24 = this.add(new BoolSetting("clock_24h", Setting.Section.GENERAL, true));
   private final BoolSetting seconds = this.add(new BoolSetting("clock_seconds", Setting.Section.GENERAL, false));

   public ClockModule() {
      super("clock", Category.HUD, class_1802.field_8557, false, Pos.top(0, 2), false);
   }

   @Override
   protected List<String> lines(boolean preview) {
      String pattern = (this.hours24.on() ? "HH:mm" : "h:mm") + (this.seconds.on() ? ":ss" : "") + (this.hours24.on() ? "" : " a");
      return List.of(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)));
   }
}
