package pl.pvphud.compat.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_4604;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvphud.Hooks;

/** Optymalizacja: nie renderuje dalekich bytow. */
@Mixin(class_898.class)
public class EntityCullMixin {
   @Inject(method = "method_3950(Lnet/minecraft/class_1297;Lnet/minecraft/class_4604;DDD)Z", at = @At("RETURN"), cancellable = true)
   private void pvphud$cull(class_1297 entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ() && Hooks.cullEntity(entity, x, y, z)) {
         cir.setReturnValue(false);
      }
   }
}
