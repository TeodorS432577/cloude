package pl.pvphud.compat.mixin;

import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin({class_4603.class})
public class OverlayMixin {
   @Unique
   private static boolean pvphud$pushed;

   @Inject(
      method = {"method_23070(Lnet/minecraft/class_310;Lnet/minecraft/class_4587;)V"},
      at = {@At("HEAD")}
   )
   private static void pvphud$fireStart(class_310 client, class_4587 matrices, CallbackInfo ci) {
      float offset = Hooks.fireOffset();
      pvphud$pushed = offset > 0.0F;
      if (pvphud$pushed) {
         matrices.method_22903();
         matrices.method_46416(0.0F, -offset, 0.0F);
      }
   }

   @Inject(
      method = {"method_23070(Lnet/minecraft/class_310;Lnet/minecraft/class_4587;)V"},
      at = {@At("RETURN")}
   )
   private static void pvphud$fireEnd(class_310 client, class_4587 matrices, CallbackInfo ci) {
      if (pvphud$pushed) {
         matrices.method_22909();
         pvphud$pushed = false;
      }
   }
}
