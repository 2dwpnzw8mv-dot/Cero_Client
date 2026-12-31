package gg.cero.client;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;

/** First-person blade visual, slash trails, hit sparks and kill effects. Purely client-side. */
public final class CeroSlashVisuals {
    private static final String[] STYLE_NAMES = {"RUBY", "CRIMSON", "FROST", "VENOM", "GOLD", "VOID"};
    private static final String[] MODEL_NAMES = {"KARAMBIT", "DAGGER", "CLEAVER"};
    private static final int[][] STYLE_COLORS = {
            {0xFF5A0A16, 0xFFFF6B7D, 0xFFFFD9DE},
            {0xFF3A0008, 0xFFD91F3A, 0xFFFF9AA4},
            {0xFF0E3B57, 0xFF9BE8FF, 0xFFE8FAFF},
            {0xFF0D3B12, 0xFF5CFF6B, 0xFFD2FFD6},
            {0xFF4A3305, 0xFFFFD45C, 0xFFFFF3C4},
            {0xFF330508, 0xFFFF444F, 0xFFFFCED1}
    };

    private static float slashTimer;
    private static float slashDuration = 0.3F;
    private static int slashDir = 1;
    private static int combo;
    private static float swingTimer;
    private static float hitFlash;
    private static float killTimer;
    private static float killDuration = 0.9F;
    private static Entity killWatch;
    private static long killWatchNanos;
    private static float killFlash;
    private static long lastTickNanos;
    private static float idleTime;

