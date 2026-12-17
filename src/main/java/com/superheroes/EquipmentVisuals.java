
package com.superheroes;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class EquipmentVisuals {

    public static boolean hasArcReactor(PlayerEntity player) {
        return getEquipment(player, 0)
                .isOf(ModItems.ARC_REACTOR);
    }

    public static boolean hasWebShooters(PlayerEntity player) {
        return getEquipment(player, 1)
                .isOf(ModItems.WEB_SHOOTERS);
    }

    private static ItemStack getEquipment(
            PlayerEntity player,
            int slot
    ) {
        if (player.currentScreenHandler
                instanceof EquipmentScreenHandler handler) {
            return handler.getSlot(slot).getStack();
        }

        return ItemStack.EMPTY;
    }
}
