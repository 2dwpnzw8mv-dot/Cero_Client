package gg.cero.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public final class CeroClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static KeyBinding freelookKey;
    public static KeyBinding zoomKey;
    public static KeyBinding emoteKey;
    public static KeyBinding emoteWheelKey;
    public static volatile boolean freelookActive;
    public static volatile boolean zoomActive;
    private static Perspective freelookPreviousPerspective = Perspective.FIRST_PERSON;
    private static boolean freelookChangedPerspective;
    public static volatile float freelookYaw;
    public static volatile float freelookPitch;
    public static volatile float freelookRenderYaw;
    public static volatile float freelookRenderPitch;
    private static long freelookLastRenderNanos;

    public static void updateFreelookRenderRotation() {
        if (!freelookActive) return;
        long now = System.nanoTime();
        if (freelookLastRenderNanos == 0L) {
            freelookLastRenderNanos = now;
            return;
        }
        freelookRenderYaw = freelookYaw;
        freelookRenderPitch = freelookPitch;
    }
    public static volatile float zoomMultiplier = 1.0f;
    public static volatile boolean zoomOn;
    public static boolean freeLatch, zoomLatch;
    public static volatile float zoomTargetMultiplier = 4.0f;
    private static boolean previousAttackState;
    private static boolean aspectRatioInitialized;
    private static ParticlesMode particlesBeforeBoost;
    private static boolean particleBoostApplied;
    private static Integer viewDistanceBeforeBoost;
    private static Integer simulationDistanceBeforeBoost;
    private static CloudRenderMode cloudsBeforeBoost;
    private static Boolean entityShadowsBeforeBoost;

    @Override
    public void onInitializeClient() {
        CeroConfig.load();
        CeroRedUpgrade.apply();
        CeroCosmeticsFeature.register();
        CeroBadges.register();
        CeroPresence.initialize();
        CeroSlashVisuals.register();
        CeroSkyVisuals.register();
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
        emoteKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cero.emote",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                new KeyBinding.Category(Identifier.of("cero", "general"))
        ));
        emoteWheelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cero.emote_wheel",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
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

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof net.minecraft.client.gui.screen.GameMenuScreen menu && menu.shouldShowMenu()) {
                client.execute(() -> { if (client.currentScreen == menu) client.setScreen(new CeroPauseScreen()); });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!aspectRatioInitialized && client.getWindow() != null && client.getWindow().getHandle() != 0L) {
                CeroScreen.applyAspectRatioPreset();
                aspectRatioInitialized = true;
            }
            while (openMenuKey.wasPressed()) {
                client.setScreen(new CeroScreen());
            }
            while (emoteKey.wasPressed()) {
                CeroEmotes.playNext();
            }
            while (emoteWheelKey.wasPressed()) {
                if (CeroConfig.emoteWheel && client.player != null && client.currentScreen == null) {
                    client.setScreen(new CeroEmoteWheelScreen());
                } else {
                    CeroEmotes.playSelected();
                }
            }
            while (freelookKey.wasPressed()) freeLatch = !freeLatch;
            boolean freePressed = (CeroConfig.freelookToggle ? freeLatch : freelookKey.isPressed())
                    && client.player != null && client.currentScreen == null;
            if (freePressed && !freelookActive) {
                // Freelook starts in the player's current forward direction.
                // If the player is in first-person, force rear third-person for the
                // entire freelook hold and restore first-person when it ends.
                freelookPreviousPerspective = client.options.getPerspective();
                freelookChangedPerspective = freelookPreviousPerspective != Perspective.THIRD_PERSON_BACK;
                if (freelookChangedPerspective) {
                    client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
                }
                freelookYaw = client.player.getYaw();
                freelookPitch = client.player.getPitch();
                freelookRenderYaw = freelookYaw;
                freelookRenderPitch = freelookPitch;
                freelookLastRenderNanos = System.nanoTime();
                freelookActive = true;
            } else if (!freePressed && freelookActive) {
                freelookActive = false;
                freelookLastRenderNanos = 0L;
                if (freelookChangedPerspective && client.options != null) {
                    client.options.setPerspective(freelookPreviousPerspective);
                }
                freelookChangedPerspective = false;
            }
            while (zoomKey.wasPressed()) zoomLatch = !zoomLatch;
            if (client.player == null) zoomLatch = freeLatch = false;
            boolean zoomHeld = (CeroConfig.zoomToggle ? zoomLatch : zoomKey.isPressed())
                    && client.player != null && client.currentScreen == null;
            zoomOn = zoomHeld;
            zoomActive = client.player != null && client.currentScreen == null && (zoomHeld || zoomMultiplier > 1.01F);
            if (!zoomHeld) zoomTargetMultiplier = CeroConfig.zoomLevel;
            updateClickCounter(client);
            updatePerformanceOptions(client);
            CeroSlashVisuals.tick(client);
            CeroEmotes.tick(client);
            CeroTrails.tick(client);
            CeroQol.tick(client);
            CeroPvpHud.tick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            CeroHud.render(drawContext);
            CeroPvpHud.render(drawContext);
        });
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
        if (CeroConfig.lowEndMode && simulationDistanceBeforeBoost == null) {
            simulationDistanceBeforeBoost = client.options.getSimulationDistance().getValue();
            client.options.getSimulationDistance().setValue(Math.min(simulationDistanceBeforeBoost, 4));
        } else if (!CeroConfig.lowEndMode && simulationDistanceBeforeBoost != null) {
            client.options.getSimulationDistance().setValue(simulationDistanceBeforeBoost);
            simulationDistanceBeforeBoost = null;
        }
        if ((CeroConfig.disableClouds || CeroConfig.lowEndMode) && cloudsBeforeBoost == null) {
            cloudsBeforeBoost = client.options.getCloudRenderMode().getValue();
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        } else if (!(CeroConfig.disableClouds || CeroConfig.lowEndMode) && cloudsBeforeBoost != null) {
            client.options.getCloudRenderMode().setValue(cloudsBeforeBoost);
            cloudsBeforeBoost = null;
        }
        if ((CeroConfig.disableEntityShadows || CeroConfig.lowEndMode) && entityShadowsBeforeBoost == null) {
            entityShadowsBeforeBoost = client.options.getEntityShadows().getValue();
            client.options.getEntityShadows().setValue(false);
        } else if (!(CeroConfig.disableEntityShadows || CeroConfig.lowEndMode) && entityShadowsBeforeBoost != null) {
            client.options.getEntityShadows().setValue(entityShadowsBeforeBoost);
            entityShadowsBeforeBoost = null;
        }
        if ((CeroConfig.reduceParticles || CeroConfig.lowEndMode || CeroConfig.noParticles) && !particleBoostApplied) {
            particlesBeforeBoost = client.options.getParticles().getValue();
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            particleBoostApplied = true;
        } else if (!(CeroConfig.reduceParticles || CeroConfig.lowEndMode || CeroConfig.noParticles) && particleBoostApplied) {
            if (particlesBeforeBoost != null) {
                client.options.getParticles().setValue(particlesBeforeBoost);
            }
            particleBoostApplied = false;
            particlesBeforeBoost = null;
        }
    }

    private static void updateClickCounter(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) {
            previousAttackState = false;
            return;
        }

        boolean pressed = client.options.attackKey.isPressed();
        if (pressed && !previousAttackState) {
            CeroHud.registerClick();
            CeroSlashVisuals.onSwing(client);
        }
        previousAttackState = pressed;
    }
}
