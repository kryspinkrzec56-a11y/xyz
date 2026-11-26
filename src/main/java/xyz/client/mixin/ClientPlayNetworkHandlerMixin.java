package xyz.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.client.module.Combat;
import xyz.client.module.Modules;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void xyz$velocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        var p = MinecraftClient.getInstance().player;
        if (p != null && packet.getEntityId() == p.getId() && Modules.on(Combat.NoVelocity.class)) ci.cancel();
    }
}
