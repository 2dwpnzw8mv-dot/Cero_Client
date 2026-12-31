package gg.cero.client;

import gg.cero.client.mixin.CeroRenderLayerAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3fc;

import java.util.Random;

/**
 * Client-only sky dressing: stars, shooting stars, aurora ribbons, sun/moon rings,
 * nebulae, horizon glow and ambient/weather particle systems.
 */
public final class CeroSkyVisuals {
    private static final float DOME_RADIUS = 420.0F;
    private static final int MAX_STARS = 1500;
    private static final float[] STAR_X = new float[MAX_STARS];
    private static final float[] STAR_Y = new float[MAX_STARS];
    private static final float[] STAR_Z = new float[MAX_STARS];
    private static final float[] STAR_SIZE = new float[MAX_STARS];
    private static final float[] STAR_PHASE = new float[MAX_STARS];
    private static final float[] STAR_SPEED = new float[MAX_STARS];
    private static final float[] STAR_TWINKLE = new float[MAX_STARS];

    private static final MatrixStack IDENTITY = new MatrixStack();
    private static final Random RAND = new Random(0x52554259L);
    private static final Random TICK_RAND = new Random();

    private static volatile float sunAngle;
    private static volatile float rainGradient;
    private static float time;
    private static long lastRenderNanos;

    private static float meteorTimer = 3.0F;
    private static boolean meteorActive;
    private static float meteorProgress;
    private static float meteorDirX, meteorDirY, meteorDirZ;
    private static float meteorTanX, meteorTanY, meteorTanZ;

    private CeroSkyVisuals() {}

    private static final class Layers {
        private static final RenderLayer SKY = CeroRenderLayerAccessor.cero$of(
                "cero_sky", RenderSetup.builder(RenderPipelines.DEBUG_QUADS).translucent().build());
    }

    public static void captureSky(float angle, float rain) {
        sunAngle = angle;
        rainGradient = rain;
    }

    public static void register() {
        initStars();
        WorldRenderEvents.BEFORE_ENTITIES.register(CeroSkyVisuals::renderSky);
        ClientTickEvents.END_CLIENT_TICK.register(CeroSkyVisuals::tick);
    }

    private static void initStars() {
        Random r = new Random(0x53544152L);
        int n = 0;
        while (n < MAX_STARS) {
            float y = r.nextFloat();
            float az = r.nextFloat() * (float) (Math.PI * 2.0);
            float horiz = (float) Math.sqrt(Math.max(0.0F, 1.0F - y * y));
            STAR_X[n] = (float) Math.cos(az) * horiz;
            STAR_Y[n] = 0.06F + y * 0.94F;
            STAR_Z[n] = (float) Math.sin(az) * horiz;
            STAR_SIZE[n] = 0.55F + r.nextFloat() * r.nextFloat() * 1.65F;
            STAR_PHASE[n] = r.nextFloat() * (float) (Math.PI * 2.0);
            STAR_SPEED[n] = 0.6F + r.nextFloat() * 2.4F;
            STAR_TWINKLE[n] = 0.35F + r.nextFloat() * 0.65F;
            n++;
        }
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    private static void renderSky(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.options.hudHidden) return;
        VertexConsumerProvider consumers = context.consumers();
        if (!(consumers instanceof VertexConsumerProvider.Immediate immediate)) return;

        long now = System.nanoTime();
        float delta = lastRenderNanos == 0L ? 0.016F
                : Math.min(0.1F, Math.max(0.0F, (now - lastRenderNanos) / 1_000_000_000.0F));
        lastRenderNanos = now;
        time += delta;

        float angle = sunAngle;
        CeroVisuals.Palette resolved = CeroVisuals.palette(angle, rainGradient);
        CeroVisuals.Palette palette = resolved != null ? resolved : fallbackPalette(angle);
        float night = palette.night();

        try {
            VertexConsumer v = consumers.getBuffer(Layers.SKY);
            boolean lowEnd = CeroConfig.lowEndMode || CeroConfig.reduceParticles;

            if (CeroConfig.skyStars > 0) renderStars(v, palette, night, lowEnd);
            if (CeroConfig.shootingStars && !lowEnd) renderMeteors(v, delta);
            if (CeroConfig.aurora && CeroConfig.auroraIntensity > 0) renderAurora(v, palette, angle, night, lowEnd);
            if (CeroConfig.skyNebula && !lowEnd) renderNebulae(v, palette, night);
            if (CeroConfig.skyRing) renderRings(v, palette, angle);
            if (CeroConfig.horizonGlow && CeroConfig.skyGlow > 0) renderHorizon(v, palette, angle, night);
            immediate.draw(Layers.SKY);
        } catch (RuntimeException ignored) {
            // Render layer may be unavailable during renderer reload; skip this frame.
        }
    }

