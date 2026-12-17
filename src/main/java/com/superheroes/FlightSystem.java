
package com.superheroes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class FlightSystem {

    private static final Map<UUID, FlightControls> CONTROLS =
            new ConcurrentHashMap<>();

    private static class FlightControls {
        boolean enabled;
        boolean jump;
        boolean descend;
        boolean boost;
        boolean forward;
        boolean back;
        boolean left;
        boolean right;
        boolean fastFlight;
        Vec3d velocity = Vec3d.ZERO;
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player :
                    server.getPlayerManager().getPlayerList()) {
                tickPlayer(player);
            }
        });
    }

    public static void updateControls(
            ServerPlayerEntity player,
            boolean toggleFlight,
            boolean jump,
            boolean descend,
            boolean boost,
            boolean forward,
            boolean back,
            boolean left,
            boolean right,
            boolean fastFlight
    ) {
        FlightControls controls = CONTROLS.computeIfAbsent(
                player.getUuid(),
                uuid -> new FlightControls()
        );

        if (!player.getEquippedStack(EquipmentSlot.CHEST)
                .isOf(Mark3ArmorRegistry.MARK3_CHESTPLATE)) {
            controls.enabled = false;
            controls.velocity = Vec3d.ZERO;
            player.setNoGravity(false);
            return;
        }

        if (toggleFlight) {
            controls.enabled = !controls.enabled;

            if (!controls.enabled) {
                controls.velocity = Vec3d.ZERO;
            }
        }

        controls.jump = jump;
        controls.descend = descend;
        controls.boost = boost;
        controls.forward = forward;
        controls.back = back;
        controls.left = left;
        controls.right = right;
        controls.fastFlight = fastFlight;

        player.setNoGravity(controls.enabled);
    }

    private static void tickPlayer(ServerPlayerEntity player) {

        if (!player.getEquippedStack(EquipmentSlot.CHEST)
                .isOf(Mark3ArmorRegistry.MARK3_CHESTPLATE)) {

            FlightControls removed = CONTROLS.remove(player.getUuid());

            if (removed != null && removed.enabled) {
                player.setNoGravity(false);
            }

            return;
        }

        FlightControls controls = CONTROLS.get(player.getUuid());

        if (controls == null || !controls.enabled) {
            return;
        }

        player.setNoGravity(true);

        float yaw = player.getYaw();
        double radians = Math.toRadians(yaw);

        Vec3d forwardVector = new Vec3d(
                -Math.sin(radians),
                0,
                Math.cos(radians)
        );

        Vec3d rightVector = new Vec3d(
                Math.cos(radians),
                0,
                Math.sin(radians)
        );

        Vec3d movement = Vec3d.ZERO;

        if (controls.forward) {
            movement = movement.add(forwardVector);
        }

        if (controls.back) {
            movement = movement.subtract(forwardVector);
        }

        if (controls.right) {
            movement = movement.add(rightVector);
        }

        if (controls.left) {
            movement = movement.subtract(rightVector);
        }

        if (movement.lengthSquared() > 0) {
            movement = movement.normalize();
        }

        double maxSpeed = controls.fastFlight ? 1.25 : 0.38;
        double acceleration = controls.fastFlight ? 0.16 : 0.09;

        Vec3d targetVelocity = movement.multiply(maxSpeed);

        double verticalTarget = 0;

        if (controls.jump) {
            verticalTarget = controls.boost ? 0.55 : 0.24;
        }

        if (controls.descend) {
            verticalTarget = controls.boost ? -0.50 : -0.20;
        }

        targetVelocity = new Vec3d(
                targetVelocity.x,
                verticalTarget,
                targetVelocity.z
        );

        controls.velocity = controls.velocity.lerp(
                targetVelocity,
                acceleration
        );

        player.setVelocity(controls.velocity);
        player.velocityModified = true;
        player.fallDistance = 0;

        ServerWorld world = player.getServerWorld();
        Vec3d pos = player.getPos();

        if (world.getTime() % 2 == 0) {

            // Propulsores de las botas.
            for (double side : new double[]{-0.16, 0.16}) {
                double bootX = pos.x + rightVector.x * side;
                double bootZ = pos.z + rightVector.z * side;

                world.spawnParticles(
                        ParticleTypes.FLAME,
                        bootX, pos.y + 0.08, bootZ,
                        2, 0.025, 0.025, 0.025, 0.015
                );

                world.spawnParticles(
                        ParticleTypes.END_ROD,
                        bootX, pos.y + 0.05, bootZ,
                        1, 0.015, 0.025, 0.015, 0.01
                );
            }

            // Repulsores de energía en las manos.
            for (double side : new double[]{-0.38, 0.38}) {
                double handX = pos.x + rightVector.x * side
                        + forwardVector.x * 0.28;
                double handZ = pos.z + rightVector.z * side
                        + forwardVector.z * 0.28;

                world.spawnParticles(
                        ParticleTypes.SOUL_FIRE_FLAME,
                        handX, pos.y + 1.05, handZ,
                        2, 0.015, 0.015, 0.015, 0.005
                );

                world.spawnParticles(
                        ParticleTypes.END_ROD,
                        handX, pos.y + 1.05, handZ,
                        1, 0.01, 0.01, 0.01, 0.005
                );
            }
        }

        // Ráfaga adicional durante el boost.
        if (controls.boost && world.getTime() % 2 == 0) {
            world.spawnParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    pos.x, pos.y + 0.12, pos.z,
                    6, 0.12, 0.04, 0.12, 0.035
            );
        }

        // Mayor intensidad de propulsores en vuelo rápido.
        if (controls.fastFlight && world.getTime() % 2 == 0) {
            world.spawnParticles(
                    ParticleTypes.FLAME,
                    pos.x, pos.y + 0.15, pos.z,
                    5, 0.10, 0.08, 0.10, 0.04
            );
        }
    }
}
