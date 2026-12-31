package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.OpenToLanScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.text.Text;

public final class CeroPauseScreen extends CeroTileScreen {
    public CeroPauseScreen() { super("RUBY Paused"); }

    @Override protected String heading() { return "Game paused"; }

    @Override protected void addTiles(MinecraftClient mc) {
        tiles.add(new Tile("BACK TO GAME", "Keep playing", 0xFFFFFFFF, this::close));
        tiles.add(new Tile("RUBY MODS", "HUD, visuals, FPS", 0xFFFF5668, () -> mc.setScreen(new CeroScreen())));
        tiles.add(new Tile("COSMETICS", "Change your look", 0xFFFFC83D, () -> mc.setScreen(new CeroCosmeticsScreen(this))));
        tiles.add(new Tile("OPTIONS", "Game settings", 0xFF9CCC65, () -> mc.setScreen(new OptionsScreen(this, mc.options))));
        if (mc.player != null) {
            tiles.add(new Tile("ADVANCEMENTS", "Your progress", 0xFF4FC3F7,
                    () -> mc.setScreen(new AdvancementsScreen(mc.player.networkHandler.getAdvancementHandler(), this))));
            tiles.add(new Tile("STATISTICS", "Your numbers", 0xFF4DB6AC,
                    () -> mc.setScreen(new StatsScreen(this, mc.player.getStatHandler()))));
        }
        if (mc.isIntegratedServerRunning()) {
            tiles.add(new Tile("OPEN TO LAN", "Play with friends", 0xFFFF8A65, () -> mc.setScreen(new OpenToLanScreen(this))));
        }
        tiles.add(new Tile(mc.isInSingleplayer() ? "SAVE AND QUIT" : "DISCONNECT", "Leave this world", 0xFFFF767E,
                () -> mc.disconnect(Text.literal("Disconnected"))));
    }

    @Override public void close() { MinecraftClient.getInstance().setScreen(null); }
    @Override public boolean shouldPause() { return true; }
}
