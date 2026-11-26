package xyz.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.client.module.Combat;
import xyz.client.module.Modules;
import xyz.client.module.Util;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void xyz$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (Modules.on(Combat.NoFriendDamage.class) && Util.isFriend(target)) { ci.cancel(); return; }
        Combat.Criticals.apply(MinecraftClient.getInstance());
    }
}
