package pl.pvphud.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import pl.pvphud.Config;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Search;
import pl.pvphud.setting.Setting;

public abstract class Module {
   public final String id;
   public final Category category;
   private final class_1792 iconItem;
   private final boolean defaultEnabled;
   private final List<Setting<?>> settings = new ArrayList<>();
   private class_1799 icon;

   protected Module(String id, Category category, class_1792 icon, boolean defaultEnabled) {
      this.id = id;
      this.category = category;
      this.iconItem = icon;
      this.defaultEnabled = defaultEnabled;
   }

   public Config.ModuleData data() {
      return Config.get().module(this.id);
   }

   public boolean isEnabled() {
      Boolean e = this.data().enabled;
      return e != null ? e : this.defaultEnabled;
   }

   public void setEnabled(boolean enabled) {
      this.data().enabled = enabled;
   }

   public void toggle() {
      this.setEnabled(!this.isEnabled());
   }

   public class_2561 name() {
      return class_2561.method_43471("pvphud.module." + this.id);
   }

   public class_2561 description() {
      return class_2561.method_43471("pvphud.module." + this.id + ".desc");
   }

   public class_1799 icon() {
      if (this.icon == null) {
         this.icon = new class_1799(this.iconItem);
      }

      return this.icon;
   }

   protected <S extends Setting<?>> S add(S setting) {
      setting.bind(this);
      this.settings.add(setting);
      return setting;
   }

   public List<Setting<?>> settings() {
      return Collections.unmodifiableList(this.settings);
   }

   public void resetSettings() {
      this.data().values.clear();
   }

   public int previewHeight() {
      return 0;
   }

   public void renderPreview(Gfx g, int centerX, int centerY) {
   }

   public void tick(class_310 client) {
   }

   public boolean matches(String query) {
      if (query.isEmpty()) {
         return true;
      } else if (!Search.contains(this.name().getString(), query)
         && !Search.contains(this.description().getString(), query)
         && !Search.contains(this.category.title().getString(), query)
         && !Search.contains(this.id, query)) {
         for (Setting<?> s : this.settings) {
            if (Search.contains(s.name().getString(), query)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public Setting<?> matchingSetting(String query) {
      if (!query.isEmpty() && !Search.contains(this.name().getString(), query) && !Search.contains(this.description().getString(), query)) {
         for (Setting<?> s : this.settings) {
            if (Search.contains(s.name().getString(), query)) {
               return s;
            }
         }

         return null;
      } else {
         return null;
      }
   }
}