    private static CeroVisuals.Palette fallbackPalette(float angle) {
        float day = Math.max(0F, Math.min(1F, 0.5F + 0.5F * MathHelper.sin(angle)));
        int accent = CeroConfig.worldSky == 8 ? CeroConfig.skyAccentRgb() : CeroConfig.skyAccentRgb();
        if (CeroConfig.worldSky == 0 && CeroConfig.accentTheme != 0) accent = CeroConfig.accentColor() & 0xFFFFFF;
        return new CeroVisuals.Palette(0, CeroVisuals.mix(accent, 0xFFFFFF, 0.35F), accent, day, 1.0F - day);
    }

    private static void quad(VertexConsumer v,
                             float x1, float y1, float z1, int c1,
                             float x2, float y2, float z2, int c2,
                             float x3, float y3, float z3, int c3,
                             float x4, float y4, float z4, int c4) {
        MatrixStack.Entry e = IDENTITY.peek();
        v.vertex(e, x1, y1, z1).color(c1);
        v.vertex(e, x2, y2, z2).color(c2);
        v.vertex(e, x3, y3, z3).color(c3);
        v.vertex(e, x4, y4, z4).color(c4);
    }

    private static void renderStars(VertexConsumer v, CeroVisuals.Palette palette, float night, boolean lowEnd) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (camera == null) return;
        Vector3fc rightV = camera.getHorizontalPlane();
        Vector3fc upV = camera.getVerticalPlane();
        if (rightV == null || upV == null) return;
        float rx = rightV.x(), ry = rightV.y(), rz = rightV.z();
        float ux = upV.x(), uy = upV.y(), uz = upV.z();

        int limit = lowEnd ? Math.min(CeroConfig.starCount, 260) : Math.min(MAX_STARS, CeroConfig.starCount);
        float density = CeroConfig.skyStars / 100F;
        float fold = CeroConfig.skyReactive ? (0.25F + 0.75F * night) : 1.0F;
        float baseAlpha = density * fold * (resolvedSkyActive() ? 1.0F : 0.85F);
        float drift = time * 0.008F;
        float cosD = (float) Math.cos(drift), sinD = (float) Math.sin(drift);
        int tint = palette.accent();

