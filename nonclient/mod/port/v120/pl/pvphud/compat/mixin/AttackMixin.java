package pl.pvphud.compat.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

@Mixin({class_636.class})
public class AttackMixin {
   @Inject(
      method = {"method_2918(Lnet/minecraft/class_1657;Lnet/minecraft/class_1297;)V"},
      at = {@At("HEAD")}
   )
   private void pvphud$attack(class_1657 player, class_1297 target, CallbackInfo ci) {
      Hooks.attack(target);
   }
}
