package gg.cero.client.mixin;

import gg.cero.client.CeroUiFeedback;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_433.class)
public abstract class CeroPauseMenuMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void ruby$applyMainMenuTheme(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.method_51421();
        int height = context.method_51443();
        // Establish a full RUBY pause-screen surface before Minecraft draws its functional controls.
        context.method_25296(0, 0, width, height, 0xCC09070B, 0xD910080D);
        int panelW = Math.min(520, Math.max(300, width - 28));
        int panelX = (width - panelW) / 2;
        context.method_25294(panelX, 10, panelX + panelW, 47, 0xE91B1018);
        context.method_25294(panelX, 10, panelX + panelW, 12, 0xFFFF394F);
        context.method_27534(class_310.method_1551().field_1772, class_2561.method_43470("RUBY CLIENT  /  PAUSED"), width / 2, 23, 0xFFFF6374);
        context.method_25294(panelX, height - 8, panelX + panelW, height - 6, 0xFF6D1019);
        context.method_25294(0, 0, width, 3, 0xFFFF394F);
        context.method_25294(0, 3, Math.min(5, width), height, 0xAA6D1019);
        context.method_25294(Math.max(0, width - 3), 0, width, height, 0x88701824);
        context.method_25294(5, height - 3, Math.max(5, width - 3), height, 0xCC6D1019);
        context.method_25294(5, 3, Math.min(width - 3, 165), 4, 0xBFFF5965);

        // Restyle the real vanilla buttons in-place. Their original click callbacks and
        // accessibility narration remain intact; only their visual surface is replaced.
        var renderer = class_310.method_1551().field_1772;
        for (var element : ((class_433) (Object) this).method_25396()) {
            if (!(element instanceof class_4185 button)) continue;
            int bx = button.method_46426();
            int by = button.method_46427();
            int bw = button.method_25368();
            int bh = button.method_25364();
            boolean hovered = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
            int edge = hovered ? 0xFFFF7180 : 0xFF8C2637;
            int face = hovered ? 0xFF49202A : 0xFF21151D;
            context.method_25294(bx - 3, by - 2, bx + bw + 3, by + bh + 2, edge);
            context.method_25294(bx - 2, by - 1, bx + bw + 2, by + bh + 1, face);
            context.method_25294(bx - 2, by - 1, bx + bw + 2, by, 0xFFFF5668);
            context.method_27534(renderer, button.method_25369(), bx + bw / 2, by + (bh - 8) / 2, hovered ? 0xFFFFFFFF : 0xFFF3E8EB);
        }
    }

    @Inject(method = "initWidgets()V", at = @At("TAIL"))
    private void cero$addDisconnectButton(CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        if (client.method_1562() == null) return;

        // Add a dedicated bottom action while preserving vanilla's centered button grid.
        class_4185 disconnect = class_4185.method_46430(class_2561.method_43470("DISCONNECT"), button -> {
            CeroUiFeedback.playClick();
            client.method_73360(class_2561.method_43470("Disconnected"));
        }).method_46434(
                ((gg.cero.client.mixin.CeroScreenAccessor) (Object) this).ruby$getWidth() / 2 - 100,
                ((gg.cero.client.mixin.CeroScreenAccessor) (Object) this).ruby$getHeight() - 28,
                200,
                20
        ).method_46431();

        ((gg.cero.client.mixin.CeroScreenAccessor) (Object) this).ruby$addDrawableChild(disconnect);
    }
}
