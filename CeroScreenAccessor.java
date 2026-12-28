package gg.cero.client.mixin;

import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.List;

@Mixin(Screen.class)
public interface CeroScreenAccessor {
    @Accessor("width")
    int ruby$getWidth();

    @Accessor("height")
    int ruby$getHeight();

    @Accessor("children")
    List<Element> ruby$getChildren();

    @Invoker("addDrawableChild")
    <T extends Element & Drawable & Selectable> T ruby$addDrawableChild(T drawableElement);
}