    private CeroSlashVisuals() {}

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient() && player == client.player) {
                onHit(entity);
            }
            return ActionResult.PASS;
        });
    }

    public static String styleName() { return STYLE_NAMES[Math.floorMod(CeroConfig.knifeStyle, STYLE_NAMES.length)]; }
    public static String modelName() { return MODEL_NAMES[Math.floorMod(CeroConfig.knifeModel, MODEL_NAMES.length)]; }

    private static int[] colors() {
        return STYLE_COLORS[Math.floorMod(CeroConfig.knifeStyle, STYLE_COLORS.length)];
    }

    private static float deltaSeconds() {
        long now = System.nanoTime();
        if (lastTickNanos == 0L) {
            lastTickNanos = now;
            return 0.016F;
        }
        float dt = Math.min(0.1F, Math.max(0.0F, (now - lastTickNanos) / 1_000_000_000.0F));
        lastTickNanos = now;
        return dt;
    }

    public static void onSwing(MinecraftClient client) {
        slashTimer = slashDuration;
        swingTimer = 0.26F;
        slashDir = -slashDir;
        combo++;
    }

    private static void onHit(Entity target) {
        if (!CeroConfig.hitEffects || !CeroConfig.knifeVisuals) return;
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null) return;
        hitFlash = 0.38F;
        if (target == null) return;
        double x = target.getX(), y = target.getBodyY(0.55), z = target.getZ();
        for (int i = 0; i < 5; i++) {
            world.addParticleClient(ParticleTypes.CRIT, x + (Math.random() - 0.5) * 0.7, y + (Math.random() - 0.5) * 0.7,
                    z + (Math.random() - 0.5) * 0.7, (Math.random() - 0.5) * 0.4, Math.random() * 0.3, (Math.random() - 0.5) * 0.4);
        }
        for (int i = 0; i < 4; i++) {
            world.addParticleClient(ParticleTypes.ENCHANTED_HIT, x + (Math.random() - 0.5) * 0.6, y + (Math.random() - 0.5) * 0.6,
                    z + (Math.random() - 0.5) * 0.6, (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
        }
        world.addParticleClient(ParticleTypes.DAMAGE_INDICATOR, x, y + 0.4, z, 0.0, 0.15, 0.0);
        if (target instanceof LivingEntity) {
            killWatch = target;
            killWatchNanos = System.nanoTime();
        }
    }

    private static void triggerKill(ClientWorld world, Entity target) {
        int effect = CeroConfig.killEffect;
        killTimer = killDuration;
        killFlash = 0.5F;
        if (world == null || target == null || effect <= 0 || CeroConfig.noParticles) return;
        double x = target.getX(), y = target.getBodyY(0.6), z = target.getZ();
        switch (effect) {
            case 1 -> { // NOVA
                for (int i = 0; i < 16; i++) {
                    double a = i / 16.0 * Math.PI * 2.0;
                    world.addParticleClient(ParticleTypes.END_ROD, x, y, z, Math.cos(a) * 0.35, 0.18 + (i % 3) * 0.07, Math.sin(a) * 0.35);
                }
                for (int i = 0; i < 10; i++) {
                    world.addParticleClient(ParticleTypes.GLOW, x + (Math.random() - 0.5), y + (Math.random() - 0.5), z + (Math.random() - 0.5),
                            (Math.random() - 0.5) * 0.3, 0.1 + Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
                }
            }
            case 2 -> { // BLOOM
                for (int i = 0; i < 12; i++) {
                    world.addParticleClient(ParticleTypes.HEART, x + (Math.random() - 0.5) * 1.4, y + Math.random() * 1.2, z + (Math.random() - 0.5) * 1.4,
                            0.0, 0.12 + Math.random() * 0.1, 0.0);
                }
                for (int i = 0; i < 18; i++) {
                    world.addParticleClient(ParticleTypes.CHERRY_LEAVES, x, y, z,
                            (Math.random() - 0.5) * 0.8, 0.15 + Math.random() * 0.35, (Math.random() - 0.5) * 0.8);
                }
            }
            case 3 -> { // RIFT
                for (int i = 0; i < 18; i++) {
                    double a = i / 18.0 * Math.PI * 2.0;
                    world.addParticleClient(i % 2 == 0 ? ParticleTypes.PORTAL : ParticleTypes.SOUL,
                            x + Math.cos(a) * 0.5, y + Math.random() * 0.8, z + Math.sin(a) * 0.5,
                            -Math.cos(a) * 0.25, 0.1, -Math.sin(a) * 0.25);
                }
            }
            default -> { }
        }
    }

    public static void tick(MinecraftClient client) {
        float dt = deltaSeconds();
        idleTime += dt;
        if (slashTimer > 0F) slashTimer = Math.max(0F, slashTimer - dt);
        if (swingTimer > 0F) swingTimer = Math.max(0F, swingTimer - dt);
        if (hitFlash > 0F) hitFlash = Math.max(0F, hitFlash - dt);
        if (killFlash > 0F) killFlash = Math.max(0F, killFlash - dt);
        if (killTimer > 0F) killTimer = Math.max(0F, killTimer - dt);
        if (killWatch != null) {
            boolean expired = (System.nanoTime() - killWatchNanos) > 3_000_000_000L;
            if (killWatch.isRemoved() || (killWatch instanceof LivingEntity le && !le.isAlive())) {
                triggerKill(client.world, killWatch);
                killWatch = null;
            } else if (expired) {
                killWatch = null;
            }
        }
    }

    public static int[] styleColors() { return colors(); }
    public static float swingPhase() { return swingTimer > 0F ? 1F - swingTimer / 0.26F : 1F; }
    public static float idleSeconds() { return (System.nanoTime() % 3_600_000_000_000L) / 1.0e9F; }

    public static boolean holdingBlade(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS) || stack.getItem() instanceof AxeItem || stack.getItem() instanceof TridentItem;
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (client.player == null || client.options.hudHidden) return;
        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();
        int cx = w / 2, cy = h / 2;
        int[] colors = colors();
        int accent = colors[2];

        if (CeroConfig.hitEffects && hitFlash > 0F) {
            drawHitRing(context, cx, cy, 1.0F - hitFlash / 0.38F, accent);
        }
        if (CeroConfig.killEffect > 0 && killTimer > 0F) {
            drawKillRing(context, cx, cy, 1.0F - killTimer / killDuration, accent);
        }
        if (CeroConfig.swingTrailScreen && slashTimer > 0F && CeroConfig.slashTrails) {
            drawSlashArc(context, cx, cy, 1.0F - slashTimer / slashDuration, accent, colors[1]);
        }
        // The 3D knife replaces the old flat blade overlay.
    }

    private static void drawHitRing(DrawContext context, int cx, int cy, float p, int color) {
        float alpha = 1.0F - p;
        int argb = (Math.round(alpha * 220F) << 24) | (color & 0xFFFFFF);
        int radius = Math.round(8F + p * 26F);
        int thickness = Math.max(1, Math.round(3F * (1.0F - p) + 1F));
        int count = 12;
        Matrix3x2fStack m = context.getMatrices();
        for (int i = 0; i < count; i++) {
            float angle = i / (float) count * (float) (Math.PI * 2.0);
            float px = (float) Math.cos(angle) * radius;
            float py = (float) Math.sin(angle) * radius;
            m.pushMatrix();
            m.translate(cx + px, cy + py);
            m.rotate(angle);
            context.fill(-thickness, -thickness * 2, thickness, thickness * 2, argb);
            m.popMatrix();
        }
    }

    private static void drawKillRing(DrawContext context, int cx, int cy, float p, int color) {
        float alpha = 1.0F - p;
        int argb = Math.round(alpha * 235F) << 24 | (color & 0xFFFFFF);
        int white = Math.round(alpha * 235F) << 24 | 0xFFFFFF;
        int radius = Math.round(34F + p * 120F);
        int thickness = Math.max(2, Math.round(6F * (1.0F - p) + 1F));
        int count = 36;
        Matrix3x2fStack m = context.getMatrices();
        for (int i = 0; i < count; i++) {
            if (i % 3 == 0) continue;
            float angle = i / (float) count * (float) (Math.PI * 2.0) + p * 1.4F;
            float px = (float) Math.cos(angle) * radius;
            float py = (float) Math.sin(angle) * radius;
            m.pushMatrix();
            m.translate(cx + px, cy + py);
            m.rotate(angle);
            context.fill(-thickness * 2, -thickness, thickness * 2, thickness, i % 3 == 1 ? argb : white);
            m.popMatrix();
        }
        if (CeroConfig.killEffect >= 1) {
            int textColor = Math.round(alpha * 255F) << 24 | 0xFFFFFF;
            String label = "ELIMINATED";
            context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, cx, Math.round(cy - 34F - p * 14F), textColor);
        }
    }

    private static void drawSlashArc(DrawContext context, int cx, int cy, float p, int accent, int bright) {
        float eased = 1.0F - (1.0F - p) * (1.0F - p);
        float alpha = MathHelper.clamp(1.0F - p * p, 0F, 1F);
        int a = Math.round(alpha * 190F);
        int c = (a << 24) | (accent & 0xFFFFFF);
        int c2 = (Math.round(alpha * 235F) << 24) | (bright & 0xFFFFFF);
        int radius = Math.round(72F + eased * 30F);
        int quads = 22;
        float span = 1.25F;
        float start = (slashDir > 0 ? -span * 0.62F : -(float) Math.PI + span * 0.62F) + (slashDir > 0 ? eased : -eased) * 0.45F;
        Matrix3x2fStack m = context.getMatrices();
        for (int i = 0; i < quads; i++) {
            float t = i / (float) (quads - 1);
            float angle = start + (slashDir > 0 ? t : -t) * span;
            float thickness = (10F * MathHelper.sin(t * (float) Math.PI) + 1.5F) * (1.0F - p * 0.55F);
            float px = (float) Math.cos(angle) * radius * 1.85F;
            float py = (float) Math.sin(angle) * radius * 1.1F;
            m.pushMatrix();
            m.translate(cx + px * 0.55F, cy + py * 0.55F);
            m.rotate(angle);
            context.fill(Math.round(radius * 0.25F), Math.round(-thickness * 0.5F), Math.round(radius * 0.25F + radius * 0.55F), Math.round(thickness * 0.5F), i > quads - 6 ? c2 : c);
            m.popMatrix();
        }
    }

    private static void drawBlade(DrawContext context, int w, int h, MinecraftClient client, int[] colors) {
        int base = colors[0], tip = colors[1], edge = colors[2];
        int model = Math.floorMod(CeroConfig.knifeModel, 3);
        float swingP = swingTimer > 0F ? 1.0F - swingTimer / 0.26F : 1.0F;
        boolean swinging = swingTimer > 0F;
        float swingEase = swinging ? (float) Math.sin(swingP * Math.PI) : 0F;
        float sway = CeroConfig.uiAnimations ? MathHelper.sin(idleTime * 1.7F) * 2.1F : 0F;
        float bob = CeroConfig.uiAnimations ? MathHelper.sin(idleTime * 2.3F) * 3.0F : 0F;
        float angle = -24F + sway + (swinging ? MathHelper.lerp(swingEase, 0F, 54F) * (slashDir > 0 ? 1F : 0.35F) : 0F);
        float offsetX = swinging ? -MathHelper.lerp(swingEase, 0F, 26F) : 0F;
        float offsetY = swinging ? MathHelper.lerp(swingEase, 0F, 16F) : 0F;

        int anchorX = w - 74 + Math.round(offsetX);
        int anchorY = h - 46 + Math.round(bob + offsetY);
        boolean glow = CeroConfig.hudGlow;

        Matrix3x2fStack m = context.getMatrices();
        m.pushMatrix();
        m.translate(anchorX, anchorY);
        m.rotate((float) Math.toRadians(angle));

        int bladeLen, baseHalf, curve;
        switch (model) {
            case 1 -> { bladeLen = 132; baseHalf = 7; curve = 0; }   // DAGGER
            case 2 -> { bladeLen = 112; baseHalf = 13; curve = 0; }  // CLEAVER
            default -> { bladeLen = 108; baseHalf = 7; curve = 26; } // KARAMBIT
        }

        // Halo behind the blade when glow is enabled.
        if (glow) {
            m.pushMatrix();
            m.translate(0, -30);
            for (int i = 0; i < 10; i++) {
                int y0 = -i * (bladeLen / 10);
                int y1 = y0 - (bladeLen / 10);
                int w0 = baseHalf + 7 - (int) (i * (model == 2 ? 1.05F : 0.62F));
                int w1 = baseHalf + 7 - (int) ((i + 1) * (model == 2 ? 1.05F : 0.62F));
                int shift0 = curveShift(i, model, curve), shift1 = curveShift(i + 1, model, curve);
                int halo = (38 - i * 2) << 24 | (tip & 0xFFFFFF);
                context.fill(-w0 + shift0, y0 - 1, w0 + shift0, y0 + 1, halo);
                if (w1 > 0) context.fill(-w1 + shift1, y1, w1 + shift1, y1 + 1, halo);
                context.fill(-w0 + shift0, y0, w0 + shift0, y1, (22 - i) << 24 | (tip & 0xFFFFFF));
            }
            m.popMatrix();
        }

        // Handle.
        int handleLen = model == 1 ? 28 : 34;
        for (int i = 0; i < handleLen; i += 2) {
            int shade = 0xFF1A1415 + ((i / 2) % 2 == 0 ? 0x000000 : 0x000606);
            context.fill(-5, i, 5, i + 2, 0xFF1A1415);
            if ((i / 4) % 2 == 0) context.fill(-5, i, 5, i + 2, 0xFF2A2121);
        }
        context.fill(-7, handleLen - 2, 7, handleLen + 3, edge);
        // Pommel.
        context.fill(-6, handleLen, 6, handleLen + 2, base);
        if (model == 1) {
            context.fill(-7, handleLen - 3, 7, handleLen - 1, 0xFF3A2F2A);
        }

        // Guard.
        if (model == 1) {
            context.fill(-14, -handleLen - 4, 14, -handleLen, edge);
            context.fill(-2, -handleLen - 8, 2, -handleLen, base);
        } else if (model == 2) {
            context.fill(-14, -handleLen - 6, 18, -handleLen, 0xFF2A2A30);
            context.fill(-14, -handleLen - 1, 18, -handleLen, edge);
        } else {
            context.fill(-10, -handleLen - 4, 12, -handleLen, 0xFF2B2B33);
            context.fill(-10, -handleLen - 1, 12, -handleLen, edge);
            context.fill(-4, -handleLen - 3, 4, -handleLen - 1, tip);
        }

        // Blade: stacked strips (drawn from base to tip).
        int strips = 14;
        int bladeStart = -handleLen - (model == 1 ? 4 : 6);
        for (int i = 0; i < strips; i++) {
            float t0 = i / (float) strips;
            float t1 = (i + 1) / (float) strips;
            int y0 = bladeStart - Math.round(t0 * bladeLen);
            int y1 = bladeStart - Math.round(t1 * bladeLen);
            int shift0 = curveShift(i, model, curve);
            int shift1 = curveShift(i + 1, model, curve);

            int w0, w1;
            if (model == 2) {
                w0 = Math.round(baseHalf * (1.0F - Math.max(0F, t0 - 0.72F) * 3.2F));
                w1 = Math.round(baseHalf * (1.0F - Math.max(0F, t1 - 0.72F) * 3.2F));
            } else if (model == 1) {
                w0 = Math.round(baseHalf * (1.0F - t0 * t0 * 0.92F));
                w1 = Math.round(baseHalf * (1.0F - t1 * t1 * 0.92F));
            } else {
                w0 = Math.round(baseHalf * (1.0F - (float) Math.pow(t0, 1.6)));
                w1 = Math.round(baseHalf * (1.0F - (float) Math.pow(t1, 1.6)));
            }
            if (w0 < 1) w0 = 1;
            if (w1 < 1) w1 = 1;
            int fill = CeroVisuals.mixArgb(base, tip, 0.15F + t0 * 0.85F) | 0xFF000000;
            context.fill(-w0 + shift0, y1, w0 + shift0, y0, fill);
            if (w1 > w0) context.fill(-w1 + shift1, y1, w1 + shift1, y0, fill);
            // Bright cutting edge on the right side.
            context.fill(w0 + shift0 - 1, y1, w0 + shift0, y0, edge);
            if (i > 0 && i < strips - 2) {
                // Fuller line.
                context.fill(shift0 - 1, y1, shift0 + 1, y0, CeroVisuals.mixArgb(base, 0xFF000000, 0.35F) | 0xFF000000);
            }
        }
        // Tip accent.
        int tipShift = curveShift(strips, model, curve);
        int tipY = bladeStart - bladeLen;
        context.fill(tipShift - 2, tipY - 2, tipShift + 2, tipY + 2, edge);
        if (model == 2) {
            // Cleaver notch + bright spine.
            context.fill(10, bladeStart - 8, 12, bladeStart - 1, 0xFF1C1C22);
            context.fill(12, bladeStart - 6, 13, bladeStart - 1, edge);
        }
        m.popMatrix();
    }

    private static int curveShift(int strip, int model, int curve) {
        if (model != 0) return 0;
        float t = Math.min(1.0F, strip / 14.0F);
        return Math.round(t * t * curve);
    }
}
