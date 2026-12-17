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
        boolean jump;
        boolean descend;
        boolean boost;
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
            boolean jump,
            boolean descend,
            boolean boost
    ) {
        FlightControls controls = CONTROLS.computeIfAbsent(
                player.getUuid(),
                uuid -> new FlightControls()
        );

        controls.jump = jump;
        controls.descend = descend;
        controls.boost = boost;
    }

    private static void tickPlayer(ServerPlayerEntity player) {

        if (!player.getEquippedStack(EquipmentSlot.CHEST)
                .isOf(Mark3ArmorRegistry.MARK3_CHESTPLATE)) {
            CONTROLS.remove(player.getUuid());
            return;
        }

        FlightControls controls = CONTROLS.get(player.getUuid());

        if (controls == null) {
            return;
        }

        if (!controls.jump && !controls.descend && !controls.boost) {
            return;
        }

        Vec3d look = player.getRotationVec(1.0F);
        Vec3d horizontal = new Vec3d(look.x, 0, look.z);

        if (horizontal.lengthSquared() > 0) {
            horizontal = horizontal.normalize();
        }

        double speed = controls.boost ? 0.15 : 0.065;
        double vertical = 0;

        if (controls.jump) {
            vertical += speed;
        }

        if (controls.descend) {
            vertical -= speed;
        }

        player.setVelocity(
                horizontal.x * speed,
                vertical,
                horizontal.z * speed
        );

        player.velocityModified = true;
        player.fallDistance = 0;
    }
}
