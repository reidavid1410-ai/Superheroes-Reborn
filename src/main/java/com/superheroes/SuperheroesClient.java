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

    private static Boolean lastJump = null;
    private static Boolean lastDescend = null;
    private static Boolean lastBoost = null;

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
                        EquipmentVisuals.update(
                                payload.playerId(),
                                payload.reactor(),
                                payload.webShooters()
                        );
                    });
                }
        );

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

            if (client.player == null || client.getNetworkHandler() == null) {
                lastJump = null;
                lastDescend = null;
                lastBoost = null;
                return;
            }

            boolean jump = client.options.jumpKey.isPressed();
            boolean descend = client.options.sneakKey.isPressed();
            boolean boost = client.options.sprintKey.isPressed();

            if (lastJump == null
                    || jump != lastJump
                    || descend != lastDescend
                    || boost != lastBoost) {

                ClientPlayNetworking.send(
                        new EquipmentNetworking.FlightControlPayload(
                                jump,
                                descend,
                                boost
                        )
                );

                lastJump = jump;
                lastDescend = descend;
                lastBoost = boost;
            }

            while (repulsorKey.wasPressed()) {
                client.player.sendMessage(
                        Text.literal("§b¡Repulsores preparados!"),
                        true
                );
            }

            while (equipmentKey.wasPressed()) {
                ClientPlayNetworking.send(
                        new EquipmentNetworking.OpenEquipmentPayload()
                );
            }
        });
    }
}
