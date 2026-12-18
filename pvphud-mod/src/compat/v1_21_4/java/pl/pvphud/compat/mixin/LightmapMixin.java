package pl.pvphud.compat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import pl.pvphud.Hooks;

@Mixin(LightmapTextureManager.class)
public class LightmapMixin {
    /** Fullbright: podmienia jasność (gamma) używaną do liczenia oświetlenia. */
    @ModifyExpressionValue(method = "update",
            at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/option/GameOptions;getGamma()Lnet/minecraft/client/option/SimpleOption;")))
    private float pvphud$gamma(float gamma) {
        return Hooks.gamma(gamma);
    }
}
