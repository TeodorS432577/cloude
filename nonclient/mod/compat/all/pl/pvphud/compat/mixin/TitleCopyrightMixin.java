package pl.pvphud.compat.mixin;

import java.util.ArrayList;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_7077;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

/** Usuwa napis "Prawa autorskie Mojang AB..." z prawego dolnego rogu menu glownego. */
@Mixin(class_442.class)
public abstract class TitleCopyrightMixin extends class_437 {
   protected TitleCopyrightMixin(class_2561 title) {
      super(title);
   }

   @Inject(method = "method_25426()V", at = @At("TAIL"))
   private void pvphud$noCopyright(CallbackInfo ci) {
      if (Hooks.hideBottomText()) {
         for (Object e : new ArrayList<Object>(this.method_25396())) {
            if (e instanceof class_7077 w) {
               this.method_37066(w);
            }
         }
      }
   }
}
