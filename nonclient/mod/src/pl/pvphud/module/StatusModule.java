package pl.pvphud.module;

import java.util.List;
import net.minecraft.class_1792;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

/**
 * Mod z prostym wskaznikiem HUD (jedna linia tekstu), ktory mozna przesuwac
 * i stylowac w edytorze HUD jak kazdy inny element.
 */
public abstract class StatusModule extends TextModule {
   public final BoolSetting showHud;

   protected StatusModule(String id, Category category, class_1792 icon, boolean defaultEnabled, Pos defaultPos, boolean defaultShowHud) {
      super(id, category, icon, defaultEnabled, defaultPos, false);
      this.showHud = this.add(new BoolSetting("show_hud", Setting.Section.GENERAL, defaultShowHud));
   }

   @Override
   public boolean hudShown() {
      return this.isEnabled() && this.showHud.on();
   }

   @Override
   public void showOnHud() {
      this.setEnabled(true);
      this.showHud.set(true);
   }

   /** Tekst wskaznika albo null, gdy nie ma czego pokazac. */
   protected abstract String status(boolean preview);

   @Override
   protected List<String> lines(boolean preview) {
      if (!this.showHud.on() && !preview) {
         return List.of();
      } else {
         String s = this.status(preview);
         return s != null && !s.isEmpty() ? List.of(s) : List.of();
      }
   }

   /** Pozycja domyslna: kolumna przy prawej krawedzi, na srodku wysokosci ekranu. */
   protected static Pos rightColumn(int slot) {
      return new Pos(2, 2, 1, -66 + slot * 18);
   }
}
