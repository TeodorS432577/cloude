package pl.pvphud.modules;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1074;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1530;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1676;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_4063;
import net.minecraft.class_4066;
import net.minecraft.class_7172;
import pl.pvphud.compat.Compat;
import pl.pvphud.module.Category;
import pl.pvphud.module.StatusModule;
import pl.pvphud.setting.ActionSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

/**
 * Optymalizacja gry:
 *  - nie renderuje dalekich przedmiotow, kul XP, pociskow i dekoracji (ramki, obrazy, stojaki);
 *    moby i gracze sa ZAWSZE widoczne,
 *  - ogranicza liczbe czasteczek,
 *  - obniza FPS, gdy okno gry nie jest aktywne (alt+tab),
 *  - jednym kliknieciem ustawia szybsze opcje grafiki w grze.
 */
public class OptimizationModule extends StatusModule {
   private static final double NO_LIMIT = 256.0;
   private final SliderSetting entityDistance = this.add(
      new SliderSetting(
         "entity_distance",
         Setting.Section.GENERAL,
         16.0,
         NO_LIMIT,
         8.0,
         64.0,
         v -> v >= NO_LIMIT ? class_1074.method_4662("pvphud.unlimited", new Object[0]) : class_1074.method_4662("pvphud.blocks", new Object[]{Math.round(v)})
      )
   );
   private final SliderSetting particles = this.add(new SliderSetting("particle_amount", Setting.Section.GENERAL, 10.0, 100.0, 10.0, 60.0, SliderSetting::percent));
   private final SliderSetting backgroundFps = this.add(
      new SliderSetting(
         "background_fps",
         Setting.Section.GENERAL,
         0.0,
         60.0,
         5.0,
         15.0,
         v -> v <= 0.0 ? class_1074.method_4662("pvphud.off", new Object[0]) : Math.round(v) + " FPS"
      )
   );
   private final ActionSetting vanilla = this.add(
      new ActionSetting(
         "optimize_vanilla", Setting.Section.GENERAL, () -> class_2561.method_43471("pvphud.optimize.apply"), OptimizationModule::applyVanillaSettings
      )
   );
   private int hidden;
   private int lastHidden;

   public OptimizationModule() {
      super("optimization", Category.VISUAL, class_1802.field_8725, true, rightColumn(5), false);
   }

   /** true = nie renderuj tego bytu (wywolywane z EntityRenderDispatcher.shouldRender). */
   public boolean cull(class_1297 entity, double camX, double camY, double camZ) {
      if (!this.isEnabled()) {
         return false;
      } else {
         double max = this.entityDistance.get();
         if (max >= NO_LIMIT) {
            return false;
         } else {
            if (!hideable(entity)) {
               return false;
            } else {
               double dx = entity.method_23317() - camX;
               double dy = entity.method_23318() - camY;
               double dz = entity.method_23321() - camZ;
               if (dx * dx + dy * dy + dz * dz > max * max) {
                  this.hidden++;
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   /** Ukrywane sa tylko obiekty: przedmioty na ziemi, kule XP, pociski (strzaly, sniezki, fajerwerki...),
    *  ramki, obrazy i stojaki na zbroje. Nigdy moby ani gracze. */
   private static boolean hideable(class_1297 e) {
      return e instanceof class_1542 || e instanceof class_1303 || e instanceof class_1676 || e instanceof class_1530 || e instanceof class_1531;
   }

   /** true = pomin te czasteczke. */
   public boolean dropParticle() {
      if (!this.isEnabled()) {
         return false;
      } else {
         double keep = this.particles.get();
         return keep < 100.0 && ThreadLocalRandom.current().nextDouble(100.0) >= keep;
      }
   }

   /** Limit FPS, gdy okno nie jest aktywne. */
   public int fpsLimit(int vanilla) {
      if (!this.isEnabled()) {
         return vanilla;
      } else {
         int bg = this.backgroundFps.i();
         if (bg > 0 && !class_310.method_1551().method_1569()) {
            return Math.min(vanilla, bg);
         } else {
            return vanilla;
         }
      }
   }

   /** Wywolywane raz na klatke (HUD): zapamietuje liczbe ukrytych bytow. */
   public void frame() {
      this.lastHidden = this.hidden;
      this.hidden = 0;
   }

   @Override
   protected String status(boolean preview) {
      return class_1074.method_4662("pvphud.hud.optimization", new Object[]{preview && this.lastHidden == 0 ? 12 : this.lastHidden});
   }

   @SuppressWarnings("unchecked")
   private static <T> void set(class_7172<T> option, Object value) {
      option.method_41748((T)value);
   }

   private static void applyVanillaSettings() {
      class_310 c = class_310.method_1551();
      class_315 o = c.field_1690;
      set(o.method_42475(), class_4066.field_18198);
      set(o.method_42435(), Boolean.FALSE);
      set(o.method_42528(), class_4063.field_18163);
      set(o.method_41805(), 1);

      o.method_1640();
      Compat.actionBar(class_2561.method_43471("pvphud.optimize.applied"));
   }
}
