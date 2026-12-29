package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

public final class CeroMainMenuScreen extends CeroTileScreen {
    private final Screen parent;
    public CeroMainMenuScreen() { this(null); }
    public CeroMainMenuScreen(Screen parent) { super("RUBY Client"); this.parent = parent; }

    @Override protected String heading() { return "Welcome back, " + MinecraftClient.getInstance().getSession().getUsername(); }

    @Override protected void addTiles(MinecraftClient mc) {
        tiles.add(new Tile("PLAY SINGLEPLAYER", "Jump into your worlds", 0xFFFFFFFF, () -> mc.setScreen(new SelectWorldScreen(this))));
        tiles.add(new Tile("MULTIPLAYER", "Join a server", 0xFF4FC3F7, () -> mc.setScreen(new CeroMultiplayerScreen(this))));
        tiles.add(new Tile("RUBY MODS", "HUD, visuals, FPS", 0xFFFF5668, () -> mc.setScreen(new CeroScreen())));
        tiles.add(new Tile("COSMETICS", "Hats, wings, more", 0xFFFFC83D, () -> mc.setScreen(new CeroCosmeticsScreen(this))));
        tiles.add(new Tile("OPTIONS", "Game settings", 0xFF9CCC65, () -> mc.setScreen(new OptionsScreen(this, mc.options))));
        tiles.add(new Tile("QUIT GAME", "See you soon", 0xFFB388FF, mc::scheduleStop));
    }

    @Override public void close() { if (parent != null) MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return true; }
}
