package gg.cero.client;

import gg.cero.network.CeroNetwork;
import gg.cero.network.CeroPresencePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_310;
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
                if (client.field_1724 != null && ClientPlayNetworking.canSend(CeroPresencePayload.ID)) {
                    ClientPlayNetworking.send(new CeroPresencePayload(client.field_1724.method_5667(), true));
                }
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> RUBY_PLAYERS.clear());
        initialized = true;
    }

    public static boolean isRuby(UUID playerId) {
        if (!CeroConfig.badges || playerId == null) return false;
        class_310 client = class_310.method_1551();
        if (client.field_1724 != null && client.field_1724.method_5667().equals(playerId)) return false;
        return RUBY_PLAYERS.contains(playerId);
    }
}
