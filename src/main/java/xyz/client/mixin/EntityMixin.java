package xyz.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.client.module.Combat;
import xyz.client.module.Modules;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void xyz$hitbox(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof PlayerEntity && (Object) this != MinecraftClient.getInstance().player
                && Modules.on(Combat.HitBox.class))
            cir.setReturnValue(cir.getReturnValueF() + (float) Combat.HitBox.expand.d);
    }
}
