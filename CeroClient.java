package gg.cero.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class CeroClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static KeyBinding freelookKey;
    public static KeyBinding zoomKey;
    public static volatile boolean freelookActive;
    public static volatile boolean zoomActive;
    public static volatile float freelookYaw;
    public static volatile float freelookPitch;
    private static Perspective freelookPerspectiveBefore;
    public static volatile float zoomMultiplier = 2.0f;
    public static volatile boolean mouseLeftDown;
    public static volatile boolean mouseRightDown;
    private static ParticlesMode particlesBeforeBoost;
    private static boolean particleBoostApplied;
    private static Integer viewDistanceBeforeBoost;
    private static CloudRenderMode cloudsBeforeBoost;
    private static Boolean entityShadowsBeforeBoost;

    @Override
    public void onInitializeClient() {
        CeroConfig.load();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cero.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                new KeyBinding.Category(Identifier.of("cero", "general"))
        ));

        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cero.freelook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                new KeyBinding.Category(Identifier.of("cero", "general"))
        ));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cero.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                new KeyBinding.Category(Identifier.of("cero", "general"))
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof GameMenuScreen) {
                client.execute(() -> {
                    if (client.currentScreen == screen) {
                        client.setScreen(new CeroPauseScreen());
                    }
                });
            }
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
            boolean freePressed = freelookKey.isPressed() && client.player != null && client.currentScreen == null;
            if (freePressed && !freelookActive) {
                // Preserve the user's chosen view, then temporarily move to rear third-person.
                // Camera and entity yaw share the same forward direction; do not add 180 degrees.
                freelookPerspectiveBefore = client.options.getPerspective();
                freelookYaw = client.player.getYaw();
                freelookPitch = client.player.getPitch();
                freelookActive = true;
                client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            } else if (!freePressed && freelookActive) {
                freelookActive = false;
                if (freelookPerspectiveBefore != null) {
                    client.options.setPerspective(freelookPerspectiveBefore);
                    freelookPerspectiveBefore = null;
                }
            }
            zoomActive = zoomKey.isPressed() && client.player != null && client.currentScreen == null;
            updatePerformanceOptions(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> CeroHud.render(drawContext));
    }

    private static void updatePerformanceOptions(MinecraftClient client) {
        if (client.options == null) return;
        if (CeroConfig.lowEndMode && viewDistanceBeforeBoost == null) {
            viewDistanceBeforeBoost = client.options.getViewDistance().getValue();
            client.options.getViewDistance().setValue(Math.min(viewDistanceBeforeBoost, 6));
        } else if (!CeroConfig.lowEndMode && viewDistanceBeforeBoost != null) {
            client.options.getViewDistance().setValue(viewDistanceBeforeBoost);
            viewDistanceBeforeBoost = null;
        }
        if (CeroConfig.disableClouds && cloudsBeforeBoost == null) {
            cloudsBeforeBoost = client.options.getCloudRenderMode().getValue();
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        } else if (!CeroConfig.disableClouds && cloudsBeforeBoost != null) {
            client.options.getCloudRenderMode().setValue(cloudsBeforeBoost);
            cloudsBeforeBoost = null;
        }
        if (CeroConfig.disableEntityShadows && entityShadowsBeforeBoost == null) {
            entityShadowsBeforeBoost = client.options.getEntityShadows().getValue();
            client.options.getEntityShadows().setValue(false);
        } else if (!CeroConfig.disableEntityShadows && entityShadowsBeforeBoost != null) {
            client.options.getEntityShadows().setValue(entityShadowsBeforeBoost);
            entityShadowsBeforeBoost = null;
        }
        if ((CeroConfig.reduceParticles || CeroConfig.lowEndMode) && !particleBoostApplied) {
            particlesBeforeBoost = client.options.getParticles().getValue();
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            particleBoostApplied = true;
        } else if (!(CeroConfig.reduceParticles || CeroConfig.lowEndMode) && particleBoostApplied) {
            if (particlesBeforeBoost != null) {
                client.options.getParticles().setValue(particlesBeforeBoost);
            }
            particleBoostApplied = false;
            particlesBeforeBoost = null;
        }
    }

}
