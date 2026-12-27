package gg.cero.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class CeroClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    private static boolean previousAttackState;

    @Override
    public void onInitializeClient() {
        CeroConfig.load();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cero.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                new KeyBinding.Category(Identifier.of("cero", "general"))
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                client.execute(() -> {
                    if (client.currentScreen instanceof TitleScreen) {
                        client.setScreen(new CeroMainMenuScreen());
                    }
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new CeroScreen());
            }
            updateClickCounter(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> CeroHud.render(drawContext));
    }

    private static void updateClickCounter(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) {
            previousAttackState = false;
            return;
        }

        boolean pressed = client.options.attackKey.isPressed();
        if (pressed && !previousAttackState) {
            CeroHud.registerClick();
        }
        previousAttackState = pressed;
    }
}
