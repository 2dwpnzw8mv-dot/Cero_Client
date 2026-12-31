package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public final class CeroQol {
    private static boolean dead;
    private static long warnedAt;

    private CeroQol() {}

    public static void tick(MinecraftClient client) {
        var p = client.player;
        if (p == null) { dead = false; return; }
        if (CeroConfig.autoSprint && client.currentScreen == null && client.options.forwardKey.isPressed()
                && !p.isSneaking() && !p.isUsingItem() && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6) {
            p.setSprinting(true);
        }
        if (CeroConfig.deathCoords && !dead && p.getHealth() <= 0.0F) {
            p.sendMessage(Text.literal("[RUBY] You died at " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()), false);
        }
        dead = p.getHealth() <= 0.0F;
        if (!CeroConfig.breakWarning || System.currentTimeMillis() - warnedAt < 20_000) return;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack s = p.getEquippedStack(slot);
            if (s.getMaxDamage() > 0 && s.getMaxDamage() - s.getDamage() <= Math.max(5, s.getMaxDamage() / 10)) {
                p.sendMessage(Text.literal("\u26A0 " + s.getName().getString() + " is about to break"), true);
                warnedAt = System.currentTimeMillis();
                return;
            }
        }
    }
}
