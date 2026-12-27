package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class CeroUiFeedback {
    private CeroUiFeedback() {}

    private static void play(float volume, float pitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getSoundManager() == null) return;
        client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, pitch, volume));
    }

    public static void playClick() { play(0.75F, 1.08F); }
    public static void playHover() { play(0.22F, 1.55F); }
    public static void playOpen() { play(0.55F, 0.82F); }
}
