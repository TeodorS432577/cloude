package pl.pvphud.compat.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    /** Własny celownik zastępuje zwykły. */
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void pvphud$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Hooks.hideVanillaCrosshair()) ci.cancel();
    }

    /** Ikony efektów gry są ukryte, gdy moduł efektów mikstur je zastępuje. */
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void pvphud$effects(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Hooks.hideVanillaEffects()) ci.cancel();
    }
}
