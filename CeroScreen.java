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

/** Right Shift menu. Sized from the screen, with a clipped, scrollable list so nothing can overflow. */
public final class CeroScreen extends Screen {
    private static final String[] TABS = {"HUD", "VISUAL", "PERF", "VMODEL", "KEYS", "AIM", "EMOTES", "EXTRA"};
    private static final int ROW = 51, CARD = 46, GAP = 5;
    private String query = "";
    private static int tab;

    /** step is true for -/+ rows. act receives -1 or +1. */
    private record Entry(String title, Supplier<String> value, boolean step, IntConsumer act) {}

    private final List<Entry> rows = new ArrayList<>();
    private int scroll;
    private double dragged;

    public CeroScreen() { super(Text.literal("RUBY Client")); }

    private int panelW() { return Math.min(420, width - 12); }
    private int panelH() { return Math.min(260, height - 12); }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int listX() { return left() + 90; }
    private int listY() { return top() + 32; }
    private int listW() { return panelW() - 98; }
    private int listH() { return panelH() - 40; }
    private int tabH() { return Math.min(26, (panelH() - 30) / TABS.length); }
    private int cols() { return Math.max(2, listW() / 96); }
    private int cardW() { return (listW() - 6 - (cols() - 1) * GAP) / cols(); }
    private int contentH() { return (rows.size() + cols() - 1) / cols() * ROW; }
    private int maxScroll() { return Math.max(0, contentH() - listH()); }
    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFFFF7777;
            case 2 -> 0xFFFF5555;
            case 3 -> 0xFFCC3333;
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
        rows.add(new Entry(title, value, true, act));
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

