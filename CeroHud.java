package gg.cero.client;


import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.lwjgl.glfw.GLFW;

public final class CeroHud {
    private static Text retro(Text text) {
        return text;
    }

    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static final Deque<Long> FRAME_TIMES = new ArrayDeque<>();
    private static long frameTimeTotal;
    private static long lastFrameNanos;
    private static double lastFrameMillis;
    private static long lastPingCheck;
    private static int cachedPing = -1;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFAAAAAA;
    private static final int PANEL = 0xB8101010;
    private static final int EDGE = 0xFF333333;

    private static final boolean VOICE_INSTALLED =
            net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("voicechat");

    private CeroHud() {}

    public static void registerClick() {
        long now = System.currentTimeMillis();
        CLICKS.addLast(now);
        trim(now);
    }

    private static void trim(long now) {
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) {
            CLICKS.removeFirst();
        }
    }

    private static int cps() {
        long now = System.currentTimeMillis();
        trim(now);
        return CLICKS.size();
    }

    private static void sampleFrameTime() {
        long now = System.nanoTime();
        if (lastFrameNanos != 0L) {
            long elapsed = now - lastFrameNanos;
            if (elapsed > 0L && elapsed < 1_000_000_000L) {
                lastFrameMillis = elapsed / 1_000_000.0;
                FRAME_TIMES.addLast(elapsed);
                frameTimeTotal += elapsed;
                while (FRAME_TIMES.size() > 120) frameTimeTotal -= FRAME_TIMES.removeFirst();
            }
        }
        lastFrameNanos = now;
    }

    private static int averageFps() {
        if (FRAME_TIMES.isEmpty()) return 0;
        long average = frameTimeTotal / FRAME_TIMES.size();
        return average <= 0L ? 0 : (int) Math.round(1_000_000_000.0 / average);
    }

    public static boolean shouldReplaceVanillaCrosshair() {
        MinecraftClient client = MinecraftClient.getInstance();
        return CeroConfig.customCrosshair && client.player != null && !client.options.hudHidden;
    }

    public static void renderCustomCrosshair(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!shouldReplaceVanillaCrosshair()) return;
        int centerX = client.getWindow().getScaledWidth() / 2;
        int centerY = client.getWindow().getScaledHeight() / 2;
        boolean targetingPlayer = client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity;
        int color = targetingPlayer && CeroConfig.crosshairTargetColor
                ? 0xFFFF3038 : crosshairColor(CeroConfig.crosshairColor);
        int size = CeroConfig.crosshairSize;
        int thickness = CeroConfig.crosshairThickness;
        int gap = CeroConfig.crosshairGap;
        switch (CeroConfig.crosshairStyle) {
            case 1 -> crosshairRect(context, centerX, centerY, -thickness / 2, -thickness / 2, thickness, thickness, color);
            case 2 -> {
                crosshairRect(context, centerX, centerY, -size, -thickness / 2, size - gap, thickness, color);
                crosshairRect(context, centerX, centerY, gap + 1, -thickness / 2, size - gap, thickness, color);
                crosshairRect(context, centerX, centerY, -thickness / 2, -size, thickness, size - gap, color);
                crosshairRect(context, centerX, centerY, -thickness / 2, gap + 1, thickness, size - gap, color);
            }
            default -> {
                crosshairRect(context, centerX, centerY, -size - gap, -thickness / 2, size, thickness, color);
                crosshairRect(context, centerX, centerY, gap + 1, -thickness / 2, size, thickness, color);
                crosshairRect(context, centerX, centerY, -thickness / 2, -size - gap, thickness, size, color);
                crosshairRect(context, centerX, centerY, -thickness / 2, gap + 1, thickness, size, color);
            }
        }
    }

    private static int crosshairColor(int preset) {
        return switch (preset) {
            case 1 -> 0xFFFFFFFF;
            case 2 -> 0xFF55FF55;
            case 3 -> 0xFF55DDFF;
            case 4 -> 0xFFFFD34E;
            default -> 0xFFFF5365;
        };
    }

    private static void crosshairRect(DrawContext context, int cx, int cy, int ox, int oy, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        context.fill(cx + ox - 1, cy + oy - 1, cx + ox + w + 1, cy + oy + h + 1, 0xD9000000);
        context.fill(cx + ox, cy + oy, cx + ox + w, cy + oy + h, color);
    }

    public static int accent() {
        return CeroConfig.accentColor();
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        int screenW = context.getScaledWindowWidth();
        int screenH = context.getScaledWindowHeight();

        if (CeroConfig.screenVignette) renderVignette(context, screenW, screenH);
        CeroSlashVisuals.render(context, client);
        renderCustomCrosshair(context);

        if (CeroClient.zoomMultiplier > 1.01F) {
            int value = Math.max(1, Math.min(8, Math.round(CeroClient.zoomMultiplier)));
            String zoomLabel = value + "x";
            int centerX = screenW / 2;
            int centerY = screenH / 2;
            int labelWidth = client.textRenderer.getWidth(zoomLabel) + 12;
            panel(context, centerX - labelWidth / 2, centerY + 13, labelWidth, 16);
            context.drawCenteredTextWithShadow(client.textRenderer, retro(Text.literal(zoomLabel)), centerX, centerY + 17, accent());
        }

        boolean hasWidgets = CeroConfig.showFps || CeroConfig.showFrameTime || CeroConfig.showAverageFps
                || CeroConfig.showCps || CeroConfig.showPing || CeroConfig.showCoordinates
                || CeroConfig.showKeystrokes || CeroConfig.showArmor || CeroConfig.showVoiceIndicator
                || CeroConfig.showInventoryHud || CeroConfig.showPotionHud;
        if (!hasWidgets) {
            renderWatermark(context, screenW, screenH, client);
            renderArrayList(context, screenW, client);
            renderTargetHud(context, client, screenW, screenH);
            return;
        }

        if (CeroConfig.showFrameTime || CeroConfig.showAverageFps || CeroConfig.fpsGraph) sampleFrameTime();

        int x = CeroConfig.hudStatsX < 0 ? 8 : CeroConfig.hudStatsX;
        int y = CeroConfig.hudStatsY < 0 ? 8 : CeroConfig.hudStatsY;
        int width = CeroConfig.compactHud ? 104 : 132;
        int line = 12;
        int rows = (CeroConfig.showFps ? 1 : 0)
                + (CeroConfig.showFrameTime ? 1 : 0)
                + (CeroConfig.showAverageFps ? 1 : 0)
                + (CeroConfig.showCps ? 1 : 0)
                + (CeroConfig.showPing ? 1 : 0);
        boolean graph = CeroConfig.fpsGraph && rows > 0;
        int graphH = graph ? 26 : 0;
        if (rows > 0) {
            panel(context, x, y, width, 19 + rows * line + graphH + (graph ? 4 : 0));
            context.drawTextWithShadow(client.textRenderer, retro(Text.literal("RUBY")), x + 8, y + 6, WHITE);
            context.drawTextWithShadow(client.textRenderer, "4.2", x + width - 24, y + 6, 0xFF8C7A7B);
            context.fill(x + 8, y + 17, x + width - 8, y + 18, 0x33FFFFFF);
            context.fill(x + 8, y + 17, x + 8 + (width - 16) / 3, y + 18, accent());
            int rowY = y + 23;
            if (CeroConfig.showFps) {
                line(context, "FPS", Integer.toString(client.getCurrentFps()), x, rowY);
                rowY += line;
            }
            if (CeroConfig.showFrameTime) {
                line(context, "FRAME", ((int)(lastFrameMillis * 10.0) / 10.0) + " ms", x, rowY);
                rowY += line;
            }
            if (CeroConfig.showAverageFps) {
                line(context, "AVG FPS", Integer.toString(averageFps()), x, rowY);
                rowY += line;
            }
            if (CeroConfig.showCps) {
                line(context, "CPS", Integer.toString(cps()), x, rowY);
                rowY += line;
            }
            if (CeroConfig.showPing) {
                int ping = getPingCached(client);
                line(context, "PING", ping < 0 ? "--" : ping + " ms", x, rowY);
                rowY += line;
            }
            if (graph) renderFpsGraph(context, x + 8, rowY + 2, width - 16, 24);
        }

        if (CeroConfig.showCoordinates) {
            String coords = "XYZ  " + client.player.getBlockX() + "  " + client.player.getBlockY() + "  " + client.player.getBlockZ();
            int w = client.textRenderer.getWidth(coords) + 14;
            int px = CeroConfig.hudCoordsX < 0 ? 8 : CeroConfig.hudCoordsX;
            int py = CeroConfig.hudCoordsY < 0 ? client.getWindow().getScaledHeight() - 25 : CeroConfig.hudCoordsY;
            panel(context, px, py, w, 17);
            context.drawTextWithShadow(client.textRenderer, retro(Text.literal(coords)), px + 7, py + 5, WHITE);
        }

        if (CeroConfig.showKeystrokes) renderKeys(context, client);
        if (CeroConfig.showArmor) renderArmor(context, client);
        if (CeroConfig.showVoiceIndicator) renderVoiceIndicator(context, client);
        if (CeroConfig.showInventoryHud) renderInventoryHud(context, client);
        if (CeroConfig.showPotionHud) renderPotionHud(context, client);
        renderWatermark(context, screenW, screenH, client);
        renderArrayList(context, screenW, client);
        renderTargetHud(context, client, screenW, screenH);
    }

    private static void renderVignette(DrawContext c, int w, int h) {
        int accentRgb = accent() & 0xFFFFFF;
        int edgeTop = 0x99100405 | 0; // dark edge tint
        int clear = 0x00000000;
        c.fillGradient(0, 0, w, 70, 0xB0100707, clear);
        c.fillGradient(0, h - 70, w, h, clear, 0xB0100707);
        c.fillGradient(0, 0, 70, h, 0xA0100707, clear);
        c.fillGradient(w - 70, 0, w, h, clear, 0xA0100707);
        // Thin accent rim when HUD glow is on.
        if (CeroConfig.hudGlow) {
            int rim = (40 << 24) | accentRgb;
            c.fillGradient(0, 0, w, 3, rim, clear);
            c.fillGradient(0, h - 3, w, h, clear, rim);
        }
    }

    private static void renderWatermark(DrawContext c, int w, int h, MinecraftClient mc) {
        if (!CeroConfig.hudWatermark) return;
        String brand = "RUBY";
        String ver = "6.0.0";
        int bw = mc.textRenderer.getWidth(brand);
        int vw = mc.textRenderer.getWidth(ver);
        int x = 8, y = h - 16;
        int pulse = CeroConfig.uiAnimations ? (int) (30 * Math.sin(CeroVisuals.animSeconds() * 2.2F)) : 0;
        c.fill(x, y, x + 3, y + 10, accent());
        c.drawTextWithShadow(mc.textRenderer, brand, x + 7, y + 1, WHITE);
        c.drawTextWithShadow(mc.textRenderer, ver, x + 7 + bw + 4, y + 1, 0xFF8C7A7B);
        if (CeroConfig.hudGlow) {
            int glow = (Math.max(0, 46 + pulse) << 24) | (accent() & 0xFFFFFF);
            c.fill(x + 7 + bw + 4 + vw + 5, y + 4, x + 7 + bw + 4 + vw + 5 + 18, y + 5, glow);
        }
    }

    private static void renderArrayList(DrawContext c, int w, MinecraftClient mc) {
        if (!CeroConfig.hudArrayList) return;
        List<String> items = activeModules();
        if (items.isEmpty()) return;
        int limit = Math.min(items.size(), 12);
        int y = 10;
        int maxW = 0;
        for (int i = 0; i < limit; i++) {
            maxW = Math.max(maxW, mc.textRenderer.getWidth(items.get(i)));
        }
        for (int i = 0; i < limit; i++) {
            String name = items.get(i);
            int tw = mc.textRenderer.getWidth(name);
            int slide = 0;
            int alpha = 255;
            if (CeroConfig.uiAnimations) {
                slide = (int) (Math.sin(CeroVisuals.animSeconds() * 1.4F + i * 0.7F) * 3.0F);
                alpha = 215 + (int) (30 * Math.sin(CeroVisuals.animSeconds() * 2.0F + i));
                alpha = MathHelper.clamp(alpha, 0, 255);
            }
            int right = w - 8 + slide;
            int left = right - tw - 12;
            int rowY = y + i * 12;
            int bg = (120 << 24) | 0x100707;
            c.fill(left, rowY, right, rowY + 11, bg);
            c.fill(right - 2, rowY, right, rowY + 11, accent());
            c.drawTextWithShadow(mc.textRenderer, name, left + 5, rowY + 2, (alpha << 24) | 0xFFFFFF);
        }
    }

    private static List<String> activeModules() {
        List<String> list = new ArrayList<>();
        if (CeroConfig.legitMode) list.add("Legit Mode");
        if (CeroConfig.worldSky != 0) {
            String[] names = {"NORMAL", "MIDNIGHT", "AURORA", "SUNSET", "CANDY", "RUBY", "PURPLE", "RAINBOW", "CUSTOM"};
            list.add("Sky " + names[Math.max(0, Math.min(names.length - 1, CeroConfig.worldSky))]);
        }
        if (CeroConfig.aurora) list.add("Aurora");
        if (CeroConfig.shootingStars) list.add("Meteors");
        if (CeroConfig.weatherOverride != 0) {
            String[] names = {"OFF", "CLEAR", "RAIN", "SNOW", "THUNDER", "PETALS", "ASH", "EMBERS", "STARFALL", "NEON"};
            list.add("Weather " + names[Math.max(0, Math.min(names.length - 1, CeroConfig.weatherOverride))]);
        }
        if (CeroConfig.knifeVisuals) list.add("Blade " + CeroSlashVisuals.styleName());
        if (CeroConfig.slashTrails) list.add("Slash Trails");
        if (CeroConfig.hitEffects) list.add("Hit FX");
        if (CeroConfig.killEffect > 0) list.add("Kill FX");
        if (CeroConfig.screenVignette) list.add("Vignette");
        if (CeroConfig.emotesEnabled) list.add("Emotes");
        if (CeroConfig.fullBright) list.add("Fullbright");
        if (CeroConfig.customCrosshair) list.add("Crosshair");
        if (CeroConfig.targetHud) list.add("Target HUD");
        if (CeroConfig.fpsGraph) list.add("FPS Graph");
        return list;
    }

    private static void renderFpsGraph(DrawContext c, int x, int y, int w, int h) {
        int accentRgb = accent() & 0xFFFFFF;
        c.fill(x, y, x + w, y + h, 0x55100707);
        c.fill(x, y + h - 1, x + w, y + h, 0x33FFFFFF);
        if (FRAME_TIMES.isEmpty()) return;
        int n = FRAME_TIMES.size();
        long capNanos = 50_000_000L; // full height = 20 fps
        int barW = Math.max(1, w / 120);
        int i = 0;
        for (Long frame : FRAME_TIMES) {
            int barX = x + Math.round(i * (w / 120F));
            float ratio = MathHelper.clamp(frame / (float) capNanos, 0.05F, 1.0F);
            int barH = Math.max(1, Math.round(ratio * h));
            int color = ratio > 0.6F ? 0xFFFF5555 : ratio > 0.3F ? 0xFFFFD45C : accentRgb;
            c.fill(barX, y + h - barH, barX + barW, y + h, 0xC0000000 | color);
            i++;
            if (i >= n) break;
        }
    }

    private static void renderTargetHud(DrawContext c, MinecraftClient mc, int w, int h) {
        if (!CeroConfig.targetHud) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity living)) return;
        String name = living.getName().getString();
        float maxHealth = Math.max(1.0F, living.getMaxHealth());
        float health = MathHelper.clamp(living.getHealth(), 0.0F, maxHealth);
        int barW = 96;
        int pw = Math.max(barW + 16, mc.textRenderer.getWidth(name) + 16);
        int px = Math.min(w - pw - 8, w / 2 + 36);
        int py = h / 2 - 8;
        panel(c, px, py, pw, 34);
        c.drawTextWithShadow(mc.textRenderer, name, px + 8, py + 6, WHITE);
        String hp = (int) Math.ceil(health) + "/" + (int) maxHealth;
        c.drawTextWithShadow(mc.textRenderer, hp, px + pw - 8 - mc.textRenderer.getWidth(hp), py + 6, 0xFFFF8A9A);
        c.fill(px + 8, py + 20, px + 8 + barW, py + 26, 0xAA2A0C0E);
        int fill = Math.round(barW * (health / maxHealth));
        c.fill(px + 8, py + 20, px + 8 + fill, py + 26, accent());
        c.fill(px + 8, py + 20, px + 8 + fill, py + 22, 0x66FFFFFF);
    }

    public static int[] bounds(MinecraftClient mc, int widget) {
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        return switch (widget) {
            case 0 -> new int[]{CeroConfig.hudStatsX < 0 ? 8 : CeroConfig.hudStatsX, CeroConfig.hudStatsY < 0 ? 8 : CeroConfig.hudStatsY, CeroConfig.compactHud ? 104 : 132, CeroConfig.fpsGraph ? 116 : 85};
            case 1 -> new int[]{CeroConfig.hudCoordsX < 0 ? 8 : CeroConfig.hudCoordsX, CeroConfig.hudCoordsY < 0 ? sh - 25 : CeroConfig.hudCoordsY, 150, 17};
            case 2 -> new int[]{CeroConfig.hudKeysX < 0 ? sw - 86 : CeroConfig.hudKeysX, CeroConfig.hudKeysY < 0 ? sh - 88 : CeroConfig.hudKeysY, 78, 82};
            case 3 -> new int[]{CeroConfig.hudArmorX < 0 ? sw - 120 : CeroConfig.hudArmorX, CeroConfig.hudArmorY < 0 ? sh - 64 : CeroConfig.hudArmorY, 112, 30};
            case 4 -> new int[]{CeroConfig.hudInventoryX < 0 ? (sw - (9 * 20 + 8 * 3)) / 2 : CeroConfig.hudInventoryX, CeroConfig.hudInventoryY < 0 ? sh - 48 : CeroConfig.hudInventoryY, 9 * 20 + 8 * 3, 20};
            case 5 -> new int[]{CeroConfig.hudPotionX < 0 ? 8 : CeroConfig.hudPotionX, CeroConfig.hudPotionY < 0 ? 54 : CeroConfig.hudPotionY, 160, 5 * 21};
            default -> new int[]{CeroConfig.hudVoiceX < 0 ? 8 : CeroConfig.hudVoiceX, CeroConfig.hudVoiceY < 0 ? sh - 48 : CeroConfig.hudVoiceY, 180, 19};
        };
    }

    public static void moveWidget(int widget, int x, int y) {
        switch (widget) {
            case 0 -> { CeroConfig.hudStatsX = x; CeroConfig.hudStatsY = y; }
            case 1 -> { CeroConfig.hudCoordsX = x; CeroConfig.hudCoordsY = y; }
            case 2 -> { CeroConfig.hudKeysX = x; CeroConfig.hudKeysY = y; }
            case 3 -> { CeroConfig.hudArmorX = x; CeroConfig.hudArmorY = y; }
            case 4 -> { CeroConfig.hudInventoryX = x; CeroConfig.hudInventoryY = y; }
            case 5 -> { CeroConfig.hudPotionX = x; CeroConfig.hudPotionY = y; }
            case 6 -> { CeroConfig.hudVoiceX = x; CeroConfig.hudVoiceY = y; }
        }
    }

    private static void panel(DrawContext c, int x, int y, int w, int h) {
        int a = accent();
        int accentRgb = a & 0xFFFFFF;
        switch (CeroConfig.uiStyle) {
            case 2 -> { // MINIMAL
                c.fill(x, y, x + w, y + h, 0xA8100A0B);
                c.fill(x, y, x + 1, y + h, a);
            }
            case 1 -> { // NEON
                c.fill(x, y, x + w, y + h, 0xD0100808);
                c.fill(x, y, x + w, y + 1, a);
                c.fill(x, y + h - 1, x + w, y + h, a);
                if (CeroConfig.hudGlow) {
                    c.fill(x, y - 1, x + w, y, (42 << 24) | accentRgb);
                    c.fill(x, y + h, x + w, y + h + 1, (42 << 24) | accentRgb);
                }
            }
            case 0 -> { // GLASS
                c.fillGradient(x, y, x + w, y + h, 0xD0221213, 0xC2120909);
                c.fill(x, y, x + w, y + 1, 0x38FFFFFF);
                c.fill(x, y, x + 2, y + h, a);
            }
            default -> { // RUBY
                c.fillGradient(x, y, x + w, y + h, 0xE016090A, 0xC8100707);
                c.fill(x, y, x + w, y + 1, 0x40FFFFFF);
                if (CeroConfig.hudGlow) {
                    c.fill(x, y, x + w, y + 1, a);
                    c.fill(x, y + h - 1, x + w, y + h, (70 << 24) | accentRgb);
                }
                c.fill(x, y, x + 2, y + h, a);
            }
        }
    }

    private static void line(DrawContext c, String label, String value, int x, int y) {
        MinecraftClient mc = MinecraftClient.getInstance();
        c.drawTextWithShadow(mc.textRenderer, retro(Text.literal(label)), x + 8, y, MUTED);
        int valueWidth = mc.textRenderer.getWidth(value);
        int rightEdge = CeroConfig.compactHud ? 96 : 124;
        c.drawTextWithShadow(mc.textRenderer, retro(Text.literal(value)), x + rightEdge - valueWidth, y, WHITE);
    }

    private static int getPingCached(MinecraftClient client) {
        long now = System.currentTimeMillis();
        if (now - lastPingCheck >= 500L) {
            lastPingCheck = now;
            if (client.player == null || client.getNetworkHandler() == null) {
                cachedPing = -1;
            } else {
                PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                cachedPing = entry == null ? -1 : entry.getLatency();
            }
        }
        return cachedPing;
    }

    private static void renderInventoryHud(DrawContext c, MinecraftClient mc) {
        boolean any = false;
        for (int i = 0; i < 9; i++) any |= !mc.player.getInventory().getStack(i).isEmpty();
        if (!any) return;
        int slot = 20, gap = 3, total = 9 * slot + 8 * gap;
        int x = CeroConfig.hudInventoryX < 0 ? (mc.getWindow().getScaledWidth() - total) / 2 : CeroConfig.hudInventoryX;
        int y = CeroConfig.hudInventoryY < 0 ? mc.getWindow().getScaledHeight() - 48 : CeroConfig.hudInventoryY;
        for (int i = 0; i < 9; i++) {
            int sx = x + i * (slot + gap);
            c.fill(sx, y, sx + slot, y + slot, 0xB8101018);
            c.fill(sx, y, sx + slot, y + 1, i == mc.player.getInventory().getSelectedSlot() ? 0xFFFF5365 : EDGE);
            var stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) c.drawItem(stack, sx + 2, y + 2);
        }
    }

    private static void renderPotionHud(DrawContext c, MinecraftClient mc) {
        int x = CeroConfig.hudPotionX < 0 ? 8 : CeroConfig.hudPotionX;
        int y = CeroConfig.hudPotionY < 0 ? 54 : CeroConfig.hudPotionY;
        int shown = 0;
        for (var effect : mc.player.getStatusEffects()) {
            if (shown >= 5) break;
            String name = effect.getEffectType().value().getName().getString();
            int ticks = effect.getDuration();
            String duration = (ticks == net.minecraft.entity.effect.StatusEffectInstance.INFINITE || ticks > 1_728_000) ? "∞"
                    : String.format(java.util.Locale.ROOT, "%d:%02d", Math.max(0, ticks) / 1200, (Math.max(0, ticks) / 20) % 60);
            String label = name + "  " + duration;
            int w = mc.textRenderer.getWidth(label) + 14;
            panel(c, x, y + shown * 21, w, 18);
            c.drawTextWithShadow(mc.textRenderer, retro(Text.literal(label)), x + 7, y + shown * 21 + 5, WHITE);
            shown++;
        }
    }

    private static void renderVoiceIndicator(DrawContext c, MinecraftClient mc) {
        boolean installed = VOICE_INSTALLED;
        String label = installed ? "VOICE CHAT  •  MOD FOUND" : "VOICE CHAT  •  NOT INSTALLED";
        int color = installed ? 0xFF70D9A1 : 0xFFFFB65F;
        int w = mc.textRenderer.getWidth(label) + 14;
        int x = CeroConfig.hudVoiceX < 0 ? 8 : CeroConfig.hudVoiceX;
        int y = CeroConfig.hudVoiceY < 0 ? mc.getWindow().getScaledHeight() - 48 : CeroConfig.hudVoiceY;
        panel(c, x, y, w, 19);
        c.fill(x + 7, y + 7, x + 12, y + 12, color);
        c.drawTextWithShadow(mc.textRenderer, retro(Text.literal(label)), x + 17, y + 6, WHITE);
    }

    private static void renderKeys(DrawContext c, MinecraftClient mc) {
        int x = CeroConfig.hudKeysX < 0 ? mc.getWindow().getScaledWidth() - 86 : CeroConfig.hudKeysX;
        int y = CeroConfig.hudKeysY < 0 ? mc.getWindow().getScaledHeight() - 88 : CeroConfig.hudKeysY;
        key(c, mc, "W", mc.options.forwardKey.isPressed(), x + 28, y, 20, 19);
        key(c, mc, "A", mc.options.leftKey.isPressed(), x + 4, y + 21, 20, 19);
        key(c, mc, "S", mc.options.backKey.isPressed(), x + 28, y + 21, 20, 19);
        key(c, mc, "D", mc.options.rightKey.isPressed(), x + 52, y + 21, 20, 19);
        if (CeroConfig.showKeySpace) {
            key(c, mc, "SPACE", mc.options.jumpKey.isPressed(), x + 4, y + 42, 68, 16);
        }
        if (CeroConfig.showKeyMouseButtons) {
            long window = mc.getWindow().getHandle();
            boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
            boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
            key(c, mc, "LMB", left, x + 4, y + 61, 32, 16);
            key(c, mc, "RMB", right, x + 40, y + 61, 32, 16);
        }
    }

    private static final java.util.Map<String, float[]> KEY_GLOW = new java.util.HashMap<>();

    private static void key(DrawContext c, MinecraftClient mc, String name, boolean down, int x, int y, int w, int h) {
        int style = CeroConfig.keyStyle;
        long now = System.nanoTime();
        // [0] = how lit the key is, [1] = last frame time: presses light instantly and fade out.
        float[] glow = KEY_GLOW.computeIfAbsent(name, k -> new float[2]);
        float dt = Math.min(0.1F, (float) ((now / 1.0e9) % 1000.0 - glow[1]));
        glow[1] = (float) ((now / 1.0e9) % 1000.0);
        glow[0] = down ? 1F : Math.max(0F, glow[0] - Math.max(0F, dt) * 5F);
        float g = glow[0];
        double time = System.currentTimeMillis() / 1000.0;
        int accent = switch (style) {
            case 3 -> CeroVisuals.hsv((float) ((time * 0.2 + x * 0.006) % 1.0), 0.8F, 1.0F) | 0xFF000000;
            case 4 -> 0xFF2FB457;
            case 5 -> 0xFF9BE8FF;
            default -> CeroConfig.accentColor();
        };
        int base = style == 2 ? 0x70101014 : style == 4 ? 0xD97A0C1C : 0xD9161011;
        int fill = ((int) ((base >>> 24) + (255 - (base >>> 24)) * g) << 24) | CeroVisuals.mix(base & 0xFFFFFF, accent & 0xFFFFFF, g);
        int sink = down ? 1 : 0;
        int yy = y + sink;
        if (style == 0) c.fill(x, yy, x + w, yy + h, fill);
        else CeroTheme.round(c, x, yy, w, h, fill);
        if (style == 2 || style == 3) {
            c.fill(x + 2, yy, x + w - 2, yy + 1, accent);
            c.fill(x + 2, yy + h - 1, x + w - 2, yy + h, accent);
            c.fill(x, yy + 2, x + 1, yy + h - 2, accent);
            c.fill(x + w - 1, yy + 2, x + w, yy + h - 2, accent);
        }
        if (style == 4) for (int i = 3; i < w - 3; i += 6) c.fill(x + i, yy + 1, x + i + 3, yy + 3, 0xFFF5F5F5);
        if (style == 5) {
            CeroTheme.round(c, x, yy - 1, w, 4, 0xFFF5FBFF);
            int fall = (int) ((time * 9 + x) % (h - 4));
            c.fill(x + 3, yy + 3 + fall, x + 4, yy + 4 + fall, 0xC0FFFFFF);
        }
        if (g > 0.05F && !down) {
            int grow = Math.round((1F - g) * 4F);
            int ring = ((int) (g * 150) << 24) | (accent & 0xFFFFFF);
            c.fill(x - grow, yy - grow - 1, x + w + grow, yy - grow, ring);
            c.fill(x - grow, yy + h + grow, x + w + grow, yy + h + grow + 1, ring);
        }
        c.drawCenteredTextWithShadow(mc.textRenderer, retro(Text.literal(name)), x + w / 2, yy + (h - 8) / 2, WHITE);
    }

    private static void renderArmor(DrawContext c, MinecraftClient mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean wearing = false;
        for (EquipmentSlot slot : slots) wearing |= !mc.player.getEquippedStack(slot).isEmpty();
        if (!wearing) return;
        int w = 112;
        int x = CeroConfig.hudArmorX < 0 ? mc.getWindow().getScaledWidth() - w - 8 : CeroConfig.hudArmorX;
        int y = CeroConfig.hudArmorY < 0 ? mc.getWindow().getScaledHeight() - 64 : CeroConfig.hudArmorY;
        panel(c, x, y, w, 30);
        for (int i = 0; i < slots.length; i++) {
            var stack = mc.player.getEquippedStack(slots[i]);
            int sx = x + 4 + i * 27;
            String text = "-";
            int color = MUTED;
            if (!stack.isEmpty()) {
                c.drawItem(stack, sx + 5, y + 2);
                int max = stack.getMaxDamage();
                int left = max <= 0 ? 100 : Math.round((max - stack.getDamage()) * 100F / max);
                text = left + "%";
                color = left > 50 ? 0xFF6CFF8A : left > 20 ? 0xFFFFD45C : 0xFFFF5555;
            }
            c.drawTextWithShadow(mc.textRenderer, text, sx + 13 - mc.textRenderer.getWidth(text) / 2, y + 20, color);
        }
    }
}
