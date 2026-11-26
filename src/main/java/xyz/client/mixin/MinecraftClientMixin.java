package xyz.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.client.XYZ;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "getWindowTitle", at = @At("RETURN"), cancellable = true)
    private void xyz$title(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(XYZ.NAME + " " + XYZ.VERSION + " - " + cir.getReturnValue());
    }
}