    private void addTab(int which) {
        switch (which) {
            case 0 -> {
                cycle("EDIT HUD LAYOUT", () -> ">", () -> MinecraftClient.getInstance().setScreen(new CeroHudEditorScreen()));
                toggle("FPS counter", () -> CeroConfig.showFps, v -> CeroConfig.showFps = v);
                toggle("Frame time", () -> CeroConfig.showFrameTime, v -> CeroConfig.showFrameTime = v);
                toggle("Average FPS", () -> CeroConfig.showAverageFps, v -> CeroConfig.showAverageFps = v);
                toggle("CPS counter", () -> CeroConfig.showCps, v -> CeroConfig.showCps = v);
                toggle("Ping", () -> CeroConfig.showPing, v -> CeroConfig.showPing = v);
                toggle("Keystrokes", () -> CeroConfig.showKeystrokes, v -> CeroConfig.showKeystrokes = v);
                toggle("Space bar", () -> CeroConfig.showKeySpace, v -> CeroConfig.showKeySpace = v);
                toggle("Mouse buttons", () -> CeroConfig.showKeyMouseButtons, v -> CeroConfig.showKeyMouseButtons = v);
                toggle("Coordinates", () -> CeroConfig.showCoordinates, v -> CeroConfig.showCoordinates = v);
                toggle("Armor status", () -> CeroConfig.showArmor, v -> CeroConfig.showArmor = v);
            }
            case 1 -> {
                cycle("Cosmetics", () -> ">", () -> MinecraftClient.getInstance().setScreen(new CeroCosmeticsScreen(this)));
                cycle("Accent color", () -> new String[]{"RUBY", "CRIMSON", "ROSE", "CHERRY"}[CeroConfig.accentTheme],
                        () -> CeroConfig.accentTheme = (CeroConfig.accentTheme + 1) % 4);
                cycle("Menu sky", () -> new String[]{"OBSIDIAN", "MIDNIGHT", "AURORA", "SUNSET"}[CeroConfig.menuSkyTheme],
                        () -> CeroConfig.menuSkyTheme = (CeroConfig.menuSkyTheme + 1) % 4);
                cycle("WORLD SKY", () -> new String[]{"NORMAL", "MIDNIGHT", "AURORA", "SUNSET", "CANDY", "RUBY", "PURPLE", "RAINBOW", "CUSTOM"}[CeroConfig.worldSky],
                        () -> CeroConfig.worldSky = (CeroConfig.worldSky + 1) % 9);
                stepper("Custom sky red", () -> "" + CeroConfig.skyRed, d -> CeroConfig.skyRed = clamp(CeroConfig.skyRed + d * 15, 0, 255));
                stepper("Custom sky green", () -> "" + CeroConfig.skyGreen, d -> CeroConfig.skyGreen = clamp(CeroConfig.skyGreen + d * 15, 0, 255));
                stepper("Custom sky blue", () -> "" + CeroConfig.skyBlue, d -> CeroConfig.skyBlue = clamp(CeroConfig.skyBlue + d * 15, 0, 255));
                toggle("Menu particles", () -> CeroConfig.menuDecorations, v -> CeroConfig.menuDecorations = v);
                toggle("Animations", () -> CeroConfig.animations, v -> CeroConfig.animations = v);
                toggle("RUBY player badges", () -> CeroConfig.badges, v -> CeroConfig.badges = v);
                toggle("Compact HUD", () -> CeroConfig.compactHud, v -> CeroConfig.compactHud = v);
                cycle("Aspect ratio", () -> new String[]{"OFF", "16:9", "16:10", "4:3", "21:9"}[CeroConfig.aspectRatioMode], () -> {
                    CeroConfig.aspectRatioMode = (CeroConfig.aspectRatioMode + 1) % 5;
                    applyAspectRatioPreset();
                });
            }
            case 2 -> {
                cycle("APPLY MAX FPS PRESET", () -> ">", CeroScreen::maxFps);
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
                toggle("Voice status", () -> CeroConfig.showVoiceIndicator, v -> CeroConfig.showVoiceIndicator = v);
                toggle("Fullbright", () -> CeroConfig.fullBright, v -> CeroConfig.fullBright = v);
            }
            case 3 -> {
                toggle("Custom viewmodel", () -> CeroConfig.viewModelEnabled, v -> CeroConfig.viewModelEnabled = v);
                stepper("Horizontal", () -> two(CeroConfig.viewModelX), d -> CeroConfig.viewModelX = nudge(CeroConfig.viewModelX, d * .05F, -1.5F, 1.5F));
                stepper("Vertical", () -> two(CeroConfig.viewModelY), d -> CeroConfig.viewModelY = nudge(CeroConfig.viewModelY, d * .05F, -1.5F, 1.5F));
                stepper("Depth", () -> two(CeroConfig.viewModelZ), d -> CeroConfig.viewModelZ = nudge(CeroConfig.viewModelZ, d * .05F, -1.5F, 1.5F));
                stepper("Size", () -> two(CeroConfig.viewModelScale), d -> CeroConfig.viewModelScale = nudge(CeroConfig.viewModelScale, d * .05F, .5F, 1.5F));
                stepper("Swing speed (slow/fast)", () -> two(CeroConfig.viewModelAnimationSpeed), d -> CeroConfig.viewModelAnimationSpeed = nudge(CeroConfig.viewModelAnimationSpeed, d * .25F, .25F, 3F));
            }
            case 4 -> {
                Runnable controls = () -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.setScreen(new OptionsScreen(this, mc.options));
                };
                cycle("Freelook (hold)", () -> CeroClient.freelookKey.getBoundKeyLocalizedText().getString(), controls);
                cycle("Zoom (hold, scroll)", () -> CeroClient.zoomKey.getBoundKeyLocalizedText().getString(), controls);
                cycle("Open this menu", () -> CeroClient.openMenuKey.getBoundKeyLocalizedText().getString(), controls);
            }
            case 5 -> {
                toggle("Custom crosshair", () -> CeroConfig.customCrosshair, v -> CeroConfig.customCrosshair = v);
                toggle("Red on player", () -> CeroConfig.crosshairTargetColor, v -> CeroConfig.crosshairTargetColor = v);
                cycle("Style", () -> new String[]{"PLUS", "DOT", "OPEN PLUS"}[CeroConfig.crosshairStyle],
                        () -> CeroConfig.crosshairStyle = (CeroConfig.crosshairStyle + 1) % 3);
                cycle("Color", () -> new String[]{"RUBY", "WHITE", "GREEN", "CYAN", "GOLD"}[CeroConfig.crosshairColor],
                        () -> CeroConfig.crosshairColor = (CeroConfig.crosshairColor + 1) % 5);
                stepper("Size", () -> "" + CeroConfig.crosshairSize, d -> CeroConfig.crosshairSize = clamp(CeroConfig.crosshairSize + d, 2, 14));
                stepper("Thickness", () -> "" + CeroConfig.crosshairThickness, d -> CeroConfig.crosshairThickness = clamp(CeroConfig.crosshairThickness + d, 1, 5));
                stepper("Gap", () -> "" + CeroConfig.crosshairGap, d -> CeroConfig.crosshairGap = clamp(CeroConfig.crosshairGap + d, 0, 8));
            }
            case 6 -> {
                toggle("Emote animations", () -> CeroConfig.emotesEnabled, v -> CeroConfig.emotesEnabled = v);
                cycle("Play next emote", CeroEmotes::currentLabel, CeroEmotes::playNext);
                cycle("Emote key", () -> CeroClient.emoteKey.getBoundKeyLocalizedText().getString(), () -> MinecraftClient.getInstance().setScreen(new OptionsScreen(this, MinecraftClient.getInstance().options)));
            }
            default -> {
                toggle("No particles", () -> CeroConfig.noParticles, v -> CeroConfig.noParticles = v);
                toggle("No fog", () -> CeroConfig.noFog, v -> CeroConfig.noFog = v);
                toggle("No lava overlay", () -> CeroConfig.noLavaOverlay, v -> CeroConfig.noLavaOverlay = v);
                toggle("No water overlay", () -> CeroConfig.noWaterOverlay, v -> CeroConfig.noWaterOverlay = v);
                toggle("No cave ambience", () -> CeroConfig.removeCaveAmbience, v -> CeroConfig.removeCaveAmbience = v);
                toggle("Inventory HUD", () -> CeroConfig.showInventoryHud, v -> CeroConfig.showInventoryHud = v);
                toggle("Potion HUD", () -> CeroConfig.showPotionHud, v -> CeroConfig.showPotionHud = v);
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

    private static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        c.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
        c.fill(x, y + 2, x + 1, y + h - 2, color);
        c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    private void centered(DrawContext c, String text, int x, int y, int w, int color) {
        String cut = textRenderer.getWidth(text) > w - 4 ? textRenderer.trimToWidth(text, w - 10) + ".." : text;
        c.drawTextWithShadow(textRenderer, cut, x + (w - textRenderer.getWidth(cut)) / 2, y, color);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), w = panelW(), h = panelH(), a = accent();
        c.fill(0, 0, width, height, 0x90000000);
        round(c, x, y, w, h, 0xF2111217);
        CeroLogo.draw(c, x + 9, y + 8, 1);
        c.drawTextWithShadow(textRenderer, "RUBY", x + 31, y + 12, 0xFFFFFFFF);
        c.fill(x + 84, y + 6, x + 85, y + h - 6, 0xFF25262E);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 28 + i * tabH();
            boolean on = i == tab && query.isEmpty();
            if (on) round(c, x + 6, ty + 1, 72, tabH() - 2, a);
            c.drawTextWithShadow(textRenderer, TABS[i], x + 14, ty + (tabH() - 8) / 2, on ? 0xFFFFFFFF : 0xFF9A9CA8);
        }
        round(c, listX(), y + 8, listW() - 24, 18, 0xFF1C1D24);
        c.drawTextWithShadow(textRenderer, query.isEmpty() ? "Search mods..." : query + "_", listX() + 7, y + 13,
                query.isEmpty() ? 0xFF6E707C : 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "x", x + w - 17, y + 13, 0xFFFFFFFF);

        int lx = listX(), ly = listY(), cw = cardW();
        c.enableScissor(lx, ly, lx + listW(), ly + listH());
        for (int i = 0; i < rows.size(); i++) {
            Entry e = rows.get(i);
            int cx = lx + i % cols() * (cw + GAP), cy = ly + i / cols() * ROW - scroll;
            boolean hover = mouseX >= cx && mouseX < cx + cw && mouseY >= cy && mouseY < cy + CARD
                    && mouseY >= ly && mouseY < ly + listH();
            String value = e.value().get();
            boolean on = value.equals("ON");
            round(c, cx, cy, cw, CARD, hover ? 0xFF2A2B35 : 0xFF1C1D24);
            round(c, cx, cy + 27, cw, CARD - 27, on ? a : 0xFF282933);
            centered(c, e.title(), cx, cy + 10, cw, 0xFFF1F1F5);
            String label = e.step() ? "-  " + value + "  +" : on ? "ENABLED" : value.equals("OFF") ? "DISABLED" : value.equals(">") ? "OPEN" : value;
            centered(c, label, cx, cy + 33, cw, value.equals("OFF") ? 0xFF8A8C98 : 0xFFFFFFFF);
        }
        c.disableScissor();
        if (maxScroll() > 0) {
            int bar = Math.max(12, listH() * listH() / contentH());
            int by = ly + (listH() - bar) * scroll / maxScroll();
            c.fill(lx + listW() - 3, by, lx + listW() - 1, by + bar, a);
        }
        super.render(c, mouseX, mouseY, delta);
    }

