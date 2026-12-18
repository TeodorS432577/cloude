package pl.pvphud.compat.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvphud.Hooks;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    /** Zoom: zmienia tylko pole widzenia świata, ręka zostaje bez zmian. */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pvphud$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (changingFov) cir.setReturnValue((float) Hooks.fov(cir.getReturnValue()));
    }

    /** Wyłącza bujanie kamery po otrzymaniu obrażeń. */
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void pvphud$hurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (Hooks.hideHurtCam()) ci.cancel();
    }
}
