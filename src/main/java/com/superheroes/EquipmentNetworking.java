
package com.superheroes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class EquipmentNetworking {

    private static final Map<UUID, EquipmentState> PLAYER_EQUIPMENT =
            new ConcurrentHashMap<>();

    private static final Map<UUID, Integer> WEB_COOLDOWNS =
            new ConcurrentHashMap<>();

    private static final Map<UUID, Boolean> WEB_SWINGING =
            new ConcurrentHashMap<>();

    public static boolean hasWebShooters(ServerPlayerEntity player) {
    EquipmentState state = PLAYER_EQUIPMENT.get(player.getUuid());
    return state != null
            && state.inventory.getStack(1).isOf(ModItems.WEB_SHOOTERS);
    }

    public static boolean isWebSwinging(UUID playerId) {
        return WEB_SWINGING.getOrDefault(playerId, false);
    }

    private static boolean canUseWebEquipment(ServerPlayerEntity player) {
        return player.getMainHandStack().isEmpty()
                || player.getMainHandStack().isOf(ModItems.WEB_SHOOTERS);
    }

    private static class EquipmentState {
        final SimpleInventory inventory = new SimpleInventory(2);
        ServerPlayerEntity player;

        EquipmentState() {
            inventory.addListener(ignored -> sync(this));
        }
    }

    public record OpenEquipmentPayload() implements CustomPayload {
        public static final Id<OpenEquipmentPayload> ID =
                new Id<>(Identifier.of(
                        SuperheroesMod.MOD_ID,
                        "open_equipment"
                ));

        public static final PacketCodec<RegistryByteBuf, OpenEquipmentPayload> CODEC =
                PacketCodec.unit(new OpenEquipmentPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record FlightControlPayload(
            boolean toggleFlight,
            boolean jump,
            boolean descend,
            boolean boost,
            boolean forward,
            boolean back,
            boolean left,
            boolean right,
            boolean fastFlight
    ) implements CustomPayload {

        public static final Id<FlightControlPayload> ID =
                new Id<>(Identifier.of(
                        SuperheroesMod.MOD_ID,
                        "flight_control"
                ));

        public static final PacketCodec<RegistryByteBuf, FlightControlPayload> CODEC =
                PacketCodec.of(
                        (payload, buf) -> {
                            buf.writeBoolean(payload.toggleFlight());
                            buf.writeBoolean(payload.jump());
                            buf.writeBoolean(payload.descend());
                            buf.writeBoolean(payload.boost());
                            buf.writeBoolean(payload.forward());
                            buf.writeBoolean(payload.back());
                            buf.writeBoolean(payload.left());
                            buf.writeBoolean(payload.right());
                            buf.writeBoolean(payload.fastFlight());
                        },
                        buf -> new FlightControlPayload(
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean()
                        )
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record WebShootPayload() implements CustomPayload {
        public static final Id<WebShootPayload> ID =
                new Id<>(Identifier.of(
                        SuperheroesMod.MOD_ID,
                        "web_shoot"
                ));

        public static final PacketCodec<RegistryByteBuf, WebShootPayload> CODEC =
                PacketCodec.unit(new WebShootPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record WebSwingPayload(boolean active) implements CustomPayload {
        public static final Id<WebSwingPayload> ID =
                new Id<>(Identifier.of(
                        SuperheroesMod.MOD_ID,
                        "web_swing"
                ));

        public static final PacketCodec<RegistryByteBuf, WebSwingPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.BOOL,
                        WebSwingPayload::active,
                        WebSwingPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record SyncEquipmentPayload(
            UUID playerId,
            boolean reactor,
            boolean webShooters
    ) implements CustomPayload {

        public static final Id<SyncEquipmentPayload> ID =
                new Id<>(Identifier.of(
                        SuperheroesMod.MOD_ID,
                        "sync_equipment"
                ));

        public static final PacketCodec<RegistryByteBuf, SyncEquipmentPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.STRING,
                        payload -> payload.playerId().toString(),
                        PacketCodecs.BOOL,
                        SyncEquipmentPayload::reactor,
                        PacketCodecs.BOOL,
                        SyncEquipmentPayload::webShooters,
                        (uuid, reactor, webShooters) ->
                                new SyncEquipmentPayload(
                                        UUID.fromString(uuid),
                                        reactor,
                                        webShooters
                                )
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private static void sync(EquipmentState state) {
        if (state.player == null) {
            return;
        }

        SyncEquipmentPayload payload = new SyncEquipmentPayload(
                state.player.getUuid(),
                state.inventory.getStack(0).isOf(ModItems.ARC_REACTOR),
                state.inventory.getStack(1).isOf(ModItems.WEB_SHOOTERS)
        );

        for (ServerPlayerEntity onlinePlayer :
                state.player.getServer().getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(onlinePlayer, payload);
        }
    }

    public static void initialize() {

        PayloadTypeRegistry.playC2S().register(
                OpenEquipmentPayload.ID,
                OpenEquipmentPayload.CODEC
        );

        PayloadTypeRegistry.playC2S().register(
                FlightControlPayload.ID,
                FlightControlPayload.CODEC
        );

        PayloadTypeRegistry.playC2S().register(
                WebShootPayload.ID,
                WebShootPayload.CODEC
        );

        PayloadTypeRegistry.playC2S().register(
                WebSwingPayload.ID,
                WebSwingPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                SyncEquipmentPayload.ID,
                SyncEquipmentPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                FlightControlPayload.ID,
                (payload, context) -> {
                    context.server().execute(() -> {
                        FlightSystem.updateControls(
                                context.player(),
                                payload.toggleFlight(),
                                payload.jump(),
                                payload.descend(),
                                payload.boost(),
                                payload.forward(),
                                payload.back(),
                                payload.left(),
                                payload.right(),
                                payload.fastFlight()
                        );
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                WebShootPayload.ID,
                (payload, context) -> {
                    context.server().execute(() -> {
                        ServerPlayerEntity player = context.player();

                        EquipmentState state =
                                PLAYER_EQUIPMENT.get(player.getUuid());

                        if (state == null
                                || !state.inventory.getStack(1)
                                        .isOf(ModItems.WEB_SHOOTERS)
                                || !canUseWebEquipment(player)) {
                            return;
                        }

                        int cooldown = WEB_COOLDOWNS.getOrDefault(
                                player.getUuid(), 0
                        );

                        if (cooldown > player.age) {
                            return;
                        }

                        WEB_COOLDOWNS.put(
                                player.getUuid(),
                                player.age + 12
                        );

                        WebProjectileEntity projectile =
                                new WebProjectileEntity(
                                        ModEntities.WEB_PROJECTILE,
                                        player.getWorld()
                                );

                        projectile.setOwner(player);

                        projectile.setPosition(
                                player.getX(),
                                player.getEyeY() - 0.15,
                                player.getZ()
                        );

                        projectile.setVelocity(
                                player,
                                player.getPitch(),
                                player.getYaw(),
                                0.0F,
                                1.8F,
                                0.5F
                        );

                        player.getWorld().spawnEntity(projectile);
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                WebSwingPayload.ID,
                (payload, context) -> {
                    context.server().execute(() -> {
                        ServerPlayerEntity player = context.player();
                        UUID playerId = player.getUuid();

                        if (!payload.active()) {
                            WEB_SWINGING.remove(playerId);
                            WebSwingSystem.setSwinging(player, false);
                            return;
                        }

                        EquipmentState state =
                                PLAYER_EQUIPMENT.get(playerId);

                        if (state == null
                                || !state.inventory.getStack(1)
                                        .isOf(ModItems.WEB_SHOOTERS)
                                || !canUseWebEquipment(player)) {
                            WEB_SWINGING.remove(playerId);
                            WebSwingSystem.setSwinging(player, false);
                            return;
                        }

                        WEB_SWINGING.put(playerId, true);
                        WebSwingSystem.setSwinging(player, true);
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                OpenEquipmentPayload.ID,
                (payload, context) -> {
                    ServerPlayerEntity player = context.player();

                    EquipmentState state =
                            PLAYER_EQUIPMENT.computeIfAbsent(
                                    player.getUuid(),
                                    uuid -> new EquipmentState()
                            );

                    state.player = player;

                    player.openHandledScreen(
                            new SimpleNamedScreenHandlerFactory(
                                    (syncId, inventory, serverPlayer) ->
                                            new EquipmentScreenHandler(
                                                    syncId,
                                                    inventory,
                                                    state.inventory
                                            ),
                                    Text.literal("SUPERHEROES REBORN")
                            )
                    );

                    sync(state);
                }
        );
    }
}
