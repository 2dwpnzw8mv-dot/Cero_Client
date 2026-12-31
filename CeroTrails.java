package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Particle cosmetics around your own player. Only you see them. */
public final class CeroTrails {
    public static final String[] TRAILS = {"OFF", "FLAME", "HEARTS", "SPARKS", "SNOW"};
    public static final String[] AURAS = {"OFF", "FIRE RING", "STAR RING", "NOTES"};
    private static int ticks;
    private static double lastX, lastZ;

    private CeroTrails() {}

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.isPaused()) return;
        ticks++;
        double x = client.player.getX(), y = client.player.getY(), z = client.player.getZ();
        boolean moved = (x - lastX) * (x - lastX) + (z - lastZ) * (z - lastZ) > 0.004;
        lastX = x;
        lastZ = z;
        if (CeroConfig.noParticles) return;
        if (CeroConfig.trailFx != 0 && moved && ticks % 2 == 0) {
            ParticleEffect trail = switch (CeroConfig.trailFx) {
                case 1 -> ParticleTypes.FLAME;
                case 2 -> ParticleTypes.HEART;
                case 3 -> ParticleTypes.CRIT;
                default -> ParticleTypes.SNOWFLAKE;
            };
            client.world.addParticleClient(trail, x, y + 0.1, z, 0.0, 0.01, 0.0);
        }
        // The ring would block your view in first person.
        if (CeroConfig.auraFx != 0 && ticks % 3 == 0 && client.options.getPerspective() != Perspective.FIRST_PERSON) {
            ParticleEffect aura = switch (CeroConfig.auraFx) {
                case 1 -> ParticleTypes.FLAME;
                case 2 -> ParticleTypes.END_ROD;
                default -> ParticleTypes.NOTE;
            };
            double angle = ticks * 0.21;
            for (int i = 0; i < 2; i++) {
                double p = angle + i * Math.PI;
                client.world.addParticleClient(aura, x + Math.cos(p) * 0.9, y + 0.25, z + Math.sin(p) * 0.9, 0.0, 0.005, 0.0);
            }
        }
    }
}
