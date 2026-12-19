package pl.pvphud.modules;

import net.minecraft.class_1074;
import net.minecraft.class_156;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

public class ZoomModule extends StatusModule {
   private final SliderSetting level = this.add(new SliderSetting("zoom_level", Setting.Section.GENERAL, 2.0, 10.0, 0.5, 4.0, v -> String.format("%.1fx", v)));
   private final BoolSetting smoothCamera = this.add(new BoolSetting("smooth_camera", Setting.Section.GENERAL, true));
   private final BoolSetting scroll = this.add(new BoolSetting("scroll_zoom", Setting.Section.GENERAL, true));
   private final BoolSetting animation = this.add(new BoolSetting("zoom_animation", Setting.Section.GENERAL, true));
   private boolean active;
   private boolean savedSmooth;
   private double factor = 4.0;
   private double current = 1.0;
   private long lastNanos = class_156.method_648();

   public ZoomModule() {
      super("zoom", Category.VISUAL, class_1802.field_27070, true, rightColumn(0), true);
   }

   @Override
   protected String status(boolean preview) {
      if (this.active) {
         return class_1074.method_4662("pvphud.hud.zoom", new Object[]{String.format("%.1fx", this.factor)});
      } else {
         return preview ? class_1074.method_4662("pvphud.hud.zoom", new Object[]{String.format("%.1fx", this.level.get())}) : null;
      }
   }

   public void update(class_310 client, boolean keyDown) {
      boolean want = this.isEnabled() && keyDown && client.field_1755 == null && client.field_1724 != null;
      if (want && !this.active) {
         this.active = true;
         this.factor = this.level.get();
         this.savedSmooth = client.field_1690.field_1914;
         if (this.smoothCamera.on()) {
            client.field_1690.field_1914 = true;
         }
      } else if (!want && this.active) {
         this.active = false;
         client.field_1690.field_1914 = this.savedSmooth;
      }
   }

   public double apply(double fov) {
      long now = class_156.method_648();
      double dt = Math.min(0.1, (now - this.lastNanos) / 1.0E9);
      this.lastNanos = now;
      double target = this.active ? this.factor : 1.0;
      if (this.animation.on()) {
         this.current = this.current + (target - this.current) * Math.min(1.0, dt * 12.0);
         if (Math.abs(this.current - target) < 0.001) {
            this.current = target;
         }
      } else {
         this.current = target;
      }

      return fov / this.current;
   }

   public boolean scroll(double amount) {
      if (this.active && this.scroll.on()) {
         if (amount > 0.0) {
            this.factor *= 1.2;
         } else if (amount < 0.0) {
            this.factor /= 1.2;
         }

         this.factor = Math.max(1.5, Math.min(50.0, this.factor));
         return true;
      } else {
         return false;
      }
   }
}
