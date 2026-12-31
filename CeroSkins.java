package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

/** Draws your held sword with another model. Client side only; the real item never changes. */
public final class CeroSkins {
    public static final String[] NAMES = {"DEFAULT", "KATANA", "CANDY CANE", "HEART BLADE", "ENERGY", "GALAXY"};
    private static final String[] IDS = {"", "katana", "candy", "heart", "energy", "galaxy"};

    private CeroSkins() {}

    public static ItemStack apply(ItemStack stack) {
        int want = CeroConfig.swordSkin;
        if (want <= 0 || want >= IDS.length || stack.isEmpty() || !stack.isIn(ItemTags.SWORDS) || !mine(stack)) return stack;
        CeroDiag.skin = true;
        ItemStack copy = stack.copy();
        copy.set(DataComponentTypes.ITEM_MODEL, Identifier.of("cero", "skin_" + IDS[want]));
        return copy;
    }
    /** Only your own swords: other players' items keep their real look. */
    private static boolean mine(ItemStack stack) {
        var player = MinecraftClient.getInstance().player;
        if (player == null) return false;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.getStack(i) == stack) return true;
        }
        return ItemStack.areEqual(player.getMainHandStack(), stack) || ItemStack.areEqual(player.getOffHandStack(), stack);
    }
}
