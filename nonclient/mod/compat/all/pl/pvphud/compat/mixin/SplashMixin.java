package pl.pvphud.compat.mixin;

import net.minecraft.class_4008;
import net.minecraft.class_8519;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvphud.Hooks;

/** Usuwa zolty napis (splash) z menu glownego. */
@Mixin(class_4008.class)
public class SplashMixin {
   @Inject(method = "method_18174()Lnet/minecraft/class_8519;", at = @At("HEAD"), cancellable = true)
   private void pvphud$noSplash(CallbackInfoReturnable<class_8519> cir) {
      if (Hooks.hideSplash()) {
         cir.setReturnValue(null);
      }
   }
}
