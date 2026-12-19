package pl.pvphud.compat.mixin;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvphud.Hooks;

/** Optymalizacja: nizszy limit FPS, gdy okno jest nieaktywne (1.21 - 1.21.1). */
@Mixin(class_310.class)
public class FpsLimitMixin {
   @Inject(method = "method_16009()I", at = @At("RETURN"), cancellable = true)
   private void pvphud$fps(CallbackInfoReturnable<Integer> cir) {
      int v = cir.getReturnValue();
      int limited = Hooks.fpsLimit(v);
      if (limited != v) {
         cir.setReturnValue(limited);
      }
   }
}
