package gg.cero.client;


import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

public final class CeroHudEditorScreen extends class_437 {
    private static class_2561 retro(class_2561 text) { return text; }

    private int dragging = -1;
    private int offsetX, offsetY;
    private double dragMouseX, dragMouseY;

    public CeroHudEditorScreen() { super(retro(class_2561.method_43470("RUBY HUD Editor"))); }

    @Override
    public void method_25394(class_332 c, int mouseX, int mouseY, float delta) {
        c.method_25294(0, 0, field_22789, field_22790, 0x55000000);
        c.method_27534(field_22793, retro(class_2561.method_43470("HUD STUDIO")), field_22789 / 2, 18, 0xFFFFFFFF);
        c.method_27534(field_22793, retro(class_2561.method_43470("DRAG A WIDGET TO MOVE IT  •  ESC TO SAVE & EXIT")), field_22789 / 2, 33, 0xFFFF8997);
        class_310 mc = class_310.method_1551();
        boolean anyWidget = CeroConfig.showFps || CeroConfig.showFrameTime || CeroConfig.showAverageFps
                || CeroConfig.showCps || CeroConfig.showPing || CeroConfig.showCoordinates
                || CeroConfig.showKeystrokes || CeroConfig.showArmor || CeroConfig.showInventoryHud || CeroConfig.showPotionHud || CeroConfig.showVoiceIndicator;
        if (!anyWidget) {
            int cardW = Math.min(330, field_22789 - 32);
            int cardX = (field_22789 - cardW) / 2;
            int cardY = Math.max(58, field_22790 / 2 - 42);
            c.method_25294(cardX, cardY, cardX + cardW, cardY + 92, 0xE610131D);
            c.method_25294(cardX, cardY, cardX + cardW, cardY + 2, 0xFFFF394F);
            c.method_27534(field_22793, retro(class_2561.method_43470("YOUR HUD IS EMPTY")), field_22789 / 2, cardY + 17, 0xFFFFFFFF);
            c.method_27534(field_22793, retro(class_2561.method_43470("Enable widgets in CERO  >  HUD")), field_22789 / 2, cardY + 39, 0xFFB7A7FF);
            c.method_27534(field_22793, retro(class_2561.method_43470("Then return here to drag and arrange them.")), field_22789 / 2, cardY + 57, 0xFF9AA2B3);
        }
        for (int i = 0; i < 7; i++) {
            int[] b = CeroHud.bounds(mc, i);
            if ((i == 0 && !(CeroConfig.showFps || CeroConfig.showFrameTime || CeroConfig.showAverageFps || CeroConfig.showCps || CeroConfig.showPing))
                    || (i == 1 && !CeroConfig.showCoordinates) || (i == 2 && !CeroConfig.showKeystrokes)
                    || (i == 3 && !CeroConfig.showArmor) || (i == 4 && !CeroConfig.showInventoryHud)
                    || (i == 5 && !CeroConfig.showPotionHud) || (i == 6 && !CeroConfig.showVoiceIndicator)) continue;
            int color = dragging == i ? 0xAAFF394F : 0x66FF394F;
            c.method_25294(b[0] - 5, b[1] - 5, b[0] + b[2] + 5, b[1] + b[3] + 5, dragging == i ? 0x25FF394F : 0x12FF394F);
            String widgetName = switch (i) { case 0 -> "STATS"; case 1 -> "COORDINATES"; case 2 -> "KEYSTROKES"; case 3 -> "ARMOR"; case 4 -> "INVENTORY"; case 5 -> "POTIONS"; default -> "VOICE"; };
            c.method_27535(field_22793, retro(class_2561.method_43470(widgetName)), b[0] + 4, Math.max(4, b[1] - 15), 0xFFFFA0AA);
            c.method_25294(b[0] - 3, b[1] - 3, b[0] + b[2] + 3, b[1] + b[3] + 3, color);
            c.method_25294(b[0] - 2, b[1] - 2, b[0] + b[2] + 2, b[1], color);
            c.method_25294(b[0] - 2, b[1] + b[3], b[0] + b[2] + 2, b[1] + b[3] + 2, color);
            c.method_25294(b[0] - 2, b[1], b[0], b[1] + b[3], color);
            c.method_25294(b[0] + b[2], b[1], b[0] + b[2] + 2, b[1] + b[3], color);
        }
        super.method_25394(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean method_25402(class_11909 click, boolean doubleClick) {
        CeroUiFeedback.playClick();
        int mx = (int)click.comp_4798(), my = (int)click.comp_4799();
        class_310 mc = class_310.method_1551();
        for (int i = 0; i < 7; i++) {
            int[] b = CeroHud.bounds(mc, i);
            if (mx >= b[0] - 4 && mx <= b[0] + b[2] + 4 && my >= b[1] - 4 && my <= b[1] + b[3] + 4) {
                dragging = i; offsetX = mx - b[0]; offsetY = my - b[1]; dragMouseX = mx; dragMouseY = my; return true;
            }
        }
        return true;
    }

    @Override
    public boolean method_25403(class_11909 click, double deltaX, double deltaY) {
        if (dragging >= 0) {
            // Screen receives the original Click object during a drag on current Minecraft versions.
            // Accumulate the per-frame drag deltas instead of reusing its stale press coordinates.
            dragMouseX += deltaX;
            dragMouseY += deltaY;
            int x = Math.max(0, Math.min(field_22789 - 20, (int)Math.round(dragMouseX) - offsetX));
            int y = Math.max(0, Math.min(field_22790 - 15, (int)Math.round(dragMouseY) - offsetY));
            CeroHud.moveWidget(dragging, x, y);
            return true;
        }
        return super.method_25403(click, deltaX, deltaY);
    }

    @Override
    public boolean method_25406(class_11909 click) {
        if (dragging >= 0) { dragging = -1; CeroConfig.save(); return true; }
        return super.method_25406(click);
    }

    @Override public boolean method_25404(class_11908 input) {
        if (input.comp_4795() == GLFW.GLFW_KEY_ESCAPE) { method_25419(); return true; }
        return super.method_25404(input);
    }

    @Override public void method_25419() {
        CeroConfig.save();
        class_310.method_1551().method_1507(new CeroScreen());
    }

    @Override public boolean method_25421() { return false; }
}
