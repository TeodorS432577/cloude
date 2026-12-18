package pl.pvphud.compat.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin(InGameOverlayRenderer.class)
public class OverlayMixin {
    @Unique
    private static boolean pvphud$pushed;

    /** Niższy ogień: przesuwa nakładkę ognia w dół. */
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void pvphud$fireStart(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
        float offset = Hooks.fireOffset();
        pvphud$pushed = offset > 0;
        if (pvphud$pushed) {
            matrices.push();
            matrices.translate(0, -offset, 0);
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void pvphud$fireEnd(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
        if (pvphud$pushed) {
            matrices.pop();
            pvphud$pushed = false;
        }
    }
}
