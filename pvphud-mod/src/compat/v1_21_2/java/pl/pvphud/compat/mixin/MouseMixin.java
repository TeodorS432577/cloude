package pl.pvphud.compat.mixin;

import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void pvphud$click(long window, int button, int action, int mods, CallbackInfo ci) {
        Hooks.mouseButton(button, action);
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void pvphud$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (Hooks.scroll(vertical)) ci.cancel();
    }
}
