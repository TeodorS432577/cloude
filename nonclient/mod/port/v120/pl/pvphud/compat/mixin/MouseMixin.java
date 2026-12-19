package pl.pvphud.compat.mixin;

import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin({class_312.class})
public class MouseMixin {
   @Inject(
      method = {"method_1601(JIII)V"},
      at = {@At("HEAD")}
   )
   private void pvphud$click(long window, int button, int action, int mods, CallbackInfo ci) {
      Hooks.mouseButton(button, action);
   }

   @Inject(
      method = {"method_1598(JDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void pvphud$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
      if (Hooks.scroll(vertical)) {
         ci.cancel();
      }
   }
}
