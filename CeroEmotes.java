package gg.cero.client;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Short client-side emote animations for the local player model. */
public final class CeroEmotes {
    private static final long DURATION_NANOS = 3_000_000_000L;
    private static final String[] NAMES = {"WAVE", "CHEER", "DANCE", "HEART"};
    private static final Map<UUID, ActiveEmote> ACTIVE = new ConcurrentHashMap<>();
    private static int nextEmote;
    private static volatile String lastLabel = "READY";

    private CeroEmotes() {}

    public static void playNext() {
        if (!CeroConfig.emotesEnabled) return;
        class_310 client = class_310.method_1551();
        if (client == null || client.field_1724 == null) return;

        int selected = nextEmote;
        nextEmote = (nextEmote + 1) % NAMES.length;
        lastLabel = NAMES[selected];
        ACTIVE.put(client.field_1724.method_5667(), new ActiveEmote(selected, System.nanoTime()));
    }

    public static String currentLabel() {
        return lastLabel;
    }

    private static ActiveEmote activeForEntity(int entityId) {
        if (!CeroConfig.emotesEnabled) return null;
        class_310 client = class_310.method_1551();
        if (client == null || client.field_1687 == null) return null;
        class_1297 entity = client.field_1687.method_8469(entityId);
        if (!(entity instanceof class_1657 player)) return null;

        UUID uuid = player.method_5667();
        ActiveEmote active = ACTIVE.get(uuid);
        if (active == null) return null;
        if (System.nanoTime() - active.startedAt() >= DURATION_NANOS) {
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
        return Math.min(1.0F, (System.nanoTime() - active.startedAt()) / (float) DURATION_NANOS);
    }

    private record ActiveEmote(int id, long startedAt) {}
}
