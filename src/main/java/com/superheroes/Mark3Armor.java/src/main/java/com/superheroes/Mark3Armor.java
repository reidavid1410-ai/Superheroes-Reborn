package com.superheroes;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class Mark3Armor {

    public static final Item MARK3_HELMET = register(
            "mark3_helmet",
            new ArmorItem(ArmorMaterials.NETHERITE,
                    ArmorItem.Type.HELMET, new Item.Settings())
    );

    public static final Item MARK3_CHESTPLATE = register(
            "mark3_chestplate",
            new ArmorItem(ArmorMaterials.NETHERITE,
                    ArmorItem.Type.CHESTPLATE, new Item.Settings())
    );

    public static final Item MARK3_LEGGINGS = register(
            "mark3_leggings",
            new ArmorItem(ArmorMaterials.NETHERITE,
                    ArmorItem.Type.LEGGINGS, new Item.Settings())
    );

    public static final Item MARK3_BOOTS = register(
            "mark3_boots",
            new ArmorItem(ArmorMaterials.NETHERITE,
                    ArmorItem.Type.BOOTS, new Item.Settings())
    );

    private static Item register(String name, Item item) {
        return Registry.register(
                Registries.ITEM,
                Identifier.of(SuperheroesMod.MOD_ID, name),
                item
        );
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> {
                    entries.add(MARK3_HELMET);
                    entries.add(MARK3_CHESTPLATE);
                    entries.add(MARK3_LEGGINGS);
                    entries.add(MARK3_BOOTS);
                });
    }
}
