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
    public static boolean showCoordinates = false;
    public static boolean showArmor = false;
    public static boolean animations = true;
    public static boolean compactHud = false;
    public static int accentTheme = 0;
    public static int menuSkyTheme = 0;
    public static boolean menuDecorations = true;
    public static boolean reduceParticles = false;
    public static boolean lowEndMode = false;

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
            showCoordinates = bool(p, "showCoordinates", showCoordinates);
            showArmor = bool(p, "showArmor", showArmor);
            animations = bool(p, "animations", animations);
            compactHud = bool(p, "compactHud", compactHud);
            accentTheme = integer(p, "accentTheme", accentTheme, 0, 3);
            menuSkyTheme = integer(p, "menuSkyTheme", menuSkyTheme, 0, 3);
            menuDecorations = bool(p, "menuDecorations", menuDecorations);
            reduceParticles = bool(p, "reduceParticles", reduceParticles);
            lowEndMode = bool(p, "lowEndMode", lowEndMode);
        } catch (IOException ignored) {
            // Defaults remain active if the config cannot be read.
        }
    }

    private static int integer(Properties p, String key, int fallback, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, Integer.toString(fallback))))); }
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
        p.setProperty("showCoordinates", Boolean.toString(showCoordinates));
        p.setProperty("showArmor", Boolean.toString(showArmor));
        p.setProperty("animations", Boolean.toString(animations));
        p.setProperty("compactHud", Boolean.toString(compactHud));
        p.setProperty("accentTheme", Integer.toString(accentTheme));
        p.setProperty("menuSkyTheme", Integer.toString(menuSkyTheme));
        p.setProperty("menuDecorations", Boolean.toString(menuDecorations));
        p.setProperty("reduceParticles", Boolean.toString(reduceParticles));
        p.setProperty("lowEndMode", Boolean.toString(lowEndMode));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "CERO Client settings");
            }
        } catch (IOException ignored) {
            // The client remains usable even if saving fails.
        }
    }
}
