package com.superheroes;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.registry.Registry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;

public class Mark3ArmorMaterial {

    public static final RegistryEntry<ArmorMaterial> MARK3 =
            Registry.registerReference(
                    Registries.ARMOR_MATERIAL,
                    Identifier.of(SuperheroesMod.MOD_ID, "mark3"),
                    new ArmorMaterial(
                            Map.of(
                                    ArmorItem.Type.HELMET, 3,
                                    ArmorItem.Type.CHESTPLATE, 8,
                                    ArmorItem.Type.LEGGINGS, 6,
                                    ArmorItem.Type.BOOTS, 3
                            ),
                            25,
                            SoundEvents.ITEM_ARMOR_EQUIP_IRON,
                            () -> net.minecraft.recipe.Ingredient.ofItems(Items.IRON_INGOT),
                            List.of(
                                    new ArmorMaterial.Layer(
                                            Identifier.of(SuperheroesMod.MOD_ID, "mark3")
                                    )
                            ),
                            2.0F,
                            0.1F
                    )
            );

    public static void initialize() {
    }
}
