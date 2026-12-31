package gg.cero.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Client-side emote animations for the local player model, with optional particles. */
public final class CeroEmotes {
    public static final String[] NAMES = {
            "WAVE", "CHEER", "DANCE", "HEART", "SALUTE", "BOW", "FLOSS", "SHRUG",
            "POINT", "FLEX", "SPIN", "T-POSE", "THINK", "CRY", "LAUGH", "DAB",
            "JACKS", "ZOMBIE", "CLAP", "HEADBANG",
            "KICK", "ROBOT", "SWIM", "GUITAR", "SQUATS", "HELI",
            "BACKFLIP", "CARTWHEEL"
    };
    private static final float[] DURATION_SECONDS = {
            3.0F, 3.0F, 4.0F, 3.5F, 2.6F, 2.8F, 3.6F, 2.4F,
            2.6F, 2.8F, 3.4F, 3.0F, 3.2F, 3.0F, 3.0F, 2.8F,
            3.6F, 4.0F, 3.0F, 3.6F,
            2.4F, 4.0F, 3.6F, 4.0F, 3.6F, 3.0F,
            1.6F, 2.0F
    };
    private static final Map<UUID, ActiveEmote> ACTIVE = new ConcurrentHashMap<>();
    private static int nextEmote;
    private static int particleTick;
    private static Perspective previousView;
    private static volatile String lastLabel = "READY";

    private CeroEmotes() {}

    public static int count() {
        return NAMES.length;
    }

    public static String name(int index) {
        return NAMES[Math.floorMod(index, NAMES.length)];
    }

    public static float durationSeconds(int index) {
        return DURATION_SECONDS[Math.floorMod(index, DURATION_SECONDS.length)];
    }

    public static void playNext() {
        if (!CeroConfig.emotesEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        int selected = nextEmote;
        nextEmote = (nextEmote + 1) % NAMES.length;
        play(selected);
    }

    public static void playSelected() {
        play(CeroConfig.emoteIndex);
    }

    public static boolean play(int index) {
        if (!CeroConfig.emotesEnabled) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return false;
        int selected = Math.floorMod(index, NAMES.length);
        CeroConfig.emoteIndex = selected;
        lastLabel = NAMES[selected];
        float seconds = DURATION_SECONDS[selected];
        ACTIVE.put(client.player.getUuid(), new ActiveEmote(selected, System.nanoTime(), (long) (seconds * 1_000_000_000.0)));
        spawnBurst(client, selected, 1);
        CeroBadges.sendEmote(selected);
        System.out.println("[RUBY] emote started: " + NAMES[selected]);
        client.player.sendMessage(net.minecraft.text.Text.literal("Emote: " + NAMES[selected]), true);
        return true;
    }

    /** Another RUBY player started an emote. */
    public static void remote(UUID id, int index) {
        if (index < 0 || index >= NAMES.length) return;
        ACTIVE.put(id, new ActiveEmote(index, System.nanoTime(), (long) (DURATION_SECONDS[index] * 1_000_000_000.0)));
    }

    public static void stop() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player != null) ACTIVE.remove(client.player.getUuid());
        lastLabel = "READY";
    }

    public static String currentLabel() {
        return lastLabel;
    }

    /** Periodic emote particles, called from the client tick. */
    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        // You can't see your own emote in first person, so switch view while it plays.
        boolean playing = activeForEntity(client.player.getId()) != null;
        if (playing && previousView == null && client.options.getPerspective() == Perspective.FIRST_PERSON) {
            previousView = client.options.getPerspective();
            client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        } else if (!playing && previousView != null && !CeroClient.freelookActive) {
            client.options.setPerspective(previousView);
            previousView = null;
        }
        if (!CeroConfig.emotesEnabled || !CeroConfig.emoteParticles) return;
        if (CeroConfig.noParticles) return;
        ActiveEmote active = activeForEntity(client.player.getId());
        if (active == null) return;
        if ((particleTick++ % 6) != 0) return;
        spawnBurst(client, active.id(), 0);
    }

    private static void spawnBurst(MinecraftClient client, int emote, int kind) {
        if (!CeroConfig.emoteParticles || CeroConfig.noParticles || client.player == null || client.world == null) return;
        ClientWorld world = client.world;
        PlayerEntity p = client.player;
        double x = p.getX(), y = p.getBodyY(0.9), z = p.getZ();
        ParticleEffect effect = particleForEmote(emote);
        if (effect == null) return;
        int count = kind == 1 ? 12 : 2;
        for (int i = 0; i < count; i++) {
            double a = (i + (kind == 1 ? 0 : particleTick * 0.37)) / count * Math.PI * 2.0;
            double radius = 0.25 + 0.35 * ((i % 3) / 2.0);
            double vx = Math.cos(a) * 0.04;
            double vz = Math.sin(a) * 0.04;
            double vy = 0.05 + 0.03 * (i % 3);
            if (emote == 10) { // SPIN swirl
                vx = Math.cos(a) * 0.12;
                vz = Math.sin(a) * 0.12;
            }
            world.addParticleClient(effect, x + Math.cos(a) * radius, y + (i % 4) * 0.22, z + Math.sin(a) * radius, vx, vy, vz);
        }
    }

    private static ParticleEffect particleForEmote(int emote) {
        return switch (emote) {
            case 3 -> ParticleTypes.HEART;
            case 2, 14 -> ParticleTypes.NOTE;
            case 1 -> ParticleTypes.HAPPY_VILLAGER;
            case 9 -> ParticleTypes.CRIT;
            case 10 -> ParticleTypes.END_ROD;
            case 12 -> ParticleTypes.ENCHANT;
            case 13 -> ParticleTypes.CLOUD;
            case 15 -> ParticleTypes.POOF;
            case 0 -> ParticleTypes.GLOW;
            default -> ParticleTypes.ENCHANTED_HIT;
        };
    }

    private static ActiveEmote activeForEntity(int entityId) {
        if (!CeroConfig.emotesEnabled) return null;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return null;
        Entity entity = client.world.getEntityById(entityId);
        if (!(entity instanceof PlayerEntity player)) return null;

        UUID uuid = player.getUuid();
        ActiveEmote active = ACTIVE.get(uuid);
        if (active == null) return null;
        if (System.nanoTime() - active.startedAt() >= active.durationNanos()) {
            ACTIVE.remove(uuid, active);
            return null;
        }
        return active;
    }

    public static int emoteForEntity(int entityId) {
        ActiveEmote active = activeForEntity(entityId);
        return active == null ? -1 : active.id();
    }

    public static float progressForEntity(int entityId) {
        ActiveEmote active = activeForEntity(entityId);
        if (active == null) return 0.0F;
        return Math.min(1.0F, (System.nanoTime() - active.startedAt()) / (float) active.durationNanos());
    }

    private record ActiveEmote(int id, long startedAt, long durationNanos) {}
}
