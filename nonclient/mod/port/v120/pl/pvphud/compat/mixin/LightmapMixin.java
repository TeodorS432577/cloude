package pl.pvphud.compat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import pl.pvphud.Hooks;

@Mixin({class_765.class})
public class LightmapMixin {
   @ModifyExpressionValue(
      method = {"method_3313(F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Double;floatValue()F",
         ordinal = 0
      )},
      slice = {@Slice(
         from = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/class_315;method_42473()Lnet/minecraft/class_7172;"
         )
      )}
   )
   private float pvphud$gamma(float gamma) {
      return Hooks.gamma(gamma);
   }
}
