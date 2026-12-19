package com.superheroes.swing;

import com.superheroes.EquipmentNetworking;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class WebSwingServer {
    private static final Map<UUID, ServerSwing> SWINGS = new ConcurrentHashMap<>();

    private WebSwingServer() {
    }

    private static final class ServerSwing {
        final int id;
        final BlockPos block;
        final Vec3d anchor;
        final double length;
        int age;

        ServerSwing(int id, BlockPos block, Vec3d anchor, double length) {
            this.id = id;
            this.block = block;
            this.anchor = anchor;
            this.length = length;
        }
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(WebSwingServer::tick);
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> SWINGS.remove(handler.getPlayer().getUuid())
        );
    }

    public static boolean isSwinging(UUID playerId) {
        return SWINGS.containsKey(playerId);
    }

    private static boolean isAllowed(ServerPlayerEntity player) {
        return player.isAlive()
                && !player.isSpectator()
                && !player.hasVehicle()
                && EquipmentNetworking.hasWebShooters(player);
    }

    public static void handleStart(
            ServerPlayerEntity player, SwingNetworking.StartPayload payload
    ) {
        UUID uuid = player.getUuid();
        SWINGS.remove(uuid);

        Vec3d anchor = new Vec3d(payload.x(), payload.y(), payload.z());
        double length = payload.ropeLength();

        if (!Double.isFinite(anchor.x)
                || !Double.isFinite(anchor.y)
                || !Double.isFinite(anchor.z)
                || !Double.isFinite(length)) {
            reject(player, payload.swingId());
            return;
        }

        Vec3d center = player.getBoundingBox().getCenter();
        boolean valid = isAllowed(player)
                && length >= 1.0
                && length <= SwingConstants.MAX_RANGE
                        + SwingConstants.SERVER_RANGE_SLACK
                && Math.abs(center.distanceTo(anchor) - length)
                        <= SwingConstants.SERVER_ROPE_SLACK
                && WebAnchorDetector.validate(
                        player.getWorld(), player, player.getEyePos(),
                        payload.block(), anchor
                );

        if (!valid) {
            reject(player, payload.swingId());
            return;
        }

        ServerSwing swing = new ServerSwing(
                payload.swingId(), payload.block(), anchor, length
        );
        SWINGS.put(uuid, swing);
        player.fallDistance = 0.0F;
        broadcast(player, swing, true);
    }

    public static void handleStop(ServerPlayerEntity player, int swingId) {
        ServerSwing swing = SWINGS.get(player.getUuid());
        if (swing != null && swing.id == swingId) {
            SWINGS.remove(player.getUuid());
            broadcast(player, swing, false);
        }
    }

    private static void tick(MinecraftServer server) {
        if (SWINGS.isEmpty()) {
            return;
        }

        for (Map.Entry<UUID, ServerSwing> entry : SWINGS.entrySet()) {
            ServerPlayerEntity player =
                    server.getPlayerManager().getPlayer(entry.getKey());
            ServerSwing swing = entry.getValue();

            if (player == null) {
                SWINGS.remove(entry.getKey());
                continue;
            }

            World world = player.getWorld();
            boolean anchorGone = !world.isChunkLoaded(swing.block)
                    || !WebAnchorDetector.isSolid(world, swing.block);
            double distance = player.getBoundingBox()
                    .getCenter().distanceTo(swing.anchor);

            if (!isAllowed(player)
                    || player.isTouchingWater()
                    || player.isInLava()
                    || anchorGone
                    || distance > swing.length
                            + SwingConstants.SERVER_ROPE_SLACK) {
                SWINGS.remove(entry.getKey());
                broadcast(player, swing, false);
                continue;
            }

            player.fallDistance = 0.0F;
            swing.age++;

            if (swing.age % SwingConstants.RESYNC_INTERVAL_TICKS == 0) {
                broadcast(player, swing, true);
            }
        }
    }

    private static void reject(ServerPlayerEntity player, int swingId) {
        ServerPlayNetworking.send(
                player,
                new SwingNetworking.StatePayload(
                        player.getUuid(), false, swingId,
                        0.0, 0.0, 0.0, 0.0
                )
        );
    }

    private static void broadcast(
            ServerPlayerEntity owner, ServerSwing swing, boolean active
    ) {
        SwingNetworking.StatePayload payload =
                new SwingNetworking.StatePayload(
                        owner.getUuid(), active, swing.id,
                        swing.anchor.x, swing.anchor.y,
                        swing.anchor.z, swing.length
                );

        ServerPlayNetworking.send(owner, payload);

        for (ServerPlayerEntity watcher : PlayerLookup.tracking(owner)) {
            ServerPlayNetworking.send(watcher, payload);
        }
    }
}
