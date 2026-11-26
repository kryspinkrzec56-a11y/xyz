package xyz.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class Sounds {
    public static final String[] PACKS = {"Arcade", "Minimal", "Retro"};

    private static void play(float pitch) {
        if (!Config.sounds) return;
        SoundEvent e = switch (Config.soundPack) {
            case 0 -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            case 1 -> SoundEvents.UI_BUTTON_CLICK.value();
            default -> SoundEvents.BLOCK_NOTE_BLOCK_BIT.value();
        };
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(e, pitch));
    }
    public static void click() { play(1.0f); }
    public static void on()    { play(1.25f); }
    public static void off()   { play(0.75f); }
}
