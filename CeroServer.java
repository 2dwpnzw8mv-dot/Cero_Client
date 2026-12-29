package gg.cero.server;

import gg.cero.network.CeroNetwork;
import gg.cero.network.CeroPresencePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Optional server-side relay. Install RUBY on the server to let RUBY clients
 * identify one another without guessing based on client-side information.
 */
public final class CeroServer implements ModInitializer {
    private static final Set<UUID> RUBY_PLAYERS = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitialize() {
        CeroNetwork.registerPayloads();

        ServerPlayNetworking.registerGlobalReceiver(CeroPresencePayload.ID, (payload, context) -> {
            UUID senderId = context.player().method_5667();
            if (RUBY_PLAYERS.add(senderId)) {
                broadcast(context.server(), new CeroPresencePayload(senderId, true));
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            class_3222 joiningPlayer = handler.field_14140;
            if (!ServerPlayNetworking.canSend(joiningPlayer, CeroPresencePayload.ID)) return;
            for (UUID rubyPlayer : RUBY_PLAYERS) {
                ServerPlayNetworking.send(joiningPlayer, new CeroPresencePayload(rubyPlayer, true));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID leavingId = handler.field_14140.method_5667();
            if (RUBY_PLAYERS.remove(leavingId)) {
                broadcast(server, new CeroPresencePayload(leavingId, false));
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RUBY_PLAYERS.clear());
    }

    private static void broadcast(MinecraftServer server, CeroPresencePayload payload) {
        for (class_3222 player : server.method_3760().method_14571()) {
            if (ServerPlayNetworking.canSend(player, CeroPresencePayload.ID)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
