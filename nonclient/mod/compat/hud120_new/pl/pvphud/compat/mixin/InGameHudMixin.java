package pl.pvphud.compat.mixin;

import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin(class_329.class)
public class InGameHudMixin {
   @Inject(method = "method_1736(Lnet/minecraft/class_332;F)V", at = @At("HEAD"), cancellable = true)
   private void pvphud$crosshair(class_332 context, float tickDelta, CallbackInfo ci) {
      if (Hooks.hideVanillaCrosshair()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1765(Lnet/minecraft/class_332;F)V", at = @At("HEAD"), cancellable = true)
   private void pvphud$effects(class_332 context, float tickDelta, CallbackInfo ci) {
      if (Hooks.hideVanillaEffects()) {
         ci.cancel();
      }
   }
}
