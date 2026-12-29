package gg.cero.client;


import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.text.Text;

import java.util.ArrayDeque;
import java.util.Deque;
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

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        renderCustomCrosshair(context);

        if (CeroClient.zoomMultiplier > 1.01F) {
            int value = Math.max(1, Math.min(8, Math.round(CeroClient.zoomMultiplier)));
            String zoomLabel = value + "x";
            int centerX = client.getWindow().getScaledWidth() / 2;
            int centerY = client.getWindow().getScaledHeight() / 2;
            int labelWidth = client.textRenderer.getWidth(zoomLabel) + 12;
            panel(context, centerX - labelWidth / 2, centerY + 13, labelWidth, 16);
            context.drawCenteredTextWithShadow(client.textRenderer, retro(Text.literal(zoomLabel)), centerX, centerY + 17, 0xFFFF5365);
        }

        boolean hasWidgets = CeroConfig.showFps || CeroConfig.showFrameTime || CeroConfig.showAverageFps
                || CeroConfig.showCps || CeroConfig.showPing || CeroConfig.showCoordinates
                || CeroConfig.showKeystrokes || CeroConfig.showArmor || CeroConfig.showVoiceIndicator
                || CeroConfig.showInventoryHud || CeroConfig.showPotionHud;
        if (!hasWidgets) return;

        if (CeroConfig.showFrameTime || CeroConfig.showAverageFps) sampleFrameTime();

        int x = CeroConfig.hudStatsX < 0 ? 8 : CeroConfig.hudStatsX;
        int y = CeroConfig.hudStatsY < 0 ? 8 : CeroConfig.hudStatsY;
        int width = CeroConfig.compactHud ? 104 : 132;
        int line = 12;
        int rows = (CeroConfig.showFps ? 1 : 0)
                + (CeroConfig.showFrameTime ? 1 : 0)
                + (CeroConfig.showAverageFps ? 1 : 0)
                + (CeroConfig.showCps ? 1 : 0)
                + (CeroConfig.showPing ? 1 : 0);
        if (rows > 0) {
            panel(context, x, y, width, 19 + rows * line);
            context.drawTextWithShadow(client.textRenderer, retro(Text.literal("RUBY")), x + 8, y + 6, WHITE);
            context.fill(x + 8, y + 17, x + width - 8, y + 18, EDGE);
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
            }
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
    }

    public static int[] bounds(MinecraftClient mc, int widget) {
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        return switch (widget) {
            case 0 -> new int[]{CeroConfig.hudStatsX < 0 ? 8 : CeroConfig.hudStatsX, CeroConfig.hudStatsY < 0 ? 8 : CeroConfig.hudStatsY, CeroConfig.compactHud ? 104 : 132, 85};
            case 1 -> new int[]{CeroConfig.hudCoordsX < 0 ? 8 : CeroConfig.hudCoordsX, CeroConfig.hudCoordsY < 0 ? sh - 25 : CeroConfig.hudCoordsY, 150, 17};
            case 2 -> new int[]{CeroConfig.hudKeysX < 0 ? sw - 86 : CeroConfig.hudKeysX, CeroConfig.hudKeysY < 0 ? sh - 88 : CeroConfig.hudKeysY, 78, 82};
            case 3 -> new int[]{CeroConfig.hudArmorX < 0 ? sw - 120 : CeroConfig.hudArmorX, CeroConfig.hudArmorY < 0 ? 8 : CeroConfig.hudArmorY, 112, 30};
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
        c.fill(x, y, x + w, y + h, PANEL);
        c.fill(x, y, x + 2, y + h, 0xFFFF3B52);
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
            String duration = ticks == net.minecraft.entity.effect.StatusEffectInstance.INFINITE ? "∞"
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

    private static void key(DrawContext c, MinecraftClient mc, String name, boolean down, int x, int y, int w, int h) {
        int color = down ? 0xFFFF5365 : 0xD9161116;
        int text = down ? 0xFFFFFFFF : WHITE;
        c.fill(x, y, x + w, y + h, color);
        c.fill(x, y, x + w, y + 1, down ? 0xFFFF9AA4 : EDGE);
        c.drawCenteredTextWithShadow(mc.textRenderer, retro(Text.literal(name)), x + w / 2, y + (h - 8) / 2, text);
    }

    private static void renderArmor(DrawContext c, MinecraftClient mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int w = 112;
        int x = CeroConfig.hudArmorX < 0 ? mc.getWindow().getScaledWidth() - w - 8 : CeroConfig.hudArmorX;
        int y = CeroConfig.hudArmorY < 0 ? 8 : CeroConfig.hudArmorY;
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
