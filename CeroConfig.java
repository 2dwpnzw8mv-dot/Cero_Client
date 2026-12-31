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
    public static int keyStyle = 1;
    public static int walkStyle = 0;
    public static int trailFx = 0, auraFx = 0;
    public static int swordSkin = 0, cullDistance = 48;
    public static boolean pvpCounts = true, shieldStatus = true, cooldownBar = true, comboCounter = true,
            sprintStatus = true, saturation = true;
    public static boolean noHurtCam = true, lowFire = true, reachDisplay = true, healthAlert = true,
            freelookToggle = true, zoomToggle = false, cullCosmetics = true;
    public static int zoomLevel = 4;
    public static boolean totemWarning = true;
    public static boolean autoSprint = false, deathCoords = true, breakWarning = true;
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
    public static int worldSky = 2, skyRed = 90, skyGreen = 140, skyBlue = 255;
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

    // ---- Sky / atmosphere ----
    public static boolean skyReactive = true;
    public static int skyAccentR = 255, skyAccentG = 70, skyAccentB = 100;
    public static int skyGlow = 70;
    public static int skyStars = 80;
    public static int starCount = 600;
    public static boolean shootingStars = true;
    public static boolean aurora = true;
    public static int auroraIntensity = 70;
    public static boolean skyRing = true;
    public static boolean skyNebula = true;
    public static boolean atmosphere = true;
    public static boolean ambientMotes = true;
    public static boolean horizonGlow = true;
    public static boolean weatherParticles = true;
    public static boolean screenVignette = false;

    // ---- Weather override ----
    public static int weatherOverride = 0;
    public static int weatherIntensity = 100;
    public static boolean weatherCustomParticles = true;

    // ---- Knife / blade visuals ----
    public static boolean knifeVisuals = true;
    public static int knifeStyle = 0;
    public static int knifeModel = 0;
    public static boolean slashTrails = true;
    public static boolean hitEffects = true;
    public static int killEffect = 1;
    public static boolean swingTrailScreen = true;

    // ---- UI ----
    public static int uiStyle = 3;
    public static boolean uiAnimations = true;
    public static boolean hudGlow = true;
    public static boolean hudWatermark = true;
    public static boolean hudArrayList = true;
    public static boolean fpsGraph = true;
    public static boolean targetHud = false;
    public static boolean legitMode = false;

    // ---- Emotes ----
    public static boolean emoteParticles = true;
    public static int emoteIndex = 0;
    public static boolean emoteWheel = true;

    private CeroConfig() {}

    public static int accentColor() {
        return switch (accentTheme) {
            case 1 -> 0xFFFF111F;
            case 2 -> 0xFFFF5963;
            case 3 -> 0xFFFF1F2C;
            default -> 0xFFFF3B52;
        };
    }

    public static int skyAccentRgb() {
        return (skyAccentR << 16) | (skyAccentG << 8) | skyAccentB;
    }

    /** Enables a subtle, vanilla-friendly visual profile with no overrides or cosmetic overlays. */
    public static void applyLegitPreset() {
        legitMode = true;
        worldSky = 1;
        skyReactive = true;
        skyGlow = 30;
        skyStars = 45;
        starCount = 350;
        shootingStars = false;
        aurora = false;
        skyRing = false;
        skyNebula = false;
        atmosphere = true;
        ambientMotes = false;
        horizonGlow = false;
        weatherOverride = 0;
        screenVignette = false;
        knifeVisuals = false;
        slashTrails = false;
        hitEffects = true;
        killEffect = 0;
        swingTrailScreen = false;
        uiStyle = 2;
        uiAnimations = false;
        hudGlow = false;
        hudWatermark = true;
        hudArrayList = false;
        fpsGraph = false;
        targetHud = false;
        emoteParticles = false;
    }

    /** Full visual profile: every effect on, highest density. */
    public static void applyCrazyPreset() {
        legitMode = false;
        worldSky = 2;
        skyReactive = true;
        skyGlow = 85;
        skyStars = 95;
        starCount = 900;
        shootingStars = true;
        aurora = true;
        auroraIntensity = 85;
        skyRing = true;
        skyNebula = true;
        atmosphere = true;
        ambientMotes = true;
        horizonGlow = true;
        weatherParticles = true;
        screenVignette = true;
        knifeVisuals = true;
        knifeStyle = 0;
        slashTrails = true;
        hitEffects = true;
        killEffect = 2;
        swingTrailScreen = true;
        uiStyle = 3;
        uiAnimations = true;
        hudGlow = true;
        hudWatermark = true;
        hudArrayList = true;
        fpsGraph = true;
        targetHud = true;
        emoteParticles = true;
    }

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
            keyStyle = integer(p, "keyStyle", keyStyle, 0, 5);
            swordSkin = integer(p, "swordSkin", swordSkin, 0, 5);
            cullDistance = integer(p, "cullDistance", cullDistance, 0, 64);
            pvpCounts = bool(p, "pvpCounts", pvpCounts);
            shieldStatus = bool(p, "shieldStatus", shieldStatus);
            cooldownBar = bool(p, "cooldownBar", cooldownBar);
            comboCounter = bool(p, "comboCounter", comboCounter);
            sprintStatus = bool(p, "sprintStatus", sprintStatus);
            saturation = bool(p, "saturation", saturation);
            noHurtCam = bool(p, "noHurtCam", noHurtCam);
            lowFire = bool(p, "lowFire", lowFire);
            reachDisplay = bool(p, "reachDisplay", reachDisplay);
            healthAlert = bool(p, "healthAlert", healthAlert);
            freelookToggle = bool(p, "freelookToggle", freelookToggle);
            zoomToggle = bool(p, "zoomToggle", zoomToggle);
            cullCosmetics = bool(p, "cullCosmetics", cullCosmetics);
            totemWarning = bool(p, "totemWarning", totemWarning);
            zoomLevel = integer(p, "zoomLevel", zoomLevel, 2, 10);
            autoSprint = bool(p, "autoSprint", autoSprint);
            deathCoords = bool(p, "deathCoords", deathCoords);
            breakWarning = bool(p, "breakWarning", breakWarning);
            trailFx = integer(p, "trailFx", trailFx, 0, 4);
            auraFx = integer(p, "auraFx", auraFx, 0, 3);
            walkStyle = integer(p, "walkStyle", walkStyle, 0, 5);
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
            headCosmetic = integer(p, "headCosmetic", headCosmetic, 0, 25);
            faceCosmetic = integer(p, "faceCosmetic", faceCosmetic, 0, 9);
            backCosmetic = integer(p, "backCosmetic", backCosmetic, 0, 16);
            extraCosmetic = integer(p, "extraCosmetic", extraCosmetic, 0, 11);
            cosmeticColor = integer(p, "cosmeticColor", cosmeticColor, 0, 8);
            worldSky = integer(p, "worldSky", worldSky, 0, 13);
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

            skyReactive = bool(p, "skyReactive", skyReactive);
            skyAccentR = integer(p, "skyAccentR", skyAccentR, 0, 255);
            skyAccentG = integer(p, "skyAccentG", skyAccentG, 0, 255);
            skyAccentB = integer(p, "skyAccentB", skyAccentB, 0, 255);
            skyGlow = integer(p, "skyGlow", skyGlow, 0, 100);
            skyStars = integer(p, "skyStars", skyStars, 0, 100);
            starCount = integer(p, "starCount", starCount, 100, 1500);
            shootingStars = bool(p, "shootingStars", shootingStars);
            aurora = bool(p, "aurora", aurora);
            auroraIntensity = integer(p, "auroraIntensity", auroraIntensity, 0, 100);
            skyRing = bool(p, "skyRing", skyRing);
            skyNebula = bool(p, "skyNebula", skyNebula);
            atmosphere = bool(p, "atmosphere", atmosphere);
            ambientMotes = bool(p, "ambientMotes", ambientMotes);
            horizonGlow = bool(p, "horizonGlow", horizonGlow);
            weatherParticles = bool(p, "weatherParticles", weatherParticles);
            screenVignette = bool(p, "screenVignette", screenVignette);
            weatherOverride = integer(p, "weatherOverride", weatherOverride, 0, 9);
            weatherIntensity = integer(p, "weatherIntensity", weatherIntensity, 0, 100);
            weatherCustomParticles = bool(p, "weatherCustomParticles", weatherCustomParticles);
            knifeVisuals = bool(p, "knifeVisuals", knifeVisuals);
            knifeStyle = integer(p, "knifeStyle", knifeStyle, 0, 5);
            knifeModel = integer(p, "knifeModel", knifeModel, 0, 2);
            slashTrails = bool(p, "slashTrails", slashTrails);
            hitEffects = bool(p, "hitEffects", hitEffects);
            killEffect = integer(p, "killEffect", killEffect, 0, 3);
            swingTrailScreen = bool(p, "swingTrailScreen", swingTrailScreen);
            uiStyle = integer(p, "uiStyle", uiStyle, 0, 3);
            uiAnimations = bool(p, "uiAnimations", uiAnimations);
            hudGlow = bool(p, "hudGlow", hudGlow);
            hudWatermark = bool(p, "hudWatermark", hudWatermark);
            hudArrayList = bool(p, "hudArrayList", hudArrayList);
            fpsGraph = bool(p, "fpsGraph", fpsGraph);
            targetHud = bool(p, "targetHud", targetHud);
            legitMode = bool(p, "legitMode", legitMode);
            emoteParticles = bool(p, "emoteParticles", emoteParticles);
            emoteIndex = integer(p, "emoteIndex", emoteIndex, 0, 15);
            emoteWheel = bool(p, "emoteWheel", emoteWheel);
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
        p.setProperty("keyStyle", Integer.toString(keyStyle));
        p.setProperty("swordSkin", Integer.toString(swordSkin));
        p.setProperty("cullDistance", Integer.toString(cullDistance));
        p.setProperty("pvpCounts", Boolean.toString(pvpCounts));
        p.setProperty("shieldStatus", Boolean.toString(shieldStatus));
        p.setProperty("cooldownBar", Boolean.toString(cooldownBar));
        p.setProperty("comboCounter", Boolean.toString(comboCounter));
        p.setProperty("sprintStatus", Boolean.toString(sprintStatus));
        p.setProperty("saturation", Boolean.toString(saturation));
        p.setProperty("noHurtCam", Boolean.toString(noHurtCam));
        p.setProperty("lowFire", Boolean.toString(lowFire));
        p.setProperty("reachDisplay", Boolean.toString(reachDisplay));
        p.setProperty("healthAlert", Boolean.toString(healthAlert));
        p.setProperty("freelookToggle", Boolean.toString(freelookToggle));
        p.setProperty("zoomToggle", Boolean.toString(zoomToggle));
        p.setProperty("cullCosmetics", Boolean.toString(cullCosmetics));
        p.setProperty("totemWarning", Boolean.toString(totemWarning));
        p.setProperty("zoomLevel", Integer.toString(zoomLevel));
        p.setProperty("autoSprint", Boolean.toString(autoSprint));
        p.setProperty("deathCoords", Boolean.toString(deathCoords));
        p.setProperty("breakWarning", Boolean.toString(breakWarning));
        p.setProperty("trailFx", Integer.toString(trailFx));
        p.setProperty("auraFx", Integer.toString(auraFx));
        p.setProperty("walkStyle", Integer.toString(walkStyle));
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

        p.setProperty("skyReactive", Boolean.toString(skyReactive));
        p.setProperty("skyAccentR", Integer.toString(skyAccentR));
        p.setProperty("skyAccentG", Integer.toString(skyAccentG));
        p.setProperty("skyAccentB", Integer.toString(skyAccentB));
        p.setProperty("skyGlow", Integer.toString(skyGlow));
        p.setProperty("skyStars", Integer.toString(skyStars));
        p.setProperty("starCount", Integer.toString(starCount));
        p.setProperty("shootingStars", Boolean.toString(shootingStars));
        p.setProperty("aurora", Boolean.toString(aurora));
        p.setProperty("auroraIntensity", Integer.toString(auroraIntensity));
        p.setProperty("skyRing", Boolean.toString(skyRing));
        p.setProperty("skyNebula", Boolean.toString(skyNebula));
        p.setProperty("atmosphere", Boolean.toString(atmosphere));
        p.setProperty("ambientMotes", Boolean.toString(ambientMotes));
        p.setProperty("horizonGlow", Boolean.toString(horizonGlow));
        p.setProperty("weatherParticles", Boolean.toString(weatherParticles));
        p.setProperty("screenVignette", Boolean.toString(screenVignette));
        p.setProperty("weatherOverride", Integer.toString(weatherOverride));
        p.setProperty("weatherIntensity", Integer.toString(weatherIntensity));
        p.setProperty("weatherCustomParticles", Boolean.toString(weatherCustomParticles));
        p.setProperty("knifeVisuals", Boolean.toString(knifeVisuals));
        p.setProperty("knifeStyle", Integer.toString(knifeStyle));
        p.setProperty("knifeModel", Integer.toString(knifeModel));
        p.setProperty("slashTrails", Boolean.toString(slashTrails));
        p.setProperty("hitEffects", Boolean.toString(hitEffects));
        p.setProperty("killEffect", Integer.toString(killEffect));
        p.setProperty("swingTrailScreen", Boolean.toString(swingTrailScreen));
        p.setProperty("uiStyle", Integer.toString(uiStyle));
        p.setProperty("uiAnimations", Boolean.toString(uiAnimations));
        p.setProperty("hudGlow", Boolean.toString(hudGlow));
        p.setProperty("hudWatermark", Boolean.toString(hudWatermark));
        p.setProperty("hudArrayList", Boolean.toString(hudArrayList));
        p.setProperty("fpsGraph", Boolean.toString(fpsGraph));
        p.setProperty("targetHud", Boolean.toString(targetHud));
        p.setProperty("legitMode", Boolean.toString(legitMode));
        p.setProperty("emoteParticles", Boolean.toString(emoteParticles));
        p.setProperty("emoteIndex", Integer.toString(emoteIndex));
        p.setProperty("emoteWheel", Boolean.toString(emoteWheel));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "RUBY Client 3.0.0 settings");
            }
        } catch (IOException ignored) {
            // The client remains usable even if saving fails.
        }
    }
}
