package gg.cero.network;

import java.util.UUID;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

/** Presence state relayed by a RUBY-enabled server to RUBY clients. */
public record CeroPresencePayload(UUID playerId, boolean present) implements class_8710 {
    public static final class_9154<CeroPresencePayload> ID =
            new class_9154<>(class_2960.method_60655("cero", "presence"));

    public static final class_9139<class_9129, CeroPresencePayload> CODEC =
            new class_9139<>() {
                @Override
                public CeroPresencePayload decode(class_9129 buf) {
                    return new CeroPresencePayload(buf.method_10790(), buf.readBoolean());
                }

                @Override
                public void encode(class_9129 buf, CeroPresencePayload value) {
                    buf.method_10797(value.playerId());
                    buf.method_52964(value.present());
                }
            };

    @Override
    public class_9154<? extends class_8710> method_56479() {
        return ID;
    }
}
