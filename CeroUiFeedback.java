package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class CeroUiFeedback {
    private CeroUiFeedback() {}

    private static void play(float pitch) {
        if (!CeroConfig.uiSoundsEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, pitch));
    }

    public static void playClick() { play(1.08F); }
    public static void playHover() {
        if (CeroConfig.uiHoverSoundsEnabled) play(1.55F);
    }
    public static void playOpen() { play(0.82F); }
    public static void playToggle() { play(1.28F); }
    public static void playTest() { play(1.72F); }
}
