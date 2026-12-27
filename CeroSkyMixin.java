package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public abstract class CeroSkyMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void cero$applyWorldSkyTheme(ClientWorld world, float tickProgress, Camera camera,
                                         SkyRenderState state, CallbackInfo ci) {
        if (!world.getRegistryKey().equals(World.OVERWORLD)) return;

        switch (CeroConfig.menuSkyTheme) {
            case 1 -> {
                state.skyColor = 0x182E50;
                state.sunriseAndSunsetColor = 0xA86B9CFF;
            }
            case 2 -> {
                state.skyColor = 0x17423D;
                state.sunriseAndSunsetColor = 0xA86BE0B5;
            }
            case 3 -> {
                state.skyColor = 0x563246;
                state.sunriseAndSunsetColor = 0xA8FF9A78;
            }
            default -> {
                state.skyColor = 0x29233F;
                state.sunriseAndSunsetColor = 0xA89B7BFF;
            }
        }
    }
}