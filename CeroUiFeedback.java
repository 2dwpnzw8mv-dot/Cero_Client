package gg.cero.client;

import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Method;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class CeroUiFeedback {
    private CeroUiFeedback() {}

    /** One high ding for the menu-open chime. */
    public static void ding() { playSound(2.0F); }

    public static void playClick() {
        playSound(1.6F);
        playRumble();
    }

    /** Plays once when a menu item becomes selected/hovered, not every frame. */
    public static void playHover() {
        
    }

    private static void playSound(float pitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        client.getSoundManager().play(
                PositionedSoundInstance.ui(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, pitch)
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
