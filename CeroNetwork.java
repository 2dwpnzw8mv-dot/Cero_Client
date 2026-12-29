package gg.cero.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Shared payload registration for the physical client and logical server. */
public final class CeroNetwork {
    private static boolean registered;

    private CeroNetwork() {}

    public static synchronized void registerPayloads() {
        if (registered) return;
        PayloadTypeRegistry.playC2S().register(CeroPresencePayload.ID, CeroPresencePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CeroPresencePayload.ID, CeroPresencePayload.CODEC);
        registered = true;
    }
}
