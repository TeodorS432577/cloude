package pl.pvphud.compat.mixin;

import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

/** Optymalizacja: ogranicza liczbe czasteczek. */
@Mixin(class_702.class)
public class ParticleLimitMixin {
   @Inject(method = "method_3058(Lnet/minecraft/class_703;)V", at = @At("HEAD"), cancellable = true)
   private void pvphud$limit(class_703 particle, CallbackInfo ci) {
      if (Hooks.dropParticle()) {
         ci.cancel();
      }
   }
}
