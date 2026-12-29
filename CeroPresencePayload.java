package gg.cero.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

/** Presence state relayed by a RUBY-enabled server to RUBY clients. */
public record CeroPresencePayload(UUID playerId, boolean present) implements CustomPayload {
    public static final Id<CeroPresencePayload> ID =
            new Id<>(Identifier.of("cero", "presence"));

    public static final PacketCodec<RegistryByteBuf, CeroPresencePayload> CODEC =
            new PacketCodec<>() {
                @Override
                public CeroPresencePayload decode(RegistryByteBuf buf) {
                    return new CeroPresencePayload(buf.readUuid(), buf.readBoolean());
                }

                @Override
                public void encode(RegistryByteBuf buf, CeroPresencePayload value) {
                    buf.writeUuid(value.playerId());
                    buf.writeBoolean(value.present());
                }
            };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
