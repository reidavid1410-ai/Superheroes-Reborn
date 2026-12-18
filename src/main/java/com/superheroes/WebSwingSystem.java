
package com.superheroes;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public class WebSwingSystem {

    private static final Map<UUID, SwingData> ACTIVE_SWINGS =
            new ConcurrentHashMap<>();

    private static final Set<UUID> REQUESTED_SWINGS =
            ConcurrentHashMap.newKeySet();

    private static class SwingData {
        final Vec3d anchor;
        final double ropeLength;

        SwingData(Vec3d anchor, double ropeLength) {
            this.anchor = anchor;
            this.ropeLength = ropeLength;
        }
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player :
                    server.getPlayerManager().getPlayerList()) {
                tickPlayer(player);
            }
        });
    }

    public static void setSwinging(
            ServerPlayerEntity player,
            boolean active
    ) {
        UUID uuid = player.getUuid();

        if (!active) {
            REQUESTED_SWINGS.remove(uuid);
            release(player);
            return;
        }

        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        REQUESTED_SWINGS.add(uuid);
        tryStartSwing(player);
    }

    private static void tryStartSwing(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        UUID uuid = player.getUuid();

        if (ACTIVE_SWINGS.containsKey(uuid)) {
            return;
        }

        HitResult hit = player.raycast(32.0, 0.0F, false);

        if (!(hit instanceof BlockHitResult blockHit)
                || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        Vec3d anchor = blockHit.getPos();

        Vec3d center = player.getPos().add(
                0.0,
                player.getHeight() * 0.5,
                0.0
        );

        double distance = center.distanceTo(anchor);

        if (distance < 2.0 || distance > 32.0) {
            return;
        }

        ACTIVE_SWINGS.put(
                uuid,
                new SwingData(anchor, distance)
        );

        player.setNoGravity(true);
        player.fallDistance = 0;
    }

    private static void release(ServerPlayerEntity player) {
        ACTIVE_SWINGS.remove(player.getUuid());
        player.setNoGravity(false);
    }

    private static void tickPlayer(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();

        if (!player.isAlive() || player.isSpectator()) {
            REQUESTED_SWINGS.remove(uuid);
            release(player);
            return;
        }

        SwingData swing = ACTIVE_SWINGS.get(uuid);

        if (swing == null && REQUESTED_SWINGS.contains(uuid)) {
            tryStartSwing(player);
            swing = ACTIVE_SWINGS.get(uuid);
        }

        if (swing == null) {
            return;
        }

        player.setNoGravity(true);

        Vec3d position = player.getPos();
        Vec3d center = position.add(
                0.0,
                player.getHeight() * 0.5,
                0.0
        );

        Vec3d velocity = player.getVelocity();

        Vec3d ropeDirection = center.subtract(swing.anchor);
        double distance = ropeDirection.length();

        if (distance < 0.001) {
            return;
        }

        Vec3d radial = ropeDirection.normalize();

        Vec3d gravity = new Vec3d(0.0, -0.08, 0.0);

        Vec3d tangentialGravity = gravity.subtract(
                radial.multiply(gravity.dotProduct(radial))
        );

        velocity = velocity.add(tangentialGravity);

        Vec3d look = player.getRotationVec(1.0F);

        Vec3d steering = look.subtract(
                radial.multiply(look.dotProduct(radial))
        );

        if (steering.lengthSquared() > 0.001) {
            velocity = velocity.add(
                    steering.normalize().multiply(0.025)
            );
        }

        double radialSpeed = velocity.dotProduct(radial);

        if (radialSpeed > 0) {
            velocity = velocity.subtract(
                    radial.multiply(radialSpeed)
            );
        }

        if (distance > swing.ropeLength) {
            double excess = distance - swing.ropeLength;

            Vec3d correctedPosition = position.subtract(
                    radial.multiply(excess)
            );

            player.setPosition(correctedPosition);
        }

        velocity = velocity.multiply(0.999);

        player.setVelocity(velocity);
        player.velocityModified = true;
        player.fallDistance = 0;
    }
}
