package gg.cero.client;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Finds which players on this server also run RUBY. */
public final class CeroBadges {
    private static volatile HttpClient http;

    /** Create the HTTP client only when badge polling is actually configured and needed. */
    private static HttpClient http() {
        HttpClient current = http;
        if (current != null) return current;
        synchronized (CeroBadges.class) {
            if (http == null) http = HttpClient.newHttpClient();
            return http;
        }
    }
    private static volatile Set<UUID> users = Set.of();
    private static int ticks;

    private CeroBadges() {}

    public static boolean has(UUID id) { return CeroConfig.badges && users.contains(id); }

    public static void register() {
        if (CeroConfig.badgeServer.isBlank()) return;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!CeroConfig.badges || client.getNetworkHandler() == null) { users = Set.of(); ticks = 0; return; }
            if (ticks++ % 600 != 100) return; // 5 seconds after joining, then every 30
            UUID self = client.getSession().getUuidOrNull();
            if (self == null) return;
            List<String> see = new ArrayList<>();
            for (UUID id : client.getNetworkHandler().getPlayerUuids()) {
                if (!id.equals(self)) see.add(id.toString());
            }
            HttpRequest request = HttpRequest.newBuilder(URI.create(CeroConfig.badgeServer.replaceAll("/+$", "") + "/ping"))
                    .header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(Map.of("uuid", self.toString(), "see", see))))
                    .build();
            http().sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
                if (response.statusCode() != 200) return;
                Set<UUID> found = new HashSet<>();
                JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("users")
                        .forEach(e -> found.add(UUID.fromString(e.getAsString())));
                users = found;
            }).exceptionally(error -> null);
        });
    }
}
