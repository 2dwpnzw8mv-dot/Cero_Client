package gg.cero.server;

import gg.cero.network.CeroNetwork;
import gg.cero.network.CeroPresencePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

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
            UUID senderId = context.player().getUuid();
            if (RUBY_PLAYERS.add(senderId)) {
                broadcast(context.server(), new CeroPresencePayload(senderId, true));
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity joiningPlayer = handler.player;
            if (!ServerPlayNetworking.canSend(joiningPlayer, CeroPresencePayload.ID)) return;
            for (UUID rubyPlayer : RUBY_PLAYERS) {
                ServerPlayNetworking.send(joiningPlayer, new CeroPresencePayload(rubyPlayer, true));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID leavingId = handler.player.getUuid();
            if (RUBY_PLAYERS.remove(leavingId)) {
                broadcast(server, new CeroPresencePayload(leavingId, false));
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RUBY_PLAYERS.clear());
    }

    private static void broadcast(MinecraftServer server, CeroPresencePayload payload) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (ServerPlayNetworking.canSend(player, CeroPresencePayload.ID)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
