package gg.cero.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.*;
import java.util.concurrent.*;

/** Finds other RUBY players in your tab list and what they are wearing. */
public final class CeroBadges {
    private static final String HOST = "broker.hivemq.com";
    private static final String ROOT = "rubyclient/v1/";
    private record Seen(int[] look, long at) {}
    private static final Map<UUID, Seen> SEEN = new ConcurrentHashMap<>();
    private static final Set<UUID> WATCHED = ConcurrentHashMap.newKeySet();
    private static final ExecutorService NET = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ruby-badges");
        t.setDaemon(true);
        return t;
    });
    private static volatile CeroRelay relay;
    private static int ticks;
    private static boolean announced;

    private CeroBadges() {}

    public static boolean has(UUID id) { return look(id) != null; }

    /** head, face, back, extra, colour, wings. Null when the player is not seen using RUBY. */
    public static int[] look(UUID id) {
        if (!CeroConfig.badges) return null;
        Seen s = SEEN.get(id);
        return s == null || System.currentTimeMillis() - s.at() > 35_000 ? null : s.look();
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(CeroBadges::tick);
    }

    private static void tick(MinecraftClient client) {
        // Only on multiplayer servers.
        if (!CeroConfig.badges || client.player == null || client.getNetworkHandler() == null || client.isInSingleplayer()) {
            if (relay != null) {
                relay.close();
                relay = null;
                SEEN.clear();
            }
            ticks = 0;
            return;
        }
        if (++ticks % 60 != 20) return; // every 3 seconds
        if (!announced) {
            announced = true;
            client.player.sendMessage(Text.literal("[RUBY] Badges are on: your player ID and cosmetics are shared "
                    + "through a public relay. Turn off in Right Shift > EXTRA."), false);
        }
        UUID self = client.player.getUuid();
        List<UUID> players = new ArrayList<>();
        for (UUID id : client.getNetworkHandler().getPlayerUuids()) {
            if (!id.equals(self) && players.size() < 250) players.add(id);
        }
        String look = CeroConfig.headCosmetic + "," + CeroConfig.faceCosmetic + "," + CeroConfig.backCosmetic + ","
                + CeroConfig.extraCosmetic + "," + CeroConfig.cosmeticColor + "," + (CeroConfig.showWings ? 1 : 0);
        boolean publish = ticks % 120 == 20;
        NET.execute(() -> {
            try {
                boolean fresh = relay == null || !relay.alive();
                if (fresh) {
                    WATCHED.clear();
                    relay = new CeroRelay(HOST, 1883, "ruby" + UUID.randomUUID().toString().substring(0, 16), CeroBadges::receive);
                }
                for (UUID id : players) {
                    if (WATCHED.add(id)) {
                        relay.subscribe(ROOT + id);
                        relay.subscribe(ROOT + id + "/e");
                    }
                }
                if (fresh || publish) relay.publish(ROOT + self, look);
                else relay.ping();
            } catch (Exception e) {
                System.out.println("[RUBY] badge relay unavailable: " + e.getMessage());
                if (relay != null) relay.close();
                relay = null;
            }
        });
    }

    static void sendEmote(int index) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!CeroConfig.badges || client.player == null || client.isInSingleplayer()) return;
        String topic = ROOT + client.player.getUuid() + "/e";
        NET.execute(() -> {
            try {
                if (relay != null && relay.alive()) relay.publish(topic, Integer.toString(index));
            } catch (java.io.IOException ignored) {}
        });
    }

    private static void receive(String topic, String message) {
        try {
            if (topic.endsWith("/e")) {
                CeroEmotes.remote(UUID.fromString(topic.substring(ROOT.length(), topic.length() - 2)), Integer.parseInt(message));
                return;
            }
            UUID id = UUID.fromString(topic.substring(ROOT.length()));
            String[] parts = message.split(",");
            if (parts.length != 6) return;
            int[] look = new int[6];
            for (int i = 0; i < 6; i++) look[i] = Integer.parseInt(parts[i]);
            if (SEEN.put(id, new Seen(look, System.currentTimeMillis())) == null) {
                System.out.println("[RUBY] found another RUBY player: " + id);
            }
        } catch (RuntimeException ignored) {}
    }
}