        for (int i = 0; i < limit; i++) {
            float x = STAR_X[i] * cosD - STAR_Z[i] * sinD;
            float z = STAR_X[i] * sinD + STAR_Z[i] * cosD;
            float y = STAR_Y[i];
            float twinkle = 0.62F + 0.38F * MathHelper.sin(time * STAR_SPEED[i] + STAR_PHASE[i]);
            float alpha = baseAlpha * STAR_TWINKLE[i] * twinkle;
            if (alpha <= 0.03F) continue;
            int a = Math.min(255, Math.round(alpha * 255.0F));
            int color = CeroVisuals.mix(0xFFFFFF, tint, 0.18F + 0.3F * ((i * 37) % 10) / 10F);
            color = CeroVisuals.withAlpha(a, color);

            float px = x * DOME_RADIUS, py = y * DOME_RADIUS, pz = z * DOME_RADIUS;
            float s = STAR_SIZE[i] * (lowEnd ? 1.2F : 1.4F);
            quad(v,
                    px - rx * s - ux * s, py - ry * s - uy * s, pz - rz * s - uz * s, color,
                    px + rx * s - ux * s, py + ry * s - uy * s, pz + rz * s - uz * s, color,
                    px + rx * s + ux * s, py + ry * s + uy * s, pz + rz * s + uz * s, color,
                    px - rx * s + ux * s, py - ry * s + uy * s, pz - rz * s + uz * s, color);
        }
    }

    private static boolean resolvedSkyActive() {
        return CeroConfig.worldSky != 0;
    }

    private static void renderMeteors(VertexConsumer v, float delta) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (camera == null) return;
        Vector3fc rightV = camera.getHorizontalPlane();
        Vector3fc upV = camera.getVerticalPlane();
        if (rightV == null || upV == null) return;

        meteorTimer -= delta;
        if (!meteorActive && meteorTimer <= 0.0F) {
            meteorTimer = 2.2F + RAND.nextFloat() * 6.0F;
            float az = RAND.nextFloat() * (float) (Math.PI * 2.0);
            float elev = 0.35F + RAND.nextFloat() * 1.1F;
            float ce = (float) Math.cos(elev);
            meteorDirX = ce * (float) Math.cos(az);
            meteorDirY = (float) Math.sin(elev);
            meteorDirZ = ce * (float) Math.sin(az);
            // Tangent heading downhill along the dome.
            float haz = RAND.nextFloat() * (float) (Math.PI * 2.0);
            float tx = (float) Math.cos(haz), ty = -0.25F - RAND.nextFloat() * 0.3F, tz = (float) Math.sin(haz);
            float d = meteorDirX * tx + meteorDirY * ty + meteorDirZ * tz;
            tx -= meteorDirX * d; ty -= meteorDirY * d; tz -= meteorDirZ * d;
            float len = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            if (len < 1e-4F) return;
            meteorTanX = tx / len; meteorTanY = ty / len; meteorTanZ = tz / len;
            meteorActive = true;
            meteorProgress = 0.0F;
        }
        if (!meteorActive) return;
        meteorProgress += delta / 0.85F;
        if (meteorProgress >= 1.0F) {
            meteorActive = false;
            return;
        }

        float fade = MathHelper.sin(meteorProgress * (float) Math.PI);
        float travel = meteorProgress * 0.55F;
        float hx = meteorDirX + meteorTanX * travel;
        float hy = meteorDirY + meteorTanY * travel;
        float hz = meteorDirZ + meteorTanZ * travel;
        float hl = (float) Math.sqrt(hx * hx + hy * hy + hz * hz);
        hx /= hl; hy /= hl; hz /= hl;

        // Tail trails behind the head.
        float tailLen = 0.42F;
        int segs = 8;
        float headX = hx * DOME_RADIUS, headY = hy * DOME_RADIUS, headZ = hz * DOME_RADIUS;
        float tailX = (hx - meteorTanX * tailLen) * DOME_RADIUS;
        float tailY = (hy - meteorTanY * tailLen) * DOME_RADIUS;
        float tailZ = (hz - meteorTanZ * tailLen) * DOME_RADIUS;
        float dx = tailX - headX, dy = tailY - headY, dz = tailZ - headZ;
        float dlen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dlen < 1e-3F) return;
        dx /= dlen; dy /= dlen; dz /= dlen;

        // Perpendicular using camera basis projected off the trail direction.
        float perX = rightV.x(), perY = rightV.y(), perZ = rightV.z();
        float pd = perX * dx + perY * dy + perZ * dz;
        perX -= dx * pd; perY -= dy * pd; perZ -= dz * pd;
        float pl = (float) Math.sqrt(perX * perX + perY * perY + perZ * perZ);
        if (pl < 1e-4F) return;
        perX /= pl; perY /= pl; perZ /= pl;

        int headColor = CeroVisuals.withAlpha(Math.min(255, Math.round(240 * fade)), 0xFFFFFF);
        for (int i = 0; i < segs; i++) {
            float t0 = i / (float) segs, t1 = (i + 1) / (float) segs;
            float w0 = 1.9F * (1.0F - t0);
            float w1 = 1.9F * (1.0F - t1);
            int a0 = Math.max(0, Math.min(255, Math.round((1.0F - t0) * 210 * fade)));
            int a1 = Math.max(0, Math.min(255, Math.round((1.0F - t1) * 90 * fade)));
            int c0 = (a0 << 24) | (headColor & 0xFFFFFF);
            int c1 = (a1 << 24) | 0xFFD8E8;
            float ax = headX + dx * dlen * t0, ay = headY + dy * dlen * t0, az = headZ + dz * dlen * t0;
            float bx = headX + dx * dlen * t1, by = headY + dy * dlen * t1, bz = headZ + dz * dlen * t1;
            quad(v,
                    ax - perX * w0, ay - perY * w0, az - perZ * w0, c0,
                    ax + perX * w0, ay + perY * w0, az + perZ * w0, c0,
                    bx + perX * w1, by + perY * w1, bz + perZ * w1, c1,
                    bx - perX * w1, by - perY * w1, bz - perZ * w1, c1);
        }
    }

    private static void renderAurora(VertexConsumer v, CeroVisuals.Palette palette, float angle, float night, boolean lowEnd) {
        float intensity = CeroConfig.auroraIntensity / 100F;
        float fold = CeroConfig.skyReactive ? (0.35F + 0.65F * night) : 1.0F;
        float strength = intensity * fold;
        if (strength <= 0.01F) return;
        int accent = palette.accent();
        int bottomColor = CeroVisuals.mix(accent, 0x46FFB8, 0.7F);
        int topColor = CeroVisuals.mix(accent, 0x9A5CFF, 0.55F);
        int ribbons = lowEnd ? 2 : 5;
        int segments = lowEnd ? 18 : 34;
        float radius = 432F;

        for (int k = 0; k < ribbons; k++) {
            float azCenter = k * ((float) Math.PI * 2.0F / ribbons) + time * 0.012F + k * 0.35F;
            float span = 0.85F + 0.25F * MathHelper.sin(k * 1.7F);
            float radiusK = radius - k * 4F;
            for (int i = 0; i < segments; i++) {
                float t0 = i / (float) segments;
                float t1 = (i + 1) / (float) segments;
                float a0 = azCenter + (t0 - 0.5F) * span;
                float a1 = azCenter + (t1 - 0.5F) * span;
                float edge0 = MathHelper.sin(t0 * (float) Math.PI);
                float edge1 = MathHelper.sin(t1 * (float) Math.PI);
                float flicker0 = 0.55F + 0.45F * MathHelper.sin(t0 * 21F + time * 1.6F + k);
                float flicker1 = 0.55F + 0.45F * MathHelper.sin(t1 * 21F + time * 1.6F + k);
                float baseY0 = 34F + 16F * MathHelper.sin(a0 * 2.1F + k + time * 0.25F);
                float baseY1 = 34F + 16F * MathHelper.sin(a1 * 2.1F + k + time * 0.25F);
                float height0 = (95F + 60F * MathHelper.sin(a0 * 3.2F + time * 0.45F + k * 1.3F)
                        + 28F * MathHelper.sin(a0 * 7.0F - time * 0.8F)) * (0.65F + 0.5F * strength);
                float height1 = (95F + 60F * MathHelper.sin(a1 * 3.2F + time * 0.45F + k * 1.3F)
                        + 28F * MathHelper.sin(a1 * 7.0F - time * 0.8F)) * (0.65F + 0.5F * strength);

                float c0x = (float) Math.cos(a0) * radiusK, c0z = (float) Math.sin(a0) * radiusK;
                float c1x = (float) Math.cos(a1) * radiusK, c1z = (float) Math.sin(a1) * radiusK;
                int ab = Math.min(255, Math.round(150F * strength * edge0 * flicker0));
                int ab2 = Math.min(255, Math.round(150F * strength * edge1 * flicker1));
                if (ab <= 2 && ab2 <= 2) continue;
                int cb0 = CeroVisuals.withAlpha(ab, bottomColor);
                int cb1 = CeroVisuals.withAlpha(ab2, bottomColor);
                int ct0 = CeroVisuals.withAlpha(Math.round(ab * 0.12F), topColor);
                int ct1 = CeroVisuals.withAlpha(Math.round(ab2 * 0.12F), topColor);
                quad(v,
                        c0x, baseY0, c0z, cb0,
                        c1x, baseY1, c1z, cb1,
                        c1x, baseY1 + height1, c1z, ct1,
                        c0x, baseY0 + height0, c0z, ct0);
            }
        }
    }

    private static void renderNebulae(VertexConsumer v, CeroVisuals.Palette palette, float night) {
        float fold = CeroConfig.skyReactive ? (0.3F + 0.7F * night) : 1.0F;
        if (fold <= 0.05F) return;
        int accent = palette.accent();
        float[][] blobs = {
                {0.8F, 0.5F, 0.42F},
                {3.7F, 0.32F, 0.5F},
                {5.0F, 0.78F, 0.34F}
        };
        float radius = 440F;
        int segs = 26;
        for (int b = 0; b < blobs.length; b++) {
            float az = blobs[b][0] + time * 0.002F * (b % 2 == 0 ? 1F : -1F);
            float elev = blobs[b][1];
            float ang = blobs[b][2] * (1.0F + 0.04F * MathHelper.sin(time * 0.2F + b));
            float dx = (float) (Math.cos(elev) * Math.cos(az));
            float dy = (float) Math.sin(elev);
            float dz = (float) (Math.cos(elev) * Math.sin(az));
            // Basis around the blob direction.
            float ux = -dz, uy = 0F, uz = dx;
            float ul = (float) Math.sqrt(ux * ux + uz * uz);
            if (ul < 1e-4F) { ux = 1F; uz = 0F; ul = 1F; }
            ux /= ul; uz /= ul;
            float wx = dy * uz - dz * uy, wy = dz * ux - dx * uz, wz = dx * uy - dy * ux;

            int inner = CeroVisuals.mix(accent, b == 1 ? 0x4A7DFF : 0x9B5CFF, 0.55F);
            int outer = CeroVisuals.mix(inner, 0x000000, 0.5F);
            int aInner = Math.min(255, Math.round((b == 1 ? 46F : 38F) * fold));
            int aOuter = 0;
            float cx = dx * radius, cy = dy * radius, cz = dz * radius;
            for (int i = 0; i < segs; i++) {
                float a0 = i / (float) segs * (float) (Math.PI * 2.0);
                float a1 = (i + 1) / (float) segs * (float) (Math.PI * 2.0);
                float r = radius * (float) Math.tan(ang * 0.5F) * 1.7F;
                // Rough angular disc on a sphere: ring around the centre point.
                float sx0 = cx + (ux * (float) Math.cos(a0) + wx * (float) Math.sin(a0)) * r;
                float sy0 = cy + (uy * (float) Math.cos(a0) + wy * (float) Math.sin(a0)) * r;
                float sz0 = cz + (uz * (float) Math.cos(a0) + wz * (float) Math.sin(a0)) * r;
                float sx1 = cx + (ux * (float) Math.cos(a1) + wx * (float) Math.sin(a1)) * r;
                float sy1 = cy + (uy * (float) Math.cos(a1) + wy * (float) Math.sin(a1)) * r;
                float sz1 = cz + (uz * (float) Math.cos(a1) + wz * (float) Math.sin(a1)) * r;
                quad(v,
                        cx, cy, cz, CeroVisuals.withAlpha(aInner, inner),
                        cx, cy, cz, CeroVisuals.withAlpha(aInner, inner),
                        sx1, sy1, sz1, CeroVisuals.withAlpha(aOuter, outer),
                        sx0, sy0, sz0, CeroVisuals.withAlpha(aOuter, outer));
            }
        }
    }

    private static void renderRings(VertexConsumer v, CeroVisuals.Palette palette, float angle) {
        float radius = 400F;
        float cx = (float) Math.cos(angle), cy = (float) Math.sin(angle), cz = 0F;
        int sunColor = CeroVisuals.mix(palette.accent(), 0xFFD27A, 0.55F);
        int moonColor = 0xBBCFFF;
        ring(v, cx, cy, cz, radius, 0.165F, 0.19F, CeroVisuals.withAlpha(170, sunColor), 40);
        ring(v, cx, cy, cz, radius, 0.232F, 0.244F, CeroVisuals.withAlpha(80, sunColor), 40);
        ring(v, -cx, -cy, -cz, radius, 0.165F, 0.19F, CeroVisuals.withAlpha(125, moonColor), 40);
        ring(v, -cx, -cy, -cz, radius, 0.232F, 0.244F, CeroVisuals.withAlpha(60, moonColor), 40);
    }

    /** Emits a flat annulus in the plane perpendicular to (dirX, dirY, dirZ). */
    private static void ring(VertexConsumer v, float dirX, float dirY, float dirZ, float distance,
                             float inner, float outer, int color, int segments) {
        float len = (float) Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        if (len < 1e-4F) return;
        dirX /= len; dirY /= len; dirZ /= len;
        float len2 = (float) Math.sqrt(dirX * dirX + dirZ * dirZ);
        float ux, uy, uz;
        if (len2 < 1e-4F) { ux = 1F; uy = 0F; uz = 0F; }
        else { ux = -dirZ / len2; uy = 0F; uz = dirX / len2; }
        float wx = dirY * uz - dirZ * uy;
        float wy = dirZ * ux - dirX * uz;
        float wz = dirX * uy - dirY * ux;
        float bx = dirX * distance, by = dirY * distance, bz = dirZ * distance;
        float inR = distance * inner, outR = distance * outer;
        for (int i = 0; i < segments; i++) {
            float a0 = i / (float) segments * (float) (Math.PI * 2.0);
            float a1 = (i + 1) / (float) segments * (float) (Math.PI * 2.0);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float ox0 = ux * c0 + wx * s0, oy0 = uy * c0 + wy * s0, oz0 = uz * c0 + wz * s0;
            float ox1 = ux * c1 + wx * s1, oy1 = uy * c1 + wy * s1, oz1 = uz * c1 + wz * s1;
            quad(v,
                    bx + ox0 * inR, by + oy0 * inR, bz + oz0 * inR, color,
                    bx + ox0 * outR, by + oy0 * outR, bz + oz0 * outR, color,
                    bx + ox1 * outR, by + oy1 * outR, bz + oz1 * outR, color,
                    bx + ox1 * inR, by + oy1 * inR, bz + oz1 * inR, color);
        }
    }

    private static void renderHorizon(VertexConsumer v, CeroVisuals.Palette palette, float angle, float night) {
        float glow = CeroConfig.skyGlow / 100F;
        if (glow <= 0F) return;
        int horizon = palette.horizon();
        float radius = 410F;
        int segments = 64;
        float sunAz = angle;
        float baseAlpha = 135F * glow;
        for (int i = 0; i < segments; i++) {
            float a0 = i / (float) segments * (float) (Math.PI * 2.0);
            float a1 = (i + 1) / (float) segments * (float) (Math.PI * 2.0);
            float am = 0.5F * (a0 + a1);
            float proximity = 0.4F + 0.6F * Math.max(0F, (float) Math.cos(am - sunAz + (float) Math.PI * 0.5));
            proximity = proximity * proximity;
            int bottom = CeroVisuals.withAlpha(Math.min(255, Math.round(baseAlpha * proximity)), horizon);
            int top = CeroVisuals.withAlpha(0, horizon);
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;
            quad(v,
                    x0, -12F, z0, bottom,
                    x1, -12F, z1, bottom,
                    x1, 78F, z1, top,
                    x0, 78F, z0, top);
        }
    }

    // ------------------------------------------------------------------
    // Client tick: weather + ambient particles
    // ------------------------------------------------------------------

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null) return;
        if (CeroConfig.noParticles || client.isPaused()) return;
        boolean lowEnd = CeroConfig.lowEndMode || CeroConfig.reduceParticles;
        float intensity = CeroConfig.weatherIntensity / 100F;
        double px = client.player.getX(), py = client.player.getY(), pz = client.player.getZ();

        int mode = CeroConfig.weatherOverride;
        if (mode >= 3 && CeroConfig.weatherParticles && CeroConfig.weatherCustomParticles && intensity > 0F) {
            int attempts = Math.max(1, Math.round((mode == 8 ? 3F : 7F) * intensity * (lowEnd ? 0.35F : 1F)));
            for (int i = 0; i < attempts; i++) {
                double angle = TICK_RAND.nextDouble() * Math.PI * 2.0;
                double dist = 2.0 + TICK_RAND.nextDouble() * 16.0;
                double x = px + Math.cos(angle) * dist;
                double z = pz + Math.sin(angle) * dist;
                double sx = (TICK_RAND.nextDouble() - 0.5) * 0.12;
                double sz = (TICK_RAND.nextDouble() - 0.5) * 0.12;
                switch (mode) {
                    case 3 -> { // SNOW
                        double y = py + 3.0 + TICK_RAND.nextDouble() * 9.0;
                        world.addParticleClient(ParticleTypes.SNOWFLAKE, x, y, z, sx, -0.07 - TICK_RAND.nextDouble() * 0.08, sz);
                    }
                    case 5 -> { // PETALS
                        double y = py + 3.0 + TICK_RAND.nextDouble() * 9.0;
                        ParticleEffect petal = TICK_RAND.nextBoolean() ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.PALE_OAK_LEAVES;
                        world.addParticleClient(petal, x, y, z, Math.sin(angle) * 0.03, -0.025 - TICK_RAND.nextDouble() * 0.03, Math.cos(angle) * 0.03);
                    }
                    case 6 -> { // ASH
                        double y = py + 3.0 + TICK_RAND.nextDouble() * 9.0;
                        ParticleEffect ash = TICK_RAND.nextInt(3) == 0 ? ParticleTypes.ASH : ParticleTypes.WHITE_ASH;
                        world.addParticleClient(ash, x, y, z, sx * 0.5, -0.04 - TICK_RAND.nextDouble() * 0.04, sz * 0.5);
                    }
                    case 7 -> { // EMBERS
                        double y = py + 0.2 + TICK_RAND.nextDouble() * 2.4;
                        ParticleEffect flame = TICK_RAND.nextInt(3) == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
                        world.addParticleClient(flame, x, y, z, sx * 0.5, 0.025 + TICK_RAND.nextDouble() * 0.06, sz * 0.5);
                    }
                    case 8 -> { // STARFALL
                        double y = py + 11.0 + TICK_RAND.nextDouble() * 10.0;
                        ParticleEffect star = TICK_RAND.nextInt(4) == 0 ? ParticleTypes.GLOW : ParticleTypes.END_ROD;
                        world.addParticleClient(star, x, y, z, sx * 0.25, -0.28 - TICK_RAND.nextDouble() * 0.35, sz * 0.25);
                    }
                    default -> { // 9 = NEON
                        double y = py + 0.5 + TICK_RAND.nextDouble() * 5.0;
                        ParticleEffect spark = switch (TICK_RAND.nextInt(4)) {
                            case 0 -> ParticleTypes.ELECTRIC_SPARK;
                            case 1 -> ParticleTypes.NOTE;
                            case 2 -> ParticleTypes.FIREWORK;
                            default -> ParticleTypes.GLOW;
                        };
                        world.addParticleClient(spark, x, y, z, sx * 0.6, 0.02 + TICK_RAND.nextDouble() * 0.05, sz * 0.6);
                    }
                }
            }
        }

        if (CeroConfig.atmosphere && CeroConfig.ambientMotes && CeroConfig.weatherParticles && mode < 3) {
            if (TICK_RAND.nextFloat() < (lowEnd ? 0.08F : 0.32F)) {
                double angle = TICK_RAND.nextDouble() * Math.PI * 2.0;
                double dist = 3.0 + TICK_RAND.nextDouble() * 9.0;
                double x = px + Math.cos(angle) * dist;
                double z = pz + Math.sin(angle) * dist;
                double y = py + 0.4 + TICK_RAND.nextDouble() * 3.5;
                ParticleEffect mote = ambientMoteFor(TICK_RAND.nextInt(6));
                world.addParticleClient(mote, x, y, z,
                        (TICK_RAND.nextDouble() - 0.5) * 0.03,
                        0.012 + TICK_RAND.nextDouble() * 0.025,
                        (TICK_RAND.nextDouble() - 0.5) * 0.03);
            }
        }
    }

    private static ParticleEffect ambientMoteFor(int pick) {
        return switch (CeroConfig.worldSky) {
            case 2 -> switch (pick % 3) { case 0 -> ParticleTypes.FIREFLY; case 1 -> ParticleTypes.GLOW; default -> ParticleTypes.END_ROD; };
            case 3 -> switch (pick % 3) { case 0 -> ParticleTypes.GLOW; case 1 -> ParticleTypes.CHERRY_LEAVES; default -> ParticleTypes.SOUL_FIRE_FLAME; };
            case 4 -> switch (pick % 3) { case 0 -> ParticleTypes.CHERRY_LEAVES; case 1 -> ParticleTypes.FALLING_SPORE_BLOSSOM; default -> ParticleTypes.END_ROD; };
            case 5 -> switch (pick % 3) { case 0 -> ParticleTypes.SOUL_FIRE_FLAME; case 1 -> ParticleTypes.CRIT; default -> ParticleTypes.FLAME; };
            case 6 -> switch (pick % 3) { case 0 -> ParticleTypes.PORTAL; case 1 -> ParticleTypes.END_ROD; default -> ParticleTypes.GLOW; };
            case 7 -> switch (pick % 5) { case 0 -> ParticleTypes.FIREWORK; case 1 -> ParticleTypes.NOTE; case 2 -> ParticleTypes.END_ROD; case 3 -> ParticleTypes.CHERRY_LEAVES; default -> ParticleTypes.GLOW; };
            case 1 -> switch (pick % 3) { case 0 -> ParticleTypes.END_ROD; case 1 -> ParticleTypes.GLOW; default -> ParticleTypes.FIREFLY; };
            default -> switch (pick % 4) { case 0 -> ParticleTypes.END_ROD; case 1 -> ParticleTypes.GLOW; case 2 -> ParticleTypes.SPORE_BLOSSOM_AIR; default -> ParticleTypes.CHERRY_LEAVES; };
        };
    }
}