    private static boolean supportsDesktopWindowResizing() {
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        String runtime = System.getProperty("java.runtime.name", "").toLowerCase(java.util.Locale.ROOT);
        String vm = System.getProperty("java.vm.name", "").toLowerCase(java.util.Locale.ROOT);

        // GLFW window resizing is desktop-only. Amethyst/iOS and Android use
        // their own surface management and may not implement these GLFW calls.
        if (os.contains("ios") || os.contains("iphone") || runtime.contains("android")
                || vm.contains("dalvik") || vm.contains("art")) return false;
        if (!(os.contains("windows") || os.contains("mac") || os.contains("linux"))) return false;

        // Some mobile launchers report iOS as "Mac OS X" and ship a reduced
        // GLFW shim. Check the actual runtime API before invoking desktop-only
        // window management methods, otherwise the client crashes with
        // NoSuchMethodError during its first tick.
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

        // Set the constraint first, then resize using the current logical window
        // width. Keep the user's width and calculate the matching height.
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
        if (mx >= x + w - 24 && mx < x + w && my >= y && my < y + 24) { close(); return true; }
        if (mx >= x && mx < x + 84 && my >= y + 28 && my < y + 28 + TABS.length * tabH()) {
            tab = (int) ((my - y - 28) / tabH());
            query = "";
            scroll = 0;
            CeroUiFeedback.playClick();
            build();
            return true;
        }
        if (mx >= listX() && mx < listX() + listW() && my >= listY() && my < listY() + listH()) {
            int column = (int) ((mx - listX()) / (cardW() + GAP));
            int line = (int) ((my - listY() + scroll) / ROW);
            int i = line * cols() + column;
            boolean inside = (mx - listX()) % (cardW() + GAP) < cardW() && (my - listY() + scroll) % ROW < CARD;
            if (inside && column < cols() && i < rows.size()) {
                Entry e = rows.get(i);
                int direction = 1;
                if (e.step()) direction = (mx - listX()) % (cardW() + GAP) < cardW() / 2.0 ? -1 : 1;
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
