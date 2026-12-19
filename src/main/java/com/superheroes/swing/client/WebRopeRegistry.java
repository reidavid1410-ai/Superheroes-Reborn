package com.superheroes.swing.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.math.Vec3d;

public final class WebRopeRegistry {
   private static final Map<UUID, Rope> ROPES = new ConcurrentHashMap<>();

   private WebRopeRegistry() {
   }

   public record Rope(Vec3d anchor, double length) {
   }

   public static void put(UUID playerId, Vec3d anchor, double length) {
      ROPES.put(playerId, new Rope(anchor, length));
   }

   public static void remove(UUID playerId) {
      ROPES.remove(playerId);
   }

   public static void clear() {
      ROPES.clear();
   }

   public static boolean isEmpty() {
      return ROPES.isEmpty();
   }

   public static Map<UUID, Rope> entries() {
      return ROPES;
   }
}
