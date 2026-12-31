package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Sword skin picker with a live preview of every model. */
public final class CeroSkinScreen extends Screen {
    private static final String[] IDS = {"", "katana", "candy", "heart", "energy", "galaxy"};
    private final Screen parent;

    public CeroSkinScreen(Screen parent) {
        super(Text.literal("Sword skins"));
        this.parent = parent;
    }

    private int cardX(int i) { return width / 2 - 128 + i % 3 * 88; }
    private int cardY(int i) { return height / 2 - 66 + i / 3 * 72; }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xD0100305);
        c.drawCenteredTextWithShadow(textRenderer, "SWORD SKINS", width / 2, height / 2 - 82, 0xFFFF3030);
        for (int i = 0; i < IDS.length; i++) {
            int x = cardX(i), y = cardY(i);
            boolean on = CeroConfig.swordSkin == i;
            CeroTheme.round(c, x, y, 80, 64, on ? 0xFF7A0E18 : 0xFF1C1214);
            ItemStack preview = new ItemStack(Items.DIAMOND_SWORD);
            if (i > 0) preview.set(DataComponentTypes.ITEM_MODEL, Identifier.of("cero", "skin_" + IDS[i]));
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(x + 24.0F, y + 8.0F);
            c.getMatrices().scale(2.0F, 2.0F);
            c.drawItem(preview, 0, 0);
            c.getMatrices().popMatrix();
            c.drawCenteredTextWithShadow(textRenderer, CeroSkins.NAMES[i], x + 40, y + 50, 0xFFFFFFFF);
        }
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        for (int i = 0; i < IDS.length; i++) {
            if (click.x() >= cardX(i) && click.x() < cardX(i) + 80 && click.y() >= cardY(i) && click.y() < cardY(i) + 64) {
                CeroConfig.swordSkin = i;
                CeroConfig.save();
                CeroUiFeedback.ding();
                return true;
            }
        }
        close();
        return true;
    }

    @Override public void close() { MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
