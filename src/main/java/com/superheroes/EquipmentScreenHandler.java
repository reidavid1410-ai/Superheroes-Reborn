package com.superheroes;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class EquipmentScreenHandler extends ScreenHandler {

    public static final int REACTOR_SLOT = 0;
    public static final int WEB_SHOOTERS_SLOT = 1;

    private final Inventory equipmentInventory;

    public EquipmentScreenHandler(
            int syncId,
            PlayerInventory playerInventory
    ) {
        this(syncId, playerInventory, new SimpleInventory(2));
    }

    public EquipmentScreenHandler(
            int syncId,
            PlayerInventory playerInventory,
            Inventory inventory
    ) {
        super(ModScreenHandlers.EQUIPMENT, syncId);

        this.equipmentInventory = inventory;

        checkSize(inventory, 2);
        inventory.onOpen(playerInventory.player);

        addSlot(new Slot(inventory, REACTOR_SLOT, 80, 35) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.ARC_REACTOR);
            }
        });

        addSlot(new Slot(inventory, WEB_SHOOTERS_SLOT, 116, 35) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.WEB_SHOOTERS);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory,
                        column + row * 9 + 9,
                        8 + column * 18,
                        84 + row * 18
                ));
            }
        }

        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(
                    playerInventory,
                    column,
                    8 + column * 18,
                    142
            ));
        }
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return equipmentInventory.canPlayerUse(player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            newStack = original.copy();

            if (slotIndex < 2) {
                if (!insertItem(original, 2, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (original.isOf(ModItems.ARC_REACTOR)) {
                    if (!insertItem(original, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (original.isOf(ModItems.WEB_SHOOTERS)) {
                    if (!insertItem(original, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }

            if (original.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }

        return newStack;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        equipmentInventory.onClose(player);
    }
}
