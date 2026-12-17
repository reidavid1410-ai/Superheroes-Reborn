
package com.superheroes;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final EntityType<WebProjectileEntity> WEB_PROJECTILE =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of(
                            SuperheroesMod.MOD_ID,
                            "web_projectile"
                    ),
                    FabricEntityTypeBuilder.<WebProjectileEntity>create(
                            SpawnGroup.MISC,
                            WebProjectileEntity::new
                    )
                    .dimensions(EntityDimensions.fixed(0.15F, 0.15F))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(10)
                    .build()
            );

    public static void initialize() {
        SuperheroesMod.LOGGER.info("Proyectil de telaraña registrado.");
    }
}
