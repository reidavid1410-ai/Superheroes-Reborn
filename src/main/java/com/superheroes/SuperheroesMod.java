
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
        ModItems.initialize();

        LOGGER.info("Superheroes Reborn BETA 0.1 iniciado correctamente.");
        LOGGER.info("Reactor ARC registrado.");
    }
}
