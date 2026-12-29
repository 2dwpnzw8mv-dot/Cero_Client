package gg.cero.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.List;
import net.minecraft.class_364;
import net.minecraft.class_4068;
import net.minecraft.class_437;
import net.minecraft.class_6379;

@Mixin(class_437.class)
public interface CeroScreenAccessor {
    @Accessor("width")
    int ruby$getWidth();

    @Accessor("height")
    int ruby$getHeight();

    @Accessor("children")
    List<class_364> ruby$getChildren();

    @Invoker("addDrawableChild")
    <T extends class_364 & class_4068 & class_6379> T ruby$addDrawableChild(T drawableElement);
}
