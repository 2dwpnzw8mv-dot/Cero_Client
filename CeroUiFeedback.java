package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class CeroUiFeedback {
    private CeroUiFeedback() {}

    public static void playClick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        client.getSoundManager().play(
                PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK.value(), 1.18F, 0.82F)
        );
    }
}
