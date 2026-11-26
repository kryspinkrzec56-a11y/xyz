package xyz.client.module;

import net.minecraft.client.MinecraftClient;

public class Movement {
    public static class Sprint extends Module {
        public Sprint() { super("Sprint", "Keeps you sprinting while moving forward", "Movement"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.options.forwardKey.isPressed() && !mc.player.isSneaking()) mc.player.setSprinting(true);
        }
    }
}
