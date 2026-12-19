package pl.pvphud.modules;

import net.minecraft.class_1802;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting;

public class GeneralModule extends Module {
   public final BoolSetting smoothFont = this.add(new BoolSetting("smooth_font", Setting.Section.GENERAL, true));
   public final BoolSetting menuBlur = this.add(new BoolSetting("menu_blur", Setting.Section.GENERAL, true));
   public final BoolSetting letterSpacing = this.add(new BoolSetting("letter_spacing", Setting.Section.GENERAL, true));
   public final BoolSetting hideSplash = this.add(new BoolSetting("hide_splash", Setting.Section.GENERAL, true));
   public final BoolSetting hideBottomText = this.add(new BoolSetting("hide_bottom_text", Setting.Section.GENERAL, true));
   public final ColorSetting accent = this.add(new ColorSetting("accent_color", Setting.Section.STYLE, 5609983));

   public GeneralModule() {
      super("general", Category.VISUAL, class_1802.field_8857, true);
   }
}
