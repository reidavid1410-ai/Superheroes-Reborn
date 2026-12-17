package com.superheroes;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreenHandlers {

    public static final ScreenHandlerType<EquipmentScreenHandler> EQUIPMENT =
            Registry.register(
                    Registries.SCREEN_HANDLER,
                    Identifier.of(
                            SuperheroesMod.MOD_ID,
                            "equipment"
                    ),
                    new ScreenHandlerType<>(
                            EquipmentScreenHandler::new,
                            FeatureFlags.VANILLA_FEATURES
                    )
            );

    public static void initialize() {
        // Registra el manejador de equipamiento.
    }
}
