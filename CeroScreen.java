package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Right Shift ClickGUI. New tabs cover sky, weather, knife visuals and UI styling. */
public final class CeroScreen extends Screen {
    private static final String[] TABS = {"HUD", "SKY", "WEATHER", "UI", "VISUAL", "PERF", "VMODEL", "KEYS", "AIM", "EMOTES", "EXTRA", "PVP"};
    private static final int ROW = 23, CARD = 20, GAP = 5;
    private String query = "";
    private static int tab;

    /** step is true for -/+ rows. act receives -1 or +1. */
    private record Entry(String title, Supplier<String> value, boolean step, IntConsumer act) {}

    private final List<Entry> rows = new ArrayList<>();
    private int scroll;
    private double dragged;

    public CeroScreen() { super(Text.literal("RUBY Client")); }

    private long openedAt, pickedAt, frameAt;
    private float pillX = -1.0F, pillY;
    private final java.util.Map<String, float[]> anim = new java.util.HashMap<>();
    private int dings;
    private final java.util.Map<String, float[]> knobs = new java.util.HashMap<>();
    private int panelW() { return Math.min(340, width - 8); }
    private int panelH() { return Math.min(230, height - 16); }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int listX() { return left() + 80; }
    private int listY() { return top() + 30; }
    private int listW() { return panelW() - 92; }
    private int listH() { return panelH() - 36; }
    private int tabH() { return Math.max(9, (panelH() - 30) / TABS.length); }
    private int tabY(int i) { return top() + 26 + i * tabH(); }
    private int cardW() { return listW(); }
    private int contentH() { return rows.size() * ROW; }
    private int maxScroll() { return Math.max(0, contentH() - listH()); }
    private int emoteX() { return left() + panelW() - 72; }
    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFFFF111F;
            case 2 -> 0xFFFF5963;
            case 3 -> 0xFFFF1F2C;
            default -> 0xFFFF3B52;
        };
    }

    @Override protected void init() { build(); }

    private void toggle(String title, BooleanSupplier get, Consumer<Boolean> set) {
        rows.add(new Entry(title, () -> get.getAsBoolean() ? "ON" : "OFF", false, d -> set.accept(!get.getAsBoolean())));
    }
    private void cycle(String title, Supplier<String> value, Runnable next) {
        rows.add(new Entry(title, value, false, d -> next.run()));
    }
    private void stepper(String title, Supplier<String> value, IntConsumer act) {
        IntConsumer apply = tab == 6 ? d -> { CeroConfig.viewModelEnabled = true; act.accept(d); } : act;
        rows.add(new Entry(title, value, true, apply));
    }
    private static float nudge(float v, float by, float min, float max) {
        return Math.max(min, Math.min(max, Math.round((v + by) * 100F) / 100F));
    }
    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    private static String two(float v) { return String.format(java.util.Locale.ROOT, "%.2f", v); }

    private void build() {
        rows.clear();
        if (query.isEmpty()) {
            addTab(tab);
        } else {
            for (int i = 0; i < TABS.length; i++) addTab(i);
            rows.removeIf(e -> !e.title().toLowerCase(java.util.Locale.ROOT).contains(query.toLowerCase(java.util.Locale.ROOT)));
        }
        scroll = Math.min(scroll, maxScroll());
    }

    private static final String[] SKY_NAMES = {"NORMAL", "MIDNIGHT", "AURORA", "SUNSET", "CANDY", "RUBY", "PURPLE", "RAINBOW", "CUSTOM",
            "GALAXY", "EMERALD", "SAKURA", "BLOOD MOON", "OCEAN"};
    private static final String[] WEATHER_NAMES = {"OFF", "CLEAR", "RAIN", "SNOW", "THUNDER", "PETALS", "ASH", "EMBERS", "STARFALL", "NEON"};
    private static final String[] KNIFE_STYLES = {"RUBY", "CRIMSON", "FROST", "VENOM", "GOLD", "VOID"};
    private static final String[] KNIFE_MODELS = {"KARAMBIT", "DAGGER", "CLEAVER"};
    private static final String[] KILL_FX = {"OFF", "NOVA", "BLOOM", "RIFT"};
    private static final String[] UI_STYLES = {"GLASS", "NEON", "MINIMAL", "RUBY"};

    private void addTab(int which) {
        switch (which) {
            case 0 -> { // HUD
                cycle("EDIT HUD LAYOUT", () -> ">", () -> MinecraftClient.getInstance().setScreen(new CeroHudEditorScreen()));
                toggle("FPS counter", () -> CeroConfig.showFps, v -> CeroConfig.showFps = v);
                toggle("Frame time", () -> CeroConfig.showFrameTime, v -> CeroConfig.showFrameTime = v);
                toggle("Average FPS", () -> CeroConfig.showAverageFps, v -> CeroConfig.showAverageFps = v);
                toggle("CPS counter", () -> CeroConfig.showCps, v -> CeroConfig.showCps = v);
                toggle("Ping", () -> CeroConfig.showPing, v -> CeroConfig.showPing = v);
                toggle("FPS graph", () -> CeroConfig.fpsGraph, v -> CeroConfig.fpsGraph = v);
                toggle("Keystrokes", () -> CeroConfig.showKeystrokes, v -> CeroConfig.showKeystrokes = v);
                toggle("Space bar", () -> CeroConfig.showKeySpace, v -> CeroConfig.showKeySpace = v);
                cycle("Key style", () -> new String[]{"CLASSIC", "ROUNDED", "NEON", "RAINBOW", "CANDY CANE", "SNOW"}[CeroConfig.keyStyle],
                        () -> CeroConfig.keyStyle = (CeroConfig.keyStyle + 1) % 6);
                cycle("Walk style", () -> new String[]{"NORMAL", "BOUNCY", "SWAGGER", "ZOMBIE", "NINJA", "CHILL"}[CeroConfig.walkStyle],
                        () -> CeroConfig.walkStyle = (CeroConfig.walkStyle + 1) % 6);
                toggle("Mouse buttons", () -> CeroConfig.showKeyMouseButtons, v -> CeroConfig.showKeyMouseButtons = v);
                toggle("Coordinates", () -> CeroConfig.showCoordinates, v -> CeroConfig.showCoordinates = v);
                toggle("Armor status", () -> CeroConfig.showArmor, v -> CeroConfig.showArmor = v);
                toggle("Watermark", () -> CeroConfig.hudWatermark, v -> CeroConfig.hudWatermark = v);
                toggle("Active modules list", () -> CeroConfig.hudArrayList, v -> CeroConfig.hudArrayList = v);
                toggle("Target HUD", () -> CeroConfig.targetHud, v -> CeroConfig.targetHud = v);
                toggle("Inventory HUD", () -> CeroConfig.showInventoryHud, v -> CeroConfig.showInventoryHud = v);
                toggle("Auto sprint", () -> CeroConfig.autoSprint, v -> CeroConfig.autoSprint = v);
                toggle("Death coordinates", () -> CeroConfig.deathCoords, v -> CeroConfig.deathCoords = v);
                toggle("Break warning", () -> CeroConfig.breakWarning, v -> CeroConfig.breakWarning = v);
                toggle("Potion HUD", () -> CeroConfig.showPotionHud, v -> CeroConfig.showPotionHud = v);
                toggle("Voice status", () -> CeroConfig.showVoiceIndicator, v -> CeroConfig.showVoiceIndicator = v);
            }
            case 1 -> { // SKY
                cycle("World sky", () -> SKY_NAMES[clamp(CeroConfig.worldSky, 0, 13)],
                        () -> CeroConfig.worldSky = (CeroConfig.worldSky + 1) % SKY_NAMES.length);
                toggle("Reactive day/night", () -> CeroConfig.skyReactive, v -> CeroConfig.skyReactive = v);
                stepper("Sky red", () -> "" + CeroConfig.skyRed, d -> CeroConfig.skyRed = clamp(CeroConfig.skyRed + d * 15, 0, 255));
                stepper("Sky green", () -> "" + CeroConfig.skyGreen, d -> CeroConfig.skyGreen = clamp(CeroConfig.skyGreen + d * 15, 0, 255));
                stepper("Sky blue", () -> "" + CeroConfig.skyBlue, d -> CeroConfig.skyBlue = clamp(CeroConfig.skyBlue + d * 15, 0, 255));
                stepper("Sky glow", () -> CeroConfig.skyGlow + "%", d -> CeroConfig.skyGlow = clamp(CeroConfig.skyGlow + d * 5, 0, 100));
                toggle("Horizon glow", () -> CeroConfig.horizonGlow, v -> CeroConfig.horizonGlow = v);
                stepper("Star density", () -> CeroConfig.skyStars + "%", d -> CeroConfig.skyStars = clamp(CeroConfig.skyStars + d * 5, 0, 100));
                stepper("Star count", () -> "" + CeroConfig.starCount, d -> CeroConfig.starCount = clamp(CeroConfig.starCount + d * 100, 100, 1500));
                toggle("Shooting stars", () -> CeroConfig.shootingStars, v -> CeroConfig.shootingStars = v);
                toggle("Aurora ribbons", () -> CeroConfig.aurora, v -> CeroConfig.aurora = v);
                stepper("Aurora intensity", () -> CeroConfig.auroraIntensity + "%", d -> CeroConfig.auroraIntensity = clamp(CeroConfig.auroraIntensity + d * 5, 0, 100));
                toggle("Sun + moon rings", () -> CeroConfig.skyRing, v -> CeroConfig.skyRing = v);
                toggle("Nebula clouds", () -> CeroConfig.skyNebula, v -> CeroConfig.skyNebula = v);
                toggle("Atmosphere particles", () -> CeroConfig.atmosphere, v -> CeroConfig.atmosphere = v);
                toggle("Ambient motes", () -> CeroConfig.ambientMotes, v -> CeroConfig.ambientMotes = v);
                toggle("Weather particles", () -> CeroConfig.weatherParticles, v -> CeroConfig.weatherParticles = v);
                stepper("Sky accent red", () -> "" + CeroConfig.skyAccentR, d -> CeroConfig.skyAccentR = clamp(CeroConfig.skyAccentR + d * 15, 0, 255));
                stepper("Sky accent green", () -> "" + CeroConfig.skyAccentG, d -> CeroConfig.skyAccentG = clamp(CeroConfig.skyAccentG + d * 15, 0, 255));
                stepper("Sky accent blue", () -> "" + CeroConfig.skyAccentB, d -> CeroConfig.skyAccentB = clamp(CeroConfig.skyAccentB + d * 15, 0, 255));
                cycle("CRAZY PRESET (all visual FX)", () -> ">", CeroConfig::applyCrazyPreset);
                cycle("LEGIT PRESET (subtle, clean)", () -> ">", CeroConfig::applyLegitPreset);
            }
            case 2 -> { // WEATHER
                cycle("Weather override", () -> WEATHER_NAMES[clamp(CeroConfig.weatherOverride, 0, 9)],
                        () -> CeroConfig.weatherOverride = (CeroConfig.weatherOverride + 1) % WEATHER_NAMES.length);
                stepper("Weather intensity", () -> CeroConfig.weatherIntensity + "%", d -> CeroConfig.weatherIntensity = clamp(CeroConfig.weatherIntensity + d * 10, 0, 100));
                toggle("Weather particles", () -> CeroConfig.weatherParticles, v -> CeroConfig.weatherParticles = v);
                toggle("Custom particles", () -> CeroConfig.weatherCustomParticles, v -> CeroConfig.weatherCustomParticles = v);
                toggle("Screen vignette", () -> CeroConfig.screenVignette, v -> CeroConfig.screenVignette = v);
            }
            case 3 -> { // UI
                cycle("Particle trail", () -> CeroTrails.TRAILS[CeroConfig.trailFx],
                        () -> CeroConfig.trailFx = (CeroConfig.trailFx + 1) % CeroTrails.TRAILS.length);
                cycle("Aura", () -> CeroTrails.AURAS[CeroConfig.auraFx],
                        () -> CeroConfig.auraFx = (CeroConfig.auraFx + 1) % CeroTrails.AURAS.length);
                cycle("Accent color", () -> new String[]{"RUBY", "CRIMSON", "SCARLET", "VIOLET"}[clamp(CeroConfig.accentTheme, 0, 3)],
                        () -> CeroConfig.accentTheme = (CeroConfig.accentTheme + 1) % 4);
                cycle("UI style", () -> UI_STYLES[clamp(CeroConfig.uiStyle, 0, 3)],
                        () -> CeroConfig.uiStyle = (CeroConfig.uiStyle + 1) % 4);
                toggle("UI animations", () -> CeroConfig.uiAnimations, v -> CeroConfig.uiAnimations = v);
                toggle("HUD glow", () -> CeroConfig.hudGlow, v -> CeroConfig.hudGlow = v);
                toggle("Watermark", () -> CeroConfig.hudWatermark, v -> CeroConfig.hudWatermark = v);
                toggle("Active modules list", () -> CeroConfig.hudArrayList, v -> CeroConfig.hudArrayList = v);
                toggle("FPS graph", () -> CeroConfig.fpsGraph, v -> CeroConfig.fpsGraph = v);
                toggle("Target HUD", () -> CeroConfig.targetHud, v -> CeroConfig.targetHud = v);
                toggle("Screen vignette", () -> CeroConfig.screenVignette, v -> CeroConfig.screenVignette = v);
                toggle("Compact HUD", () -> CeroConfig.compactHud, v -> CeroConfig.compactHud = v);
                toggle("Legit mode", () -> CeroConfig.legitMode, v -> {
                    CeroConfig.legitMode = v;
                    if (v) CeroConfig.applyLegitPreset();
                });
                cycle("LEGIT PRESET", () -> ">", CeroConfig::applyLegitPreset);
                cycle("CRAZY PRESET", () -> ">", CeroConfig::applyCrazyPreset);
            }
            case 4 -> { // VISUAL
                cycle("Sword skin", () -> CeroSkins.NAMES[CeroConfig.swordSkin], () -> {
                    MinecraftClient.getInstance().setScreen(new CeroSkinScreen(this));
                });
                cycle("Cosmetics", () -> ">", () -> MinecraftClient.getInstance().setScreen(new CeroCosmeticsScreen(this)));
                cycle("Menu sky", () -> new String[]{"OBSIDIAN", "MIDNIGHT", "AURORA", "SUNSET"}[clamp(CeroConfig.menuSkyTheme, 0, 3)],
                        () -> CeroConfig.menuSkyTheme = (CeroConfig.menuSkyTheme + 1) % 4);
                toggle("Menu particles", () -> CeroConfig.menuDecorations, v -> CeroConfig.menuDecorations = v);
                toggle("Animations", () -> CeroConfig.animations, v -> CeroConfig.animations = v);
                toggle("RUBY player badges", () -> CeroConfig.badges, v -> CeroConfig.badges = v);
                cycle("Aspect ratio", () -> new String[]{"OFF", "16:9", "16:10", "4:3", "21:9"}[clamp(CeroConfig.aspectRatioMode, 0, 4)], () -> {
                    CeroConfig.aspectRatioMode = (CeroConfig.aspectRatioMode + 1) % 5;
                    applyAspectRatioPreset();
                });
            }
            case 5 -> { // PERF
                toggle("Hide far cosmetics", () -> CeroConfig.cullCosmetics, v -> CeroConfig.cullCosmetics = v);
                cycle("APPLY MAX FPS PRESET", () -> ">", CeroScreen::maxFps);
                cycle("MAX FPS preset", () -> "APPLY", () -> {
                    CeroConfig.lowEndMode = CeroConfig.reduceParticles = CeroConfig.disableClouds = CeroConfig.disableEntityShadows = true;
                    CeroConfig.shootingStars = CeroConfig.aurora = CeroConfig.skyNebula = CeroConfig.skyRing = CeroConfig.ambientMotes = false;
                    CeroConfig.starCount = 100;
                });
                cycle("FPS BOOST video", () -> "APPLY", () -> {
                    var o = MinecraftClient.getInstance().options;
                    o.getEntityDistanceScaling().setValue(0.5);
                    o.getBiomeBlendRadius().setValue(0);
                    o.getEntityShadows().setValue(false);
                    o.write();
                });
                cycle("Entity culling", () -> CeroConfig.cullDistance == 0 ? "OFF" : CeroConfig.cullDistance + "m",
                        () -> CeroConfig.cullDistance = CeroConfig.cullDistance == 0 ? 64 : CeroConfig.cullDistance <= 16 ? 0 : CeroConfig.cullDistance - 16);
                toggle("Low-end mode", () -> CeroConfig.lowEndMode, v -> CeroConfig.lowEndMode = v);
                toggle("Minimal particles", () -> CeroConfig.reduceParticles, v -> CeroConfig.reduceParticles = v);
                toggle("Clouds off", () -> CeroConfig.disableClouds, v -> CeroConfig.disableClouds = v);
                toggle("Entity shadows off", () -> CeroConfig.disableEntityShadows, v -> CeroConfig.disableEntityShadows = v);
                stepper("View distance", () -> Integer.toString(MinecraftClient.getInstance().options.getViewDistance().getValue()), d -> {
                    var o = MinecraftClient.getInstance().options;
                    o.getViewDistance().setValue(clamp(o.getViewDistance().getValue() + d * 2, 2, 32));
                    o.write();
                });
                stepper("Simulation distance", () -> Integer.toString(MinecraftClient.getInstance().options.getSimulationDistance().getValue()), d -> {
                    var o = MinecraftClient.getInstance().options;
                    o.getSimulationDistance().setValue(clamp(o.getSimulationDistance().getValue() + d * 2, 2, 32));
                    o.write();
                });
                stepper("Entity render distance", () -> two(MinecraftClient.getInstance().options.getEntityDistanceScaling().getValue().floatValue()), d -> {
                    var o = MinecraftClient.getInstance().options;
                    double next = Math.max(0.5, Math.min(1.5, o.getEntityDistanceScaling().getValue() + d * 0.1));
                    o.getEntityDistanceScaling().setValue(next);
                    o.write();
                });
                stepper("Biome blend radius", () -> Integer.toString(MinecraftClient.getInstance().options.getBiomeBlendRadius().getValue()), d -> {
                    var o = MinecraftClient.getInstance().options;
                    o.getBiomeBlendRadius().setValue(clamp(o.getBiomeBlendRadius().getValue() + d, 0, 7));
                    o.write();
                });
                toggle("VSync off", () -> !MinecraftClient.getInstance().options.getEnableVsync().getValue(), v -> {
                    var o = MinecraftClient.getInstance().options;
                    o.getEnableVsync().setValue(!v);
                    o.write();
                });
                toggle("Fullbright", () -> CeroConfig.fullBright, v -> CeroConfig.fullBright = v);
            }
            case 6 -> { // VMODEL
                toggle("Custom viewmodel", () -> CeroConfig.viewModelEnabled, v -> CeroConfig.viewModelEnabled = v);
                stepper("Horizontal", () -> two(CeroConfig.viewModelX), d -> CeroConfig.viewModelX = nudge(CeroConfig.viewModelX, d * .1F, -1.5F, 1.5F));
                stepper("Vertical", () -> two(CeroConfig.viewModelY), d -> CeroConfig.viewModelY = nudge(CeroConfig.viewModelY, d * .1F, -1.5F, 1.5F));
                stepper("Depth", () -> two(CeroConfig.viewModelZ), d -> CeroConfig.viewModelZ = nudge(CeroConfig.viewModelZ, d * .1F, -1.5F, 1.5F));
                stepper("Size", () -> two(CeroConfig.viewModelScale), d -> CeroConfig.viewModelScale = nudge(CeroConfig.viewModelScale, d * .05F, .5F, 1.5F));
                stepper("Swing speed (slow/fast)", () -> two(CeroConfig.viewModelAnimationSpeed), d -> CeroConfig.viewModelAnimationSpeed = nudge(CeroConfig.viewModelAnimationSpeed, d * .25F, .25F, 3F));
            }
            case 7 -> { // KEYS
                Runnable controls = () -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.setScreen(new OptionsScreen(this, mc.options));
                };
                cycle("Freelook (hold)", () -> CeroClient.freelookKey.getBoundKeyLocalizedText().getString(), controls);
                cycle("Zoom (hold, scroll)", () -> CeroClient.zoomKey.getBoundKeyLocalizedText().getString(), controls);
                cycle("Open this menu", () -> CeroClient.openMenuKey.getBoundKeyLocalizedText().getString(), controls);
                cycle("Next emote", () -> CeroClient.emoteKey.getBoundKeyLocalizedText().getString(), controls);
                cycle("Emote wheel", () -> CeroClient.emoteWheelKey.getBoundKeyLocalizedText().getString(), controls);
            }
            case 8 -> { // AIM
                toggle("Custom crosshair", () -> CeroConfig.customCrosshair, v -> CeroConfig.customCrosshair = v);
                toggle("Red on player", () -> CeroConfig.crosshairTargetColor, v -> CeroConfig.crosshairTargetColor = v);
                cycle("Style", () -> new String[]{"PLUS", "DOT", "OPEN PLUS"}[clamp(CeroConfig.crosshairStyle, 0, 2)],
                        () -> CeroConfig.crosshairStyle = (CeroConfig.crosshairStyle + 1) % 3);
                cycle("Color", () -> new String[]{"RUBY", "WHITE", "GREEN", "CYAN", "GOLD"}[clamp(CeroConfig.crosshairColor, 0, 4)],
                        () -> CeroConfig.crosshairColor = (CeroConfig.crosshairColor + 1) % 5);
                stepper("Size", () -> "" + CeroConfig.crosshairSize, d -> CeroConfig.crosshairSize = clamp(CeroConfig.crosshairSize + d, 2, 14));
                stepper("Thickness", () -> "" + CeroConfig.crosshairThickness, d -> CeroConfig.crosshairThickness = clamp(CeroConfig.crosshairThickness + d, 1, 5));
                stepper("Gap", () -> "" + CeroConfig.crosshairGap, d -> CeroConfig.crosshairGap = clamp(CeroConfig.crosshairGap + d, 0, 8));
            }
            case 9 -> { // EMOTES
                toggle("Emote animations", () -> CeroConfig.emotesEnabled, v -> CeroConfig.emotesEnabled = v);
                toggle("Emote particles", () -> CeroConfig.emoteParticles, v -> CeroConfig.emoteParticles = v);
                toggle("Emote wheel (key opens wheel)", () -> CeroConfig.emoteWheel, v -> CeroConfig.emoteWheel = v);
                cycle("Open emote wheel", () -> ">", () -> MinecraftClient.getInstance().setScreen(new CeroEmoteWheelScreen()));
                cycle("Selected emote", () -> CeroEmotes.name(CeroConfig.emoteIndex),
                        () -> CeroConfig.emoteIndex = (CeroConfig.emoteIndex + 1) % CeroEmotes.count());
                cycle("Play selected", () -> ">", CeroEmotes::playSelected);
                cycle("Play next emote", CeroEmotes::currentLabel, CeroEmotes::playNext);
                cycle("Emote key", () -> CeroClient.emoteKey.getBoundKeyLocalizedText().getString(),
                        () -> MinecraftClient.getInstance().setScreen(new OptionsScreen(this, MinecraftClient.getInstance().options)));
                cycle("Emote wheel key", () -> CeroClient.emoteWheelKey.getBoundKeyLocalizedText().getString(),
                        () -> MinecraftClient.getInstance().setScreen(new OptionsScreen(this, MinecraftClient.getInstance().options)));
            }
            case 10 -> { // EXTRA
                toggle("No particles", () -> CeroConfig.noParticles, v -> CeroConfig.noParticles = v);
                toggle("No fog", () -> CeroConfig.noFog, v -> CeroConfig.noFog = v);
                toggle("No lava overlay", () -> CeroConfig.noLavaOverlay, v -> CeroConfig.noLavaOverlay = v);
                toggle("No water overlay", () -> CeroConfig.noWaterOverlay, v -> CeroConfig.noWaterOverlay = v);
                toggle("No cave ambience", () -> CeroConfig.removeCaveAmbience, v -> CeroConfig.removeCaveAmbience = v);
                toggle("Inventory HUD", () -> CeroConfig.showInventoryHud, v -> CeroConfig.showInventoryHud = v);
                toggle("Potion HUD", () -> CeroConfig.showPotionHud, v -> CeroConfig.showPotionHud = v);
            }
            default -> {
                toggle("No hurt camera", () -> CeroConfig.noHurtCam, v -> CeroConfig.noHurtCam = v);
                toggle("Low fire", () -> CeroConfig.lowFire, v -> CeroConfig.lowFire = v);
                toggle("Reach display", () -> CeroConfig.reachDisplay, v -> CeroConfig.reachDisplay = v);
                toggle("Low health alert", () -> CeroConfig.healthAlert, v -> CeroConfig.healthAlert = v);
                cycle("FREELOOK NOW", () -> CeroClient.freeLatch ? "STOP" : "START", () -> {
                    CeroClient.freeLatch = !CeroClient.freeLatch;
                    CeroConfig.freelookToggle = true;
                    close();
                });
                cycle("ZOOM NOW", () -> CeroClient.zoomLatch ? "STOP" : "START", () -> {
                    CeroClient.zoomLatch = !CeroClient.zoomLatch;
                    CeroConfig.zoomToggle = true;
                    close();
                });
                toggle("Totem warning", () -> CeroConfig.totemWarning, v -> CeroConfig.totemWarning = v);
                toggle("Freelook: toggle", () -> CeroConfig.freelookToggle, v -> CeroConfig.freelookToggle = v);
                toggle("Zoom: toggle", () -> CeroConfig.zoomToggle, v -> CeroConfig.zoomToggle = v);
                stepper("Zoom level", () -> CeroConfig.zoomLevel + "x", d -> CeroConfig.zoomLevel = clamp(CeroConfig.zoomLevel + d, 2, 10));
                toggle("Item counters", () -> CeroConfig.pvpCounts, v -> CeroConfig.pvpCounts = v);
                toggle("Shield status", () -> CeroConfig.shieldStatus, v -> CeroConfig.shieldStatus = v);
                toggle("Attack cooldown bar", () -> CeroConfig.cooldownBar, v -> CeroConfig.cooldownBar = v);
                toggle("Combo counter", () -> CeroConfig.comboCounter, v -> CeroConfig.comboCounter = v);
                toggle("Sprint / sneak status", () -> CeroConfig.sprintStatus, v -> CeroConfig.sprintStatus = v);
                toggle("Saturation", () -> CeroConfig.saturation, v -> CeroConfig.saturation = v);
                toggle("Auto sprint", () -> CeroConfig.autoSprint, v -> CeroConfig.autoSprint = v);
                toggle("Armor status", () -> CeroConfig.showArmor, v -> CeroConfig.showArmor = v);
                toggle("Potion timers", () -> CeroConfig.showPotionHud, v -> CeroConfig.showPotionHud = v);
                toggle("Custom crosshair", () -> CeroConfig.customCrosshair, v -> CeroConfig.customCrosshair = v);
            }
        }
    }

    /** Lowers the vanilla settings that cost the most frames. Change them back in Options. */
    private static void maxFps() {
        var o = MinecraftClient.getInstance().options;
        o.getViewDistance().setValue(6);
        o.getSimulationDistance().setValue(5);
        o.getEntityDistanceScaling().setValue(0.5);
        o.getParticles().setValue(net.minecraft.particle.ParticlesMode.MINIMAL);
        o.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
        o.getEntityShadows().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getEnableVsync().setValue(false);
        o.write();
    }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    private void centered(DrawContext c, String text, int x, int y, int w, int color) {
        String cut = textRenderer.getWidth(text) > w - 4 ? textRenderer.trimToWidth(text, w - 10) + ".." : text;
        c.drawTextWithShadow(textRenderer, cut, x + (w - textRenderer.getWidth(cut)) / 2, y, color);
    }

    private final long slideStart = System.nanoTime();

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        float t = Math.min(1.0F, (System.nanoTime() - slideStart) / 220_000_000.0F);
        float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(0.0F, (1.0F - ease) * 24.0F);
        renderPanel(c, mouseX, mouseY, delta);
        c.getMatrices().popMatrix();
    }

    private void renderPanel(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), w = panelW(), h = panelH(), a = accent();
        long now = System.nanoTime();
        if (openedAt == 0L) openedAt = now;
        float time = (now - openedAt) / 1.0e9F;
        float dt = frameAt == 0L ? 0.0F : Math.min(0.05F, (now - frameAt) / 1.0e9F);
        frameAt = now;
        float ease = 1.0F - (float) Math.exp(-dt * 18.0F);
        if (dings < 3 && time >= dings * 0.13F) {
            dings++;
            CeroUiFeedback.ding();
        }
        float in = Math.min(1.0F, time * 5.0F);
        c.fill(0, 0, width, height, 0x90000000);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(0.0F, (1.0F - in) * (1.0F - in) * 30.0F);
        CeroTheme.panel(c, x, y, w, h);
        c.fill(x + 74, y + 5, x + 75, y + h - 5, 0x50FF2B3D);
        CeroLogo.draw(c, x + 8, y + 5, 1);
        c.drawTextWithShadow(textRenderer, "RUBY", x + 29, y + 9, CeroTheme.TEXT);
        c.drawTextWithShadow(textRenderer, query.isEmpty() ? TABS[tab] : "Find: " + query + "_", listX(), y + 11, a);
        CeroTheme.round(c, emoteX(), y + 6, 50, 16, 0xFF9C0F1E);
        c.drawTextWithShadow(textRenderer, "EMOTES", emoteX() + 7, y + 10, CeroTheme.TEXT);
        c.drawTextWithShadow(textRenderer, "x", x + w - 14, y + 10, CeroTheme.MUTED);

        float goal = tabY(tab);
        if (pillY == 0.0F) pillY = goal;
        pillY += (goal - pillY) * ease;
        float since = (now - pickedAt) / 1.0e9F;
        int shake = since < 0.4F ? Math.round((float) Math.sin(since * 70.0F) * 3.0F * (1.0F - since / 0.4F)) : 0;
        if (query.isEmpty()) CeroTheme.round(c, x + 4 + shake, Math.round(pillY), 67, tabH(), a);
        for (int i = 0; i < TABS.length; i++) {
            boolean on = i == tab && query.isEmpty();
            c.drawTextWithShadow(textRenderer, TABS[i], x + 10 + (on ? shake : 0), tabY(i) + (tabH() - 8) / 2,
                    on ? CeroTheme.TEXT : CeroTheme.MUTED);
        }

        int lx = listX(), ly = listY(), lw = listW();
        c.enableScissor(lx, ly, lx + lw, ly + listH());
        for (int i = Math.max(0, scroll / ROW); i < rows.size(); i++) {
            int cy = ly + i * ROW - scroll;
            if (cy > ly + listH()) break;
            float k = Math.max(0.0F, Math.min(1.0F, (now - Math.max(openedAt, pickedAt)) / 1.0e9F * 6.0F - (i % 12) * 0.08F));
            if (k <= 0.0F) continue;
            int cx = lx + Math.round((1 - k) * (1 - k) * (1 - k) * 60);
            Entry e = rows.get(i);
            boolean hover = mouseX >= lx && mouseX < lx + lw && mouseY >= cy && mouseY < cy + CARD;
            String value = e.value().get();
            boolean on = value.equals("ON"), off = value.equals("OFF");
            float[] v = anim.computeIfAbsent(e.title(), key -> new float[]{0.0F, on ? 1.0F : 0.0F});
            v[0] += ((hover ? 1.0F : 0.0F) - v[0]) * ease;
            v[1] += ((on ? 1.0F : 0.0F) - v[1]) * ease;
            CeroTheme.round(c, cx, cy, lw, CARD, 0xFF000000 | CeroVisuals.mix(0x1D1014, 0x3A151C, v[0]));
            c.fill(cx + 1, cy + 5, cx + 3, cy + CARD - 5, on ? a : 0x50FFFFFF);
            c.drawTextWithShadow(textRenderer, e.title(), cx + 9 + Math.round(v[0] * 3), cy + 6, CeroTheme.TEXT);
            if (on || off) {
                CeroTheme.round(c, cx + lw - 28, cy + 5, 22, 10, 0xFF000000 | CeroVisuals.mix(0x3A2A2E, 0xE0182A, v[1]));
                CeroTheme.round(c, cx + lw - 27 + Math.round(v[1] * 11.0F), cy + 6, 9, 8, 0xFFFFFFFF);
            } else {
                String shown = e.step() ? "- " + value + " +" : value.equals(">") ? ">" : value;
                c.drawTextWithShadow(textRenderer, shown, cx + lw - textRenderer.getWidth(shown) - 8, cy + 6, 0xFFFF7A84);
            }
        }
        c.disableScissor();
        if (maxScroll() > 0) {
            int bar = Math.max(10, listH() * listH() / contentH());
            int by = ly + (listH() - bar) * scroll / maxScroll();
            c.fill(lx + lw + 4, by, lx + lw + 6, by + bar, a);
        }
        c.drawCenteredTextWithShadow(textRenderer, CeroDiag.line(), x + w / 2, y + h + 4, CeroTheme.MUTED);
        c.getMatrices().popMatrix();
        super.render(c, mouseX, mouseY, delta);
    }

    private static boolean supportsDesktopWindowResizing() {
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        String runtime = System.getProperty("java.runtime.name", "").toLowerCase(java.util.Locale.ROOT);
        String vm = System.getProperty("java.vm.name", "").toLowerCase(java.util.Locale.ROOT);

        if (os.contains("ios") || os.contains("iphone") || runtime.contains("android")
                || vm.contains("dalvik") || vm.contains("art")) return false;
        if (!(os.contains("windows") || os.contains("mac") || os.contains("linux"))) return false;

        try {
            GLFW.class.getMethod("glfwSetWindowAspectRatio", long.class, int.class, int.class);
            GLFW.class.getMethod("glfwSetWindowSize", long.class, int.class, int.class);
            return true;
        } catch (NoSuchMethodException | LinkageError unavailable) {
            return false;
        }
    }

    static void applyAspectRatioPreset() {
        if (!supportsDesktopWindowResizing()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        long handle = mc.getWindow().getHandle();
        if (handle == 0L) return;
        if (CeroConfig.aspectRatioMode == 0) {
            GLFW.glfwSetWindowAspectRatio(handle, GLFW.GLFW_DONT_CARE, GLFW.GLFW_DONT_CARE);
            return;
        }
        int numerator = switch (CeroConfig.aspectRatioMode) {
            case 1 -> 16;
            case 2 -> 16;
            case 3 -> 4;
            case 4 -> 21;
            default -> 0;
        };
        int denominator = switch (CeroConfig.aspectRatioMode) {
            case 1 -> 9;
            case 2 -> 10;
            case 3 -> 3;
            case 4 -> 9;
            default -> 0;
        };
        if (numerator <= 0 || denominator <= 0) return;

        int windowWidth = mc.getWindow().getWidth();
        int windowHeight = mc.getWindow().getHeight();
        if (windowWidth <= 0 || windowHeight <= 0) return;

        GLFW.glfwSetWindowAspectRatio(handle, numerator, denominator);
        int targetHeight = Math.max(360, Math.round(windowWidth * (float) denominator / numerator));
        GLFW.glfwSetWindowSize(handle, windowWidth, targetHeight);
    }

    // Act on release, so dragging to scroll (touch launchers) doesn't flip a setting.
    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) { dragged = 0; return true; }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        dragged += Math.abs(dy);
        scroll = clamp(scroll - (int) Math.round(dy), 0, maxScroll());
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragged > 4) return true;
        double mx = click.x(), my = click.y();
        int x = left(), y = top(), w = panelW();
        if (mx >= x + w - 20 && mx < x + w && my >= y && my < y + 20) { close(); return true; }
        if (mx >= emoteX() && mx < emoteX() + 50 && my >= y + 3 && my < y + 21) {
            CeroUiFeedback.playClick();
            MinecraftClient.getInstance().setScreen(new CeroEmoteWheelScreen());
            return true;
        }
        int picked = mx >= x && mx < x + 74 && my >= tabY(0) && my < tabY(TABS.length)
                ? (int) ((my - tabY(0)) / tabH()) : -1;
        if (picked >= 0 && picked < TABS.length) {
            tab = picked;
            pickedAt = System.nanoTime();
            CeroUiFeedback.ding();
            query = "";
            scroll = 0;
            CeroUiFeedback.playClick();
            build();
            return true;
        }
        if (mx >= listX() && mx < listX() + listW() && my >= listY() && my < listY() + listH()) {
            double within = mx - listX();
            int i = (int) ((my - listY() + scroll) / ROW);
            if ((my - listY() + scroll) % ROW < CARD && i < rows.size()) {
                Entry e = rows.get(i);
                int direction = 1;
                if (e.step()) {
                    int shown = textRenderer.getWidth("- " + e.value().get() + " +") + 6;
                    if (within < cardW() - shown - 14) return true;
                    direction = within < cardW() - shown / 2.0 ? -1 : 1;
                }
                CeroUiFeedback.playClick();
                e.act().accept(direction);
                CeroConfig.save();
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = clamp(scroll - (int) Math.round(vertical * ROW), 0, maxScroll());
        return true;
    }

    @Override public boolean charTyped(CharInput input) {
        if (query.length() < 20 && input.isValidChar()) {
            query += input.asString();
            scroll = 0;
            build();
        }
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            build();
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_ESCAPE || input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }
    @Override public void close() { CeroConfig.save(); MinecraftClient.getInstance().setScreen(null); }
    @Override public boolean shouldPause() { return false; }
}
