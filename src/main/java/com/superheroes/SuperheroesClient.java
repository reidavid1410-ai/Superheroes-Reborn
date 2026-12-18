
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
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class SuperheroesClient implements ClientModInitializer {

    public static boolean isFlightEnabled() {
        return flightEnabled;
    }

    public static boolean isFastFlight() {
        return fastFlight;
    }

    private static KeyBinding repulsorKey;
    private static KeyBinding equipmentKey;
    private static KeyBinding webShooterKey;
    private static KeyBinding webSwingKey;

    private static boolean lastJump;
    private static boolean lastDescend;
    private static boolean lastBoost;
    private static boolean lastForward;
    private static boolean lastBack;
    private static boolean lastLeft;
    private static boolean lastRight;
    private static boolean lastWebSwing;

    private static boolean flightEnabled = false;
    private static int doubleTapTimer = 0;

    private static boolean fastFlight = false;
    private static int forwardTapTimer = 0;
    private static boolean lastForwardTap = false;

    @Override
    public void onInitializeClient() {

        EntityRendererRegistry.register(
                ModEntities.WEB_PROJECTILE,
                FlyingItemEntityRenderer::new
        );

        AbilityHud.initialize();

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

        webShooterKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.superheroes_reborn.web_shooter",
                        InputUtil.Type.MOUSE,
                        GLFW.GLFW_MOUSE_BUTTON_RIGHT,
                        KeyBinding.MISC_CATEGORY
                )
        );

        webSwingKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.superheroes_reborn.web_swing",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_R,
                        KeyBinding.MISC_CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            AbilityHud.tick();

            if (client.player == null || client.getNetworkHandler() == null) {
                flightEnabled = false;
                fastFlight = false;
                doubleTapTimer = 0;
                forwardTapTimer = 0;
                lastForwardTap = false;
                lastWebSwing = false;
                lastJump = false;
                lastDescend = false;
                lastBoost = false;
                lastForward = false;
                lastBack = false;
                lastLeft = false;
                lastRight = false;
                return;
            }

            boolean jump = client.options.jumpKey.isPressed();
            boolean descend = client.options.sneakKey.isPressed();
            boolean boost = client.options.sprintKey.isPressed();

            boolean forward = client.options.forwardKey.isPressed();
            boolean back = client.options.backKey.isPressed();
            boolean left = client.options.leftKey.isPressed();
            boolean right = client.options.rightKey.isPressed();

            boolean toggleFlight = false;

            if (doubleTapTimer > 0) {
                doubleTapTimer--;
            }

            if (forwardTapTimer > 0) {
                forwardTapTimer--;
            }

            if (jump && !lastJump) {
                if (doubleTapTimer > 0) {
                    flightEnabled = !flightEnabled;
                    toggleFlight = true;
                    doubleTapTimer = 0;

                    if (!flightEnabled) {
                        fastFlight = false;
                    }

                    client.player.sendMessage(
                            Text.literal(flightEnabled
                                    ? "§b¡Propulsores activados!"
                                    : "§7¡Propulsores desactivados!"),
                            true
                    );
                } else {
                    doubleTapTimer = 8;
                }
            }

            if (forward && !lastForwardTap) {
                if (forwardTapTimer > 0 && flightEnabled) {
                    fastFlight = !fastFlight;
                    forwardTapTimer = 0;

                    client.player.sendMessage(
                            Text.literal(fastFlight
                                    ? "§b¡Vuelo rápido activado!"
                                    : "§7¡Vuelo normal activado!"),
                            true
                    );
                } else {
                    forwardTapTimer = 10;
                }
            }

            lastForwardTap = forward;

            if (toggleFlight
                    || jump != lastJump
                    || descend != lastDescend
                    || boost != lastBoost
                    || forward != lastForward
                    || back != lastBack
                    || left != lastLeft
                    || right != lastRight) {

                ClientPlayNetworking.send(
                        new EquipmentNetworking.FlightControlPayload(
                                toggleFlight,
                                jump,
                                descend,
                                boost,
                                forward,
                                back,
                                left,
                                right,
                                fastFlight
                        )
                );

                lastJump = jump;
                lastDescend = descend;
                lastBoost = boost;
                lastForward = forward;
                lastBack = back;
                lastLeft = left;
                lastRight = right;
            }

            boolean handAllowsWeb =
                    client.player.getMainHandStack().isEmpty()
                    || client.player.getMainHandStack().isOf(ModItems.WEB_SHOOTERS);

            boolean hasWebShooters =
                    EquipmentVisuals.hasWebShooters(client.player.getUuid());

            if (webSwingKey.isPressed() && !hasWebShooters) {
    client.player.sendMessage(
            Text.literal("§cNo se detectan los lanzatelarañas equipados."),
            true
    );
            }

            boolean swinging =
                    webSwingKey.isPressed()
                    && handAllowsWeb
                    && hasWebShooters;

            if (swinging != lastWebSwing) {
                ClientPlayNetworking.send(
                        new EquipmentNetworking.WebSwingPayload(swinging)
                );

                lastWebSwing = swinging;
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

            while (webShooterKey.wasPressed()) {
                if (handAllowsWeb && hasWebShooters) {
                    AbilityHud.startWebCooldown();

                    ClientPlayNetworking.send(
                            new EquipmentNetworking.WebShootPayload()
                    );
                }
            }
        });
    }
}
