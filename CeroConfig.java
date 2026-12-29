package gg.cero.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class CeroConfig {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("cero-client.properties");

    public static boolean showFps = false;
    public static boolean showFrameTime = false;
    public static boolean showAverageFps = false;
    public static boolean showCps = false;
    public static boolean showPing = false;
    public static boolean showKeystrokes = false;
    public static boolean showKeySpace = true;
    public static boolean showKeyMouseButtons = true;
    public static boolean showCoordinates = false;
    public static boolean showArmor = false;
    public static boolean badges = true;
    public static String badgeServer = "";
    public static boolean animations = true;
    public static boolean emotesEnabled = true;
    public static boolean compactHud = false;
    public static int accentTheme = 0;
    public static int menuSkyTheme = 0;
    public static int aspectRatioMode = 0;
    public static boolean menuDecorations = true;
    public static boolean reduceParticles = false;
    public static boolean lowEndMode = false;
    public static boolean disableClouds = false;
    public static boolean disableEntityShadows = false;
    public static boolean noParticles = false;
    public static boolean noFog = false;
    public static boolean noLavaOverlay = false;
    public static boolean noWaterOverlay = false;
    public static boolean removeCaveAmbience = false;
    public static boolean showInventoryHud = false;
    public static boolean showPotionHud = false;
    public static boolean showWings = false;
    public static int headCosmetic = 0;
    public static int faceCosmetic = 0, backCosmetic = 0, extraCosmetic = 0, cosmeticColor = 0;
    public static int worldSky = 0, skyRed = 90, skyGreen = 140, skyBlue = 255;
    public static float viewModelAnimationSpeed = 1.0f;
    public static int hudStatsX = -1, hudStatsY = -1;
    public static int hudCoordsX = -1, hudCoordsY = -1;
    public static int hudKeysX = -1, hudKeysY = -1;
    public static int hudArmorX = -1, hudArmorY = -1;
    public static int hudInventoryX = -1, hudInventoryY = -1;
    public static int hudPotionX = -1, hudPotionY = -1;
    public static int hudVoiceX = -1, hudVoiceY = -1;
    public static boolean showVoiceIndicator = true;
    public static boolean customCrosshair = true;
    public static boolean crosshairTargetColor = true;
    public static int crosshairStyle = 0;
    public static int crosshairSize = 7;
    public static int crosshairThickness = 2;
    public static int crosshairGap = 3;
    public static int crosshairColor = 0;
    public static boolean fullBright = false;
    public static boolean viewModelEnabled = false;
    public static float viewModelX = 0.0f, viewModelY = 0.0f, viewModelZ = 0.0f, viewModelScale = 1.0f;

    private CeroConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            showFps = bool(p, "showFps", showFps);
            showFrameTime = bool(p, "showFrameTime", showFrameTime);
            showAverageFps = bool(p, "showAverageFps", showAverageFps);
            showCps = bool(p, "showCps", showCps);
            showPing = bool(p, "showPing", showPing);
            showKeystrokes = bool(p, "showKeystrokes", showKeystrokes);
            showKeySpace = bool(p, "showKeySpace", showKeySpace);
            showKeyMouseButtons = bool(p, "showKeyMouseButtons", showKeyMouseButtons);
            showCoordinates = bool(p, "showCoordinates", showCoordinates);
            showArmor = bool(p, "showArmor", showArmor);
            badges = bool(p, "badges", badges);
            badgeServer = p.getProperty("badgeServer", badgeServer).trim();
            animations = bool(p, "animations", animations);
            emotesEnabled = bool(p, "emotesEnabled", emotesEnabled);
            compactHud = bool(p, "compactHud", compactHud);
            accentTheme = integer(p, "accentTheme", accentTheme, 0, 3);
            menuSkyTheme = integer(p, "menuSkyTheme", menuSkyTheme, 0, 3);
            aspectRatioMode = integer(p, "aspectRatioMode", aspectRatioMode, 0, 4);
            menuDecorations = bool(p, "menuDecorations", menuDecorations);
            reduceParticles = bool(p, "reduceParticles", reduceParticles);
            lowEndMode = bool(p, "lowEndMode", lowEndMode);
            disableClouds = bool(p, "disableClouds", disableClouds);
            disableEntityShadows = bool(p, "disableEntityShadows", disableEntityShadows);
            noParticles = bool(p, "noParticles", noParticles);
            noFog = bool(p, "noFog", noFog);
            noLavaOverlay = bool(p, "noLavaOverlay", noLavaOverlay);
            noWaterOverlay = bool(p, "noWaterOverlay", noWaterOverlay);
            removeCaveAmbience = bool(p, "removeCaveAmbience", removeCaveAmbience);
            showInventoryHud = bool(p, "showInventoryHud", showInventoryHud);
            showPotionHud = bool(p, "showPotionHud", showPotionHud);
            showWings = bool(p, "showWings", showWings);
            headCosmetic = integer(p, "headCosmetic", headCosmetic, 0, 12);
            faceCosmetic = integer(p, "faceCosmetic", faceCosmetic, 0, 4);
            backCosmetic = integer(p, "backCosmetic", backCosmetic, 0, 7);
            extraCosmetic = integer(p, "extraCosmetic", extraCosmetic, 0, 3);
            cosmeticColor = integer(p, "cosmeticColor", cosmeticColor, 0, 8);
            worldSky = integer(p, "worldSky", worldSky, 0, 8);
            skyRed = integer(p, "skyRed", skyRed, 0, 255);
            skyGreen = integer(p, "skyGreen", skyGreen, 0, 255);
            skyBlue = integer(p, "skyBlue", skyBlue, 0, 255);
            if (p.getProperty("backCosmetic") == null && showWings) backCosmetic = 1;

            viewModelAnimationSpeed = decimal(p, "viewModelAnimationSpeed", viewModelAnimationSpeed, 0.25f, 3.0f);
            hudStatsX = integer(p, "hudStatsX", hudStatsX, -1, 10000);
            hudStatsY = integer(p, "hudStatsY", hudStatsY, -1, 10000);
            hudCoordsX = integer(p, "hudCoordsX", hudCoordsX, -1, 10000);
            hudCoordsY = integer(p, "hudCoordsY", hudCoordsY, -1, 10000);
            hudKeysX = integer(p, "hudKeysX", hudKeysX, -1, 10000);
            hudKeysY = integer(p, "hudKeysY", hudKeysY, -1, 10000);
            hudArmorX = integer(p, "hudArmorX", hudArmorX, -1, 10000);
            hudArmorY = integer(p, "hudArmorY", hudArmorY, -1, 10000);
            hudInventoryX = integer(p, "hudInventoryX", hudInventoryX, -1, 10000);
            hudInventoryY = integer(p, "hudInventoryY", hudInventoryY, -1, 10000);
            hudPotionX = integer(p, "hudPotionX", hudPotionX, -1, 10000);
            hudPotionY = integer(p, "hudPotionY", hudPotionY, -1, 10000);
            hudVoiceX = integer(p, "hudVoiceX", hudVoiceX, -1, 10000);
            hudVoiceY = integer(p, "hudVoiceY", hudVoiceY, -1, 10000);
            showVoiceIndicator = bool(p, "showVoiceIndicator", showVoiceIndicator);
            customCrosshair = bool(p, "customCrosshair", customCrosshair);
            crosshairTargetColor = bool(p, "crosshairTargetColor", crosshairTargetColor);
            crosshairStyle = integer(p, "crosshairStyle", crosshairStyle, 0, 2);
            crosshairSize = integer(p, "crosshairSize", crosshairSize, 2, 14);
            crosshairThickness = integer(p, "crosshairThickness", crosshairThickness, 1, 5);
            crosshairGap = integer(p, "crosshairGap", crosshairGap, 0, 8);
            crosshairColor = integer(p, "crosshairColor", crosshairColor, 0, 4);
            fullBright = bool(p, "fullBright", fullBright);
            viewModelEnabled = bool(p, "viewModelEnabled", viewModelEnabled);
            viewModelX = decimal(p, "viewModelX", viewModelX, -1.5f, 1.5f);
            viewModelY = decimal(p, "viewModelY", viewModelY, -1.5f, 1.5f);
            viewModelZ = decimal(p, "viewModelZ", viewModelZ, -1.5f, 1.5f);
            viewModelScale = decimal(p, "viewModelScale", viewModelScale, 0.5f, 1.5f);
        } catch (IOException ignored) {
            // Defaults remain active if the config cannot be read.
        }
    }

    private static int integer(Properties p, String key, int fallback, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, Integer.toString(fallback))))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static float decimal(Properties p, String key, float fallback, float min, float max) {
        try { return Math.max(min, Math.min(max, Float.parseFloat(p.getProperty(key, Float.toString(fallback))))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(fallback)));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("showFps", Boolean.toString(showFps));
        p.setProperty("showFrameTime", Boolean.toString(showFrameTime));
        p.setProperty("showAverageFps", Boolean.toString(showAverageFps));
        p.setProperty("showCps", Boolean.toString(showCps));
        p.setProperty("showPing", Boolean.toString(showPing));
        p.setProperty("showKeystrokes", Boolean.toString(showKeystrokes));
        p.setProperty("showKeySpace", Boolean.toString(showKeySpace));
        p.setProperty("showKeyMouseButtons", Boolean.toString(showKeyMouseButtons));
        p.setProperty("showCoordinates", Boolean.toString(showCoordinates));
        p.setProperty("showArmor", Boolean.toString(showArmor));
        p.setProperty("badges", Boolean.toString(badges));
        p.setProperty("badgeServer", badgeServer);
        p.setProperty("animations", Boolean.toString(animations));
        p.setProperty("emotesEnabled", Boolean.toString(emotesEnabled));
        p.setProperty("compactHud", Boolean.toString(compactHud));
        p.setProperty("accentTheme", Integer.toString(accentTheme));
        p.setProperty("menuSkyTheme", Integer.toString(menuSkyTheme));
        p.setProperty("aspectRatioMode", Integer.toString(aspectRatioMode));
        p.setProperty("menuDecorations", Boolean.toString(menuDecorations));
        p.setProperty("reduceParticles", Boolean.toString(reduceParticles));
        p.setProperty("lowEndMode", Boolean.toString(lowEndMode));
        p.setProperty("disableClouds", Boolean.toString(disableClouds));
        p.setProperty("disableEntityShadows", Boolean.toString(disableEntityShadows));
        p.setProperty("noParticles", Boolean.toString(noParticles));
        p.setProperty("noFog", Boolean.toString(noFog));
        p.setProperty("noLavaOverlay", Boolean.toString(noLavaOverlay));
        p.setProperty("noWaterOverlay", Boolean.toString(noWaterOverlay));
        p.setProperty("removeCaveAmbience", Boolean.toString(removeCaveAmbience));
        p.setProperty("showInventoryHud", Boolean.toString(showInventoryHud));
        p.setProperty("showPotionHud", Boolean.toString(showPotionHud));
        p.setProperty("showWings", Boolean.toString(showWings));
        p.setProperty("faceCosmetic", Integer.toString(faceCosmetic));
        p.setProperty("backCosmetic", Integer.toString(backCosmetic));
        p.setProperty("extraCosmetic", Integer.toString(extraCosmetic));
        p.setProperty("cosmeticColor", Integer.toString(cosmeticColor));
        p.setProperty("worldSky", Integer.toString(worldSky));
        p.setProperty("skyRed", Integer.toString(skyRed));
        p.setProperty("skyGreen", Integer.toString(skyGreen));
        p.setProperty("skyBlue", Integer.toString(skyBlue));
        p.setProperty("headCosmetic", Integer.toString(headCosmetic));
        p.setProperty("viewModelAnimationSpeed", Float.toString(viewModelAnimationSpeed));
        p.setProperty("hudStatsX", Integer.toString(hudStatsX)); p.setProperty("hudStatsY", Integer.toString(hudStatsY));
        p.setProperty("hudCoordsX", Integer.toString(hudCoordsX)); p.setProperty("hudCoordsY", Integer.toString(hudCoordsY));
        p.setProperty("hudKeysX", Integer.toString(hudKeysX)); p.setProperty("hudKeysY", Integer.toString(hudKeysY));
        p.setProperty("hudArmorX", Integer.toString(hudArmorX)); p.setProperty("hudArmorY", Integer.toString(hudArmorY));
        p.setProperty("hudInventoryX", Integer.toString(hudInventoryX)); p.setProperty("hudInventoryY", Integer.toString(hudInventoryY));
        p.setProperty("hudPotionX", Integer.toString(hudPotionX)); p.setProperty("hudPotionY", Integer.toString(hudPotionY));
        p.setProperty("hudVoiceX", Integer.toString(hudVoiceX)); p.setProperty("hudVoiceY", Integer.toString(hudVoiceY));
        p.setProperty("showVoiceIndicator", Boolean.toString(showVoiceIndicator));
        p.setProperty("customCrosshair", Boolean.toString(customCrosshair));
        p.setProperty("crosshairTargetColor", Boolean.toString(crosshairTargetColor));
        p.setProperty("crosshairStyle", Integer.toString(crosshairStyle));
        p.setProperty("crosshairSize", Integer.toString(crosshairSize));
        p.setProperty("crosshairThickness", Integer.toString(crosshairThickness));
        p.setProperty("crosshairGap", Integer.toString(crosshairGap));
        p.setProperty("crosshairColor", Integer.toString(crosshairColor));
        p.setProperty("fullBright", Boolean.toString(fullBright));
        p.setProperty("viewModelEnabled", Boolean.toString(viewModelEnabled));
        p.setProperty("viewModelX", Float.toString(viewModelX)); p.setProperty("viewModelY", Float.toString(viewModelY));
        p.setProperty("viewModelZ", Float.toString(viewModelZ)); p.setProperty("viewModelScale", Float.toString(viewModelScale));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "RUBY Client settings");
            }
        } catch (IOException ignored) {
            // The client remains usable even if saving fails.
        }
    }
}
