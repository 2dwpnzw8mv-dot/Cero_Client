package gg.cero.client;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Client-side holiday cosmetics, drawn as flat-coloured boxes on your own player model. */
public final class CeroCosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    /** Defer render-layer creation until the first actual render, after renderer startup. */
    private static final class Layers {
        private static final RenderLayer COSMETIC = RenderLayers.entityCutoutNoCull(
                Identifier.of("cero", "textures/white.png"));
    }

    private CeroCosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?>) {
                helper.register((FeatureRenderer) new CeroCosmeticsFeature((FeatureRendererContext) renderer));
            }
        });
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.id != client.player.getId() || state.invisible) return;

        float anim = CeroConfig.animations ? MathHelper.sin(state.age * 0.12F) : 0.0F;
        int head = CeroConfig.headCosmetic;
        // Grow headwear so it sits outside a helmet instead of inside it.
        float outside = state.equippedHeadStack.isEmpty() ? 1.0F : 1.22F;
        matrices.push();
        getContextModel().head.applyTransform(matrices);
        matrices.scale(outside, outside, outside);
        CeroCosmetics.head(head, matrices, queue, light);
        CeroCosmetics.face(CeroConfig.faceCosmetic, matrices, queue, light);
        matrices.pop();
        matrices.push();
        getContextModel().body.applyTransform(matrices);
        if (!state.equippedChestStack.isEmpty()) matrices.translate(0.0F, 0.0F, 1.2F / 16F);
        if (!state.equippedChestStack.isOf(Items.ELYTRA)) CeroCosmetics.back(CeroConfig.backCosmetic, matrices, queue, light, anim);
        CeroCosmetics.extra(CeroConfig.extraCosmetic, matrices, queue, light, anim);
        matrices.pop();
    }

    static void box(MatrixStack m, OrderedRenderCommandQueue q, int light,
                            float ax, float ay, float az, float bx, float by, float bz, int color) {
        float x0 = Math.min(ax, bx) / 16F, x1 = Math.max(ax, bx) / 16F;
        float y0 = ay / 16F, y1 = by / 16F, z0 = az / 16F, z1 = bz / 16F;
        q.submitCustom(m, Layers.COSMETIC, (entry, v) -> {
            quad(entry, v, light, color, 0, -1, 0, x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1);
            quad(entry, v, light, color, 0, 1, 0, x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0);
            quad(entry, v, light, color, 0, 0, -1, x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0);
            quad(entry, v, light, color, 0, 0, 1, x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1);
            quad(entry, v, light, color, -1, 0, 0, x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0);
            quad(entry, v, light, color, 1, 0, 0, x1,y0,z0, x1,y1,z0, x1,y1,z1, x1,y0,z1);
        });
    }

    private static void quad(MatrixStack.Entry entry, VertexConsumer v, int light, int color,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 12; i += 3) {
            v.vertex(entry, p[i], p[i + 1], p[i + 2]).color(color).texture(0.5F, 0.5F)
                    .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        }
    }
}
