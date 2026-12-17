
package com.superheroes;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class FlightSystem {

    private static final String ARMOR_ID =
            "superheroes_reborn:mark3_chestplate";

    private static final double FLIGHT_SPEED = 0.065;
    private static final double BOOST_SPEED = 0.15;

    public static void initialize() {

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (ServerPlayerEntity player :
                    server.getPlayerManager().getPlayerList()) {

                ItemStack chest =
                        player.getInventory().getArmorStack(2);

                boolean hasArmor =
                        Identifier.of(ARMOR_ID).equals(
                                Registries.ITEM.getId(chest.getItem())
                        );

                PlayerAbilities abilities = player.getAbilities();

                if (hasArmor && !abilities.allowFlying) {
                    abilities.allowFlying = true;
                    player.sendAbilitiesUpdate();
                }

                if (!hasArmor && abilities.allowFlying
                        && !player.isCreative()
                        && !player.isSpectator()) {

                    abilities.flying = false;
                    abilities.allowFlying = false;
                    player.sendAbilitiesUpdate();
                }

                if (hasArmor && abilities.flying) {

                    Vec3d look = player.getRotationVector();

                    double speed = player.isSprinting()
                            ? BOOST_SPEED
                            : FLIGHT_SPEED;

                    Vec3d movement = player.getVelocity();

                    Vec3d forward = new Vec3d(
                            look.x * speed,
                            look.y * speed,
                            look.z * speed
                    );

                    player.setVelocity(
                            movement.multiply(0.8).add(forward)
                    );

                    player.velocityModified = true;
                }
            }
        });
    }
}
