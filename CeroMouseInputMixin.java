package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import gg.cero.client.CeroHud;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class CeroMouseInputMixin {
    @Inject(method = "onMouseButton(JIII)V", at = @At("HEAD"))
    private void ruby$captureMouseButtons(long window, int button, int action, int modifiers, CallbackInfo ci) {
        boolean down = action != GLFW.GLFW_RELEASE;
        if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
            CeroClient.mouseLeftDown = down;
            if (action == GLFW.GLFW_PRESS) CeroHud.registerClick();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_2) {
            CeroClient.mouseRightDown = down;
        }
    }
}
