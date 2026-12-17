
package com.superheroes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.server.network.ServerPlayerEntity;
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
            boolean right
    ) {
        FlightControls controls = CONTROLS.computeIfAbsent(
                player.getUuid(),
                uuid -> new FlightControls()
        );

        if (!player.getEquippedStack(EquipmentSlot.CHEST)
                .isOf(Mark3ArmorRegistry.MARK3_CHESTPLATE)) {
            controls.enabled = false;
            player.setNoGravity(false);
            return;
        }

        if (toggleFlight) {
            controls.enabled = !controls.enabled;
        }

        controls.jump = jump;
        controls.descend = descend;
        controls.boost = boost;
        controls.forward = forward;
        controls.back = back;
        controls.left = left;
        controls.right = right;

        if (controls.enabled) {
            player.setNoGravity(true);
        } else {
            player.setNoGravity(false);
        }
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

        double speed = controls.boost ? 0.75 : 0.28;

        double vertical = 0;

        if (controls.jump) {
            vertical = controls.boost ? 0.55 : 0.22;
        }

        if (controls.descend) {
            vertical = controls.boost ? -0.45 : -0.18;
        }

        player.setVelocity(
                movement.x * speed,
                vertical,
                movement.z * speed
        );

        player.velocityModified = true;
        player.fallDistance = 0;
    }
}
