package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** PvP widgets. They only show what your own client already knows. */
public final class CeroPvpHud {
    private static final Item[] COUNTED = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL,
            Items.END_CRYSTAL, Items.ARROW};
    private static int combo;
    private static long lastHit;
    private static boolean attackWas;
    private static final int[] COUNTS = new int[5];
    private static double reach;
    private static long reachAt;

    private CeroPvpHud() {}

    public static void tick(MinecraftClient client) {
        var p = client.player;
        if (p == null) { combo = 0; return; }
        boolean attack = client.currentScreen == null && client.options.attackKey.isPressed();
        if (attack && !attackWas && client.targetedEntity instanceof LivingEntity && p.getAttackCooldownProgress(0.5F) > 0.8F) {
            combo++;
            if (client.crosshairTarget != null) {
                reach = client.crosshairTarget.getPos().distanceTo(p.getEyePos());
                reachAt = System.currentTimeMillis();
            }
            lastHit = System.currentTimeMillis();
        }
        attackWas = attack;
        // Count items once per tick instead of every frame.
        java.util.Arrays.fill(COUNTS, 0);
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            for (int k = 0; k < COUNTED.length; k++) if (s.isOf(COUNTED[k])) COUNTS[k] += s.getCount();
        }
        if (p.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
    }

    public static void render(DrawContext c) {
        MinecraftClient client = MinecraftClient.getInstance();
        var p = client.player;
        if (p == null || client.options.hudHidden) return;
        var font = client.textRenderer;
        int w = client.getWindow().getScaledWidth(), h = client.getWindow().getScaledHeight();

        if (CeroConfig.pvpCounts) {
            int x = w / 2 + 96;
            for (int k = 0; k < COUNTED.length; k++) {
                Item item = COUNTED[k];
                int n = COUNTS[k];
                if (n == 0) continue;
                c.drawItem(new ItemStack(item), x, h - 20);
                c.drawTextWithShadow(font, Integer.toString(n), x + 9, h - 28, 0xFFFFFFFF);
                x += 20;
            }
        }
        if (CeroConfig.shieldStatus) {
            ItemStack shield = p.getOffHandStack().isOf(Items.SHIELD) ? p.getOffHandStack()
                    : p.getMainHandStack().isOf(Items.SHIELD) ? p.getMainHandStack() : null;
            if (shield != null) {
                float left = p.getItemCooldownManager().getCooldownProgress(shield, 0.0F);
                String text = left > 0 ? "SHIELD DOWN " + Math.round(left * 100) + "%" : p.isBlocking() ? "BLOCKING" : "SHIELD READY";
                c.drawCenteredTextWithShadow(font, text, w / 2, h / 2 + 24, left > 0 ? 0xFFFF4040 : 0xFF6CFF8A);
            }
        }
        if (CeroConfig.cooldownBar) {
            float charge = p.getAttackCooldownProgress(0.0F);
            if (charge < 1.0F) {
                c.fill(w / 2 - 10, h / 2 + 12, w / 2 + 10, h / 2 + 14, 0x90000000);
                c.fill(w / 2 - 10, h / 2 + 12, w / 2 - 10 + Math.round(20 * charge), h / 2 + 14, 0xFFFF2A2A);
            }
        }
        if (CeroConfig.comboCounter && combo > 1) {
            c.drawCenteredTextWithShadow(font, combo + " COMBO", w / 2, h / 2 - 28, 0xFFFF5050);
        }
        if (CeroConfig.reachDisplay && System.currentTimeMillis() - reachAt < 2000) {
            c.drawCenteredTextWithShadow(font, String.format(java.util.Locale.ROOT, "%.2f blocks", reach), w / 2, h / 2 - 40, 0xFFFFFFFF);
        }
        if (CeroConfig.healthAlert && p.getHealth() > 0 && p.getHealth() <= 6.0F) {
            int a = 70 + (int) (60 * Math.abs(Math.sin(System.currentTimeMillis() / 220.0)));
            int edge = a << 24 | 0xFF0000;
            c.fill(0, 0, w, 4, edge);
            c.fill(0, h - 4, w, h, edge);
            c.fill(0, 4, 4, h - 4, edge);
            c.fill(w - 4, 4, w, h - 4, edge);
            c.drawCenteredTextWithShadow(font, "LOW HEALTH", w / 2, h / 2 + 36, 0xFFFF3030);
        }
        if (CeroConfig.totemWarning && COUNTS[0] > 0 && !p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            c.drawCenteredTextWithShadow(font, "NO TOTEM IN OFF HAND", w / 2, h / 2 + 48, 0xFFFFD040);
        }
        int y = h - 52;
        if (CeroConfig.sprintStatus && (p.isSprinting() || p.isSneaking())) {
            c.drawTextWithShadow(font, p.isSneaking() ? "[SNEAKING]" : "[SPRINTING]", w / 2 - 91, y, 0xFFFFFFFF);
        }
        if (CeroConfig.saturation) {
            String food = "SAT " + Math.round(p.getHungerManager().getSaturationLevel() * 10) / 10.0F;
            c.drawTextWithShadow(font, food, w / 2 + 91 - font.getWidth(food), y, 0xFFFFC840);
        }
    }
}
