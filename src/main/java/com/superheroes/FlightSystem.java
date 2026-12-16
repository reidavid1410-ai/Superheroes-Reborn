package com.superheroes;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class FlightSystem {

    private static final String ARMOR_ID =
            "superheroes_reborn:mark3_chestplate";

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

                ItemStack chest =
                        player.getInventory().getArmorStack(2);

                boolean hasArmor =
                        Identifier.of(ARMOR_ID).equals(
                                net.minecraft.registry.Registries.ITEM
                                        .getId(chest.getItem())
                        );

                PlayerAbilities abilities = player.getAbilities();

                if (hasArmor && !abilities.allowFlying) {
                    abilities.allowFlying = true;
                    player.sendAbilitiesUpdate();
                }

                if (!hasArmor && abilities.allowFlying
                        && !player.isCreative() && !player.isSpectator()) {
                    abilities.flying = false;
                    abilities.allowFlying = false;
                    player.sendAbilitiesUpdate();
                }
            }
        });
    }
}
