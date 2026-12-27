package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class CeroUiFeedback {
    private CeroUiFeedback() {}

    private static void play(net.minecraft.sound.SoundEvent sound, float pitch, boolean hover) {
        if (!CeroConfig.uiSoundsEnabled || (hover && !CeroConfig.uiHoverSoundsEnabled)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        client.getSoundManager().play(PositionedSoundInstance.ui(sound, pitch));
    }

    public static void playClick() { play(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, false); }
    public static void playHover() { play(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 1.35F, true); }
    public static void playOpen() { play(SoundEvents.UI_TOAST_IN, 1.0F, false); }
    public static void playBack() { play(SoundEvents.UI_TOAST_OUT, 1.0F, false); }
    public static void playToggle() { play(SoundEvents.BLOCK_LEVER_CLICK, 1.0F, false); }
    public static void playTest() { play(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.0F, false); }
    public static void playLoadingBreak() { play(SoundEvents.BLOCK_STONE_BREAK.value(), 0.62F, false); }
}
