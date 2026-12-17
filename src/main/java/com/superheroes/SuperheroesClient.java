package com.superheroes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public class SuperheroesClient implements ClientModInitializer {

    private static KeyBinding repulsorKey;
    private static KeyBinding equipmentKey;

    @Override
    public void onInitializeClient() {

        HandledScreens.register(
                ModScreenHandlers.EQUIPMENT,
                EquipmentScreen::new
        );

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
        (entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(
                        new EquipmentRenderer(playerRenderer)
                );
            }
        }
);

        ClientPlayNetworking.registerGlobalReceiver(
                EquipmentNetworking.SyncEquipmentPayload.ID,
                (payload, context) -> {
                    context.client().execute(() -> {
                        if (context.client().player != null) {
                            EquipmentVisuals.update(
                                    context.client().player.getUuid(),
                                    payload.reactor(),
                                    payload.webShooters()
                            );
                        }
                    });
                }
        );

        // Preparar controles
        repulsorKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.superheroes_reborn.repulsor",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_G,
                        KeyBinding.MISC_CATEGORY
                )
        );

        equipmentKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.superheroes_reborn.equipment",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        KeyBinding.MISC_CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (repulsorKey.wasPressed()) {
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("§b¡Repulsores preparados!"),
                            true
                    );
                }
            }

            while (equipmentKey.wasPressed()) {
                if (client.player != null
                        && client.getNetworkHandler() != null) {
                    ClientPlayNetworking.send(
                            new EquipmentNetworking.OpenEquipmentPayload()
                    );
                }
            }
        });
    }
}
