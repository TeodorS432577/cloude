package pl.pvphud.compat.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvphud.Hooks;

/** Uderzenie gracza (dla modułów Combo i Zasięg) – bez modułu zdarzeń Fabric API. */
@Mixin(ClientPlayerInteractionManager.class)
public class AttackMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void pvphud$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
        Hooks.attack(target);
    }
}
