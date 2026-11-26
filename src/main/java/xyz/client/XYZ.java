package xyz.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import xyz.client.gui.XYZScreen;
import xyz.client.module.Modules;

public class XYZ implements ClientModInitializer {
    public static final String NAME = "XYZ";
    public static final String VERSION = "0.0.1";
    public static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        Modules.init();
        Config.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.xyz.open", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.create(Identifier.of("xyz", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) mc.setScreen(new XYZScreen());
            if (mc.player != null && mc.world != null && mc.interactionManager != null) Modules.tick(mc);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.save());
    }
}
