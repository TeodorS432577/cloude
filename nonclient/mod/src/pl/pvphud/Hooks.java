package pl.pvphud;

import net.minecraft.class_1297;
import net.minecraft.class_310;
import pl.pvphud.module.Modules;
import pl.pvphud.modules.CpsModule;

public final class Hooks {
   public static float lastFov = 70.0F;

   private Hooks() {
   }

   public static double fov(double fov) {
      double result = Modules.ZOOM.apply(fov);
      lastFov = (float)result;
      return result;
   }

   public static void attack(class_1297 target) {
      Modules.COMBO.onAttack(target);
      Modules.REACH.onAttack();
   }

   public static boolean hideHurtCam() {
      return Modules.NO_HURT_CAM.isEnabled();
   }

   public static void mouseButton(int button, int action) {
      if (action == 1 && class_310.method_1551().field_1755 == null) {
         CpsModule.click(button);
      }
   }

   public static boolean scroll(double amount) {
      return class_310.method_1551().field_1755 == null && Modules.ZOOM.scroll(amount);
   }

   public static boolean hideVanillaCrosshair() {
      return Modules.CROSSHAIR.replacesVanilla();
   }

   public static boolean hideVanillaEffects() {
      return Modules.POTIONS.hidesVanilla();
   }

   public static float gamma(float gamma) {
      return Modules.FULLBRIGHT.gamma(gamma);
   }

   public static float fireOffset() {
      return Modules.LOW_FIRE.offset();
   }

   public static boolean cullEntity(class_1297 entity, double camX, double camY, double camZ) {
      return Modules.OPTIMIZATION.cull(entity, camX, camY, camZ);
   }

   public static boolean dropParticle() {
      return Modules.OPTIMIZATION.dropParticle();
   }

   public static int fpsLimit(int vanilla) {
      return Modules.OPTIMIZATION.fpsLimit(vanilla);
   }

   public static boolean hideBottomText() {
      return Modules.GENERAL.hideBottomText.on();
   }

   public static boolean hideSplash() {
      return Modules.GENERAL.hideSplash.on();
   }
}
