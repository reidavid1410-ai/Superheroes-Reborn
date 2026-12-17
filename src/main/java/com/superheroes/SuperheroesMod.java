
package com.superheroes;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SuperheroesMod implements ModInitializer {

    public static final String MOD_ID = "superheroes_reborn";
    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModScreenHandlers.initialize();
        EquipmentNetworking.initialize();

        Mark3ArmorMaterial.initialize();
        ModItems.initialize();
        ModEntities.initialize();
        FlightSystem.initialize();
        WebSwingSystem.initialize();

        LOGGER.info("Superheroes Reborn BETA 0.1 iniciado.");
        LOGGER.info("Reactor ARC registrado.");
        LOGGER.info("Sistema de vuelo preparado.");
        LOGGER.info("Sistema de balanceo preparado.");
    }
}
