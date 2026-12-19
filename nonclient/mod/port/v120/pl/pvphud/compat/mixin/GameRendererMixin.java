package pl.pvphud.compat.mixin;

import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvphud.Hooks;

@Mixin({class_757.class})
public class GameRendererMixin {
   @Inject(
      method = {"method_3196(Lnet/minecraft/class_4184;FZ)D"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void pvphud$zoom(class_4184 camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
      if (changingFov) {
         cir.setReturnValue(Hooks.fov((Double)cir.getReturnValue()));
      }
   }

   @Inject(
      method = {"method_3198(Lnet/minecraft/class_4587;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void pvphud$hurtCam(class_4587 matrices, float tickDelta, CallbackInfo ci) {
      if (Hooks.hideHurtCam()) {
         ci.cancel();
      }
   }
}
