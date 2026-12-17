
package com.superheroes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public class WebSwingSystem {

    private static final Map<UUID, SwingData> ACTIVE_SWINGS =
            new ConcurrentHashMap<>();

    private static class SwingData {
        Vec3d anchor;
        double ropeLength;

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
        UUID id = player.getUuid();

        if (!active) {
            release(player);
            return;
        }

        HitResult hit = player.raycast(32.0, 0.0F, false);

        if (!(hit instanceof BlockHitResult blockHit)
                || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        Vec3d anchor = blockHit.getPos();
        double distance = player.getPos().distanceTo(anchor);

        if (distance < 2.0 || distance > 32.0) {
            return;
        }

        ACTIVE_SWINGS.put(
                id,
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
        SwingData swing = ACTIVE_SWINGS.get(player.getUuid());

        if (swing == null) {
            return;
        }

        if (!player.isAlive() || player.isSpectator()) {
            release(player);
            return;
        }

        player.setNoGravity(true);

        Vec3d position = player.getPos();
        Vec3d velocity = player.getVelocity();

        Vec3d ropeDirection = position.subtract(swing.anchor);
        double distance = ropeDirection.length();

        if (distance < 0.001) {
            return;
        }

        Vec3d radial = ropeDirection.normalize();

        // Gravedad aplicada sobre el movimiento del péndulo.
        Vec3d gravity = new Vec3d(0.0, -0.08, 0.0);
        Vec3d tangentialGravity = gravity.subtract(
                radial.multiply(gravity.dotProduct(radial))
        );

        velocity = velocity.add(tangentialGravity);

        // Elimina la velocidad que empujaría hacia fuera de la cuerda.
        double outwardSpeed = velocity.dotProduct(radial);

        if (outwardSpeed > 0) {
            velocity = velocity.subtract(
                    radial.multiply(outwardSpeed)
            );
        }

        // Mantiene la longitud de la cuerda sin detener el impulso.
        if (distance > swing.ropeLength) {
            double excess = distance - swing.ropeLength;

            velocity = velocity.subtract(
                    radial.multiply(excess * 0.35)
            );
        }

        // Amortiguación ligera para evitar oscilaciones inestables.
        velocity = velocity.multiply(0.995);

        player.setVelocity(velocity);
        player.velocityModified = true;
        player.fallDistance = 0;
    }
}
