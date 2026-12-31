package gg.cero.client;

import gg.cero.network.CeroNetwork;
import gg.cero.network.CeroPresencePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Client-side cache of players confirmed by a RUBY-enabled server. */
public final class CeroPresence {
    private static final Set<UUID> RUBY_PLAYERS = ConcurrentHashMap.newKeySet();
    private static boolean initialized;

    private CeroPresence() {}

    public static synchronized void initialize() {
        if (initialized) return;
        CeroNetwork.registerPayloads();

        ClientPlayNetworking.registerGlobalReceiver(CeroPresencePayload.ID, (payload, context) -> {
            if (payload.present()) RUBY_PLAYERS.add(payload.playerId());
            else RUBY_PLAYERS.remove(payload.playerId());
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            RUBY_PLAYERS.clear();
            client.execute(() -> {
                if (client.player != null && ClientPlayNetworking.canSend(CeroPresencePayload.ID)) {
                    ClientPlayNetworking.send(new CeroPresencePayload(client.player.getUuid(), true));
                }
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> RUBY_PLAYERS.clear());
        initialized = true;
    }

    public static boolean isRuby(UUID playerId) {
        if (!CeroConfig.badges || playerId == null) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.getUuid().equals(playerId)) return false;
        return RUBY_PLAYERS.contains(playerId) || CeroBadges.has(playerId);
    }
}
