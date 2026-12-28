package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Method;

public final class CeroUiFeedback {
    private CeroUiFeedback() {}

    public static void playClick() {
        playSound(1.18F, 1.0F);
        playRumble();
    }

    /** Plays once when a menu item becomes selected/hovered, not every frame. */
    public static void playHover() {
        playSound(0.62F, 1.35F);
        playRumble();
    }

    private static void playSound(float volume, float pitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        client.getSoundManager().play(
                PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, pitch)
        );
    }

    /**
     * Some GLFW/mobile launcher builds expose joystick rumble while others do not.
     * Probe reflectively so unsupported platforms safely keep audio feedback only.
     */
    private static void playRumble() {
        try {
            Method present = GLFW.class.getMethod("glfwJoystickPresent", int.class);
            Method rumble = GLFW.class.getMethod(
                    "glfwSetJoystickRumble", int.class, float.class, float.class, int.class
            );
            for (int joystick = 0; joystick < 16; joystick++) {
                if (Boolean.TRUE.equals(present.invoke(null, joystick))) {
                    rumble.invoke(null, joystick, 0.18F, 0.32F, 45);
                    return;
                }
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Rumble is optional; never let missing native support crash the client.
        }
    }
}
