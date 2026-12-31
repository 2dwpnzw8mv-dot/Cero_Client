package gg.cero.client;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/** One-time switch to the red look with the useful widgets turned on. */
public final class CeroRedUpgrade {
    private CeroRedUpgrade() {}

    public static void apply() {
        Path marker = FabricLoader.getInstance().getConfigDir().resolve("cero-red-4.marker");
        if (Files.exists(marker)) return;
        CeroConfig.showFps = CeroConfig.showCps = CeroConfig.showPing = true;
        CeroConfig.showKeystrokes = CeroConfig.showCoordinates = CeroConfig.showArmor = true;
        CeroConfig.showPotionHud = true;
        CeroConfig.accentTheme = 0;
        CeroConfig.worldSky = 5;
        CeroConfig.skyAccentR = 255;
        CeroConfig.skyAccentG = 30;
        CeroConfig.skyAccentB = 30;
        CeroConfig.starCount = 300;
        CeroConfig.skyNebula = false;
        CeroConfig.aurora = false;
        CeroConfig.save();
        try { Files.writeString(marker, "done"); } catch (java.io.IOException ignored) {}
    }
}
