package pl.pvphud.compat.mixin;

import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pl.pvphud.Hooks;

/** Usuwa napis z wersja gry ("Minecraft 1.21.x/Fabric (zmodyfikowane)") z lewego dolnego rogu menu glownego. */
@Mixin(class_442.class)
public class TitleVersionMixin {
   @ModifyArg(
      method = "method_25394(Lnet/minecraft/class_332;IIF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_25303(Lnet/minecraft/class_327;Ljava/lang/String;III)V"),
      index = 1
   )
   private String pvphud$noVersion(String text) {
      return Hooks.hideBottomText() ? "" : text;
   }
}
