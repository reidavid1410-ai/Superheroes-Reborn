
package com.superheroes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EquipmentVisuals {

    private static final Map<UUID, Boolean> REACTORS =
            new ConcurrentHashMap<>();

    private static final Map<UUID, Boolean> WEB_SHOOTERS =
            new ConcurrentHashMap<>();

    public static void update(
            UUID playerId,
            boolean reactor,
            boolean webShooters
    ) {
        REACTORS.put(playerId, reactor);
        WEB_SHOOTERS.put(playerId, webShooters);
    }

    public static boolean hasArcReactor(UUID playerId) {
        return REACTORS.getOrDefault(playerId, false);
    }

    public static boolean hasWebShooters(UUID playerId) {
        return WEB_SHOOTERS.getOrDefault(playerId, false);
    }

    public static void remove(UUID playerId) {
        REACTORS.remove(playerId);
        WEB_SHOOTERS.remove(playerId);
    }
}
